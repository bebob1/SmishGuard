package com.smishguard.app.services;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.work.BackoffPolicy;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import com.smishguard.app.R;
import com.smishguard.app.database.AppDatabase;
import com.smishguard.app.database.SmsMessage;
import com.smishguard.app.ui.MainActivity;
import com.smishguard.app.workers.SmsAnalysisWorker;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Lightweight service invoked by SmsReceiver.
 * Responsibilities:
 *   1. Check if sender is blocked → drop message silently
 *   2. Get last known GPS location (if permission granted)
 *   3. Save message to DB with status="pending" immediately
 *   4. Enqueue a WorkManager job (requires network) with the location string
 *
 * Location is formatted as "4.6280,-74.1419" and passed to the worker
 * so it can be sent to /predict in the request body.
 */
public class SmsAnalysisService extends Service {

    public static final String EXTRA_SENDER  = "extra_sender";
    public static final String EXTRA_MESSAGE = "extra_message";

    private static final String TAG        = "SmishGuard_Service";
    private static final String CH_PENDING = "ch_pending";

    private ExecutorService exec;
    private FusedLocationProviderClient locationClient;

    @Override
    public void onCreate() {
        super.onCreate();
        exec           = Executors.newSingleThreadExecutor();
        locationClient = LocationServices.getFusedLocationProviderClient(this);
        createPendingChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) return START_NOT_STICKY;

        String sender  = intent.getStringExtra(EXTRA_SENDER);
        String message = intent.getStringExtra(EXTRA_MESSAGE);
        if (sender == null || message == null) return START_NOT_STICKY;

        // Try to get GPS first, then process on background thread
        fetchLocationThenProcess(sender, message);

        return START_NOT_STICKY;
    }

    // ── Step 1: fetch last known location, then hand off ─────────────────────
    private void fetchLocationThenProcess(String sender, String message) {
        boolean hasPermission =
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED;

        if (hasPermission) {
            locationClient.getLastLocation()
                    .addOnSuccessListener(loc -> {
                        // Format: "4.6280,-74.1419"  — Locale.US ensures dot as decimal separator
                        String ubicacion = (loc != null)
                                ? String.format(Locale.US, "%.4f,%.4f",
                                        loc.getLatitude(), loc.getLongitude())
                                : null;
                        exec.execute(() -> processIncoming(sender, message, ubicacion));
                    })
                    .addOnFailureListener(e ->
                            exec.execute(() -> processIncoming(sender, message, null)));
        } else {
            exec.execute(() -> processIncoming(sender, message, null));
        }
    }

    // ── Step 2: save to DB + enqueue WorkManager ──────────────────────────────
    private void processIncoming(String sender, String message, String ubicacion) {
        AppDatabase db = AppDatabase.getInstance(this);

        // Drop if sender is blocked
        if (db.smsDao().isSenderBlocked(sender) > 0) {
            Log.d(TAG, "Blocked sender — dropping: " + sender);
            return;
        }

        // Save immediately as "pending" (appears in inbox only after analysis)
        SmsMessage sms = new SmsMessage(sender, message, System.currentTimeMillis());
        sms.status = "pending";
        long rowId = db.smsDao().insert(sms);
        int dbId   = (int) rowId;

        Log.d(TAG, "Saved pending id=" + dbId + " from=" + sender + " ubicacion=" + ubicacion);

        // Build WorkManager input — pass ubicacion so the worker includes it in /predict
        Data.Builder dataBuilder = new Data.Builder()
                .putInt(SmsAnalysisWorker.KEY_DB_ID, dbId)
                .putString(SmsAnalysisWorker.KEY_SENDER, sender)
                .putString(SmsAnalysisWorker.KEY_MESSAGE, message);

        if (ubicacion != null) {
            dataBuilder.putString(SmsAnalysisWorker.KEY_UBICACION, ubicacion);
        }

        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest workRequest = new OneTimeWorkRequest.Builder(SmsAnalysisWorker.class)
                .setConstraints(constraints)
                .setInputData(dataBuilder.build())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .addTag("sms_analysis_" + dbId)
                .build();

        WorkManager.getInstance(this).enqueue(workRequest);

        Log.d(TAG, "WorkManager job enqueued for message id=" + dbId);

        if (!isNetworkAvailable()) {
            showPendingNotification();
        }
    }

    private boolean isNetworkAvailable() {
        try {
            android.net.ConnectivityManager cm =
                    (android.net.ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            android.net.Network net = cm.getActiveNetwork();
            if (net == null) return false;
            android.net.NetworkCapabilities caps = cm.getNetworkCapabilities(net);
            return caps != null && (
                    caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET));
        } catch (Exception e) { return false; }
    }

    private void showPendingNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        Intent i = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 1, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder b = new NotificationCompat.Builder(this, CH_PENDING)
                .setSmallIcon(R.drawable.ic_message)
                .setContentTitle("Mensajes en espera")
                .setContentText("Sin conexión. Se verificarán cuando haya internet.")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setAutoCancel(true)
                .setContentIntent(pi);

        nm.notify(999, b.build());
    }

    private void createPendingChannel() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm.getNotificationChannel(CH_PENDING) == null) {
            NotificationChannel p = new NotificationChannel(
                    CH_PENDING, "Mensajes en espera", NotificationManager.IMPORTANCE_LOW);
            p.setDescription("Mensajes recibidos sin conexión");
            nm.createNotificationChannel(p);
        }
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (exec != null) exec.shutdown();
    }
}
