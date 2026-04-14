package com.smishguard.app.workers;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.gson.Gson;
import com.smishguard.app.R;
import com.smishguard.app.api.SmishGuardApiClient;
import com.smishguard.app.database.AppDatabase;
import com.smishguard.app.database.SmsMessage;
import com.smishguard.app.models.ApiResponse;
import com.smishguard.app.ui.MainActivity;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * WorkManager Worker that analyzes a single SMS via the API.
 *
 * Input data keys:
 *   KEY_DB_ID    — local Room ID of the SmsMessage row (saved as "pending")
 *   KEY_SENDER   — sender string
 *   KEY_MESSAGE  — message body
 *   KEY_UBICACION — GPS coords as "4.6280,-74.1419" (optional, null if unavailable)
 */
public class SmsAnalysisWorker extends Worker {

    public static final String KEY_DB_ID     = "db_id";
    public static final String KEY_SENDER    = "sender";
    public static final String KEY_MESSAGE   = "message";
    public static final String KEY_UBICACION = "ubicacion"; // ← nuevo

    private static final String TAG        = "SmishGuard_Worker";
    private static final String CH_FRAUD   = "ch_fraud";
    private static final String CH_LEGIT   = "ch_legit";
    private static final String CH_PENDING = "ch_pending";

    private final Gson gson = new Gson();

    public SmsAnalysisWorker(@NonNull Context ctx, @NonNull WorkerParameters params) {
        super(ctx, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        int    dbId      = getInputData().getInt(KEY_DB_ID, -1);
        String sender    = getInputData().getString(KEY_SENDER);
        String message   = getInputData().getString(KEY_MESSAGE);
        String ubicacion = getInputData().getString(KEY_UBICACION); // puede ser null

        if (dbId < 0 || sender == null || message == null) {
            Log.e(TAG, "Invalid input data — aborting");
            return Result.failure();
        }

        Log.d(TAG, "doWork id=" + dbId + " ubicacion=" + ubicacion);

        AppDatabase db = AppDatabase.getInstance(getApplicationContext());

        // Check if sender was blocked while this job was queued
        if (db.smsDao().isSenderBlocked(sender) > 0) {
            Log.d(TAG, "Sender blocked — deleting queued message");
            db.smsDao().deleteById(dbId);
            return Result.success();
        }

        // Make synchronous API call using CountDownLatch
        SmishGuardApiClient apiClient = new SmishGuardApiClient(getApplicationContext());

        CountDownLatch latch   = new CountDownLatch(1);
        AtomicBoolean  success = new AtomicBoolean(false);
        AtomicReference<String> errorRef = new AtomicReference<>(null);

        // Call the overload that includes ubicacion ("4.6280,-74.1419" or null)
        apiClient.analyzeMessage(message, sender, ubicacion, new SmishGuardApiClient.ApiCallback() {
            @Override
            public void onSuccess(ApiResponse response) {
                try {
                    SmsMessage existing = db.smsDao().getMessageById(dbId);
                    if (existing != null) {
                        existing.isFraud          = response.isEsFraudulento();
                        existing.fraudProbability = response.getProbabilidadFraude();
                        existing.confidenceLevel  = response.getNivelConfianza();
                        existing.analysisResult   = response.getMensajeResultado();
                        existing.apiRecordId      = response.getIdRegistro();
                        existing.isBlocked        = response.isEsFraudulento();
                        existing.status           = "analyzed";
                        if (response.getFactoresRiesgo() != null)
                            existing.riskFactors = gson.toJson(response.getFactoresRiesgo());
                        db.smsDao().update(existing);
                        Log.d(TAG, "Message " + dbId + " analyzed. Fraud=" + response.isEsFraudulento()
                                + " ubicacion_sent=" + (ubicacion != null ? ubicacion : "none"));
                    }
                    success.set(true);
                    sendNotification(response.isEsFraudulento(), sender, message,
                            (int)(response.getProbabilidadFraude() * 100));
                } finally {
                    latch.countDown();
                }
            }

            @Override
            public void onFailure(String error) {
                errorRef.set(error);
                latch.countDown();
            }
        });

        // Wait for the async callback (max 20 seconds)
        try {
            latch.await(20, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Result.retry();
        }

        if (success.get()) {
            return Result.success();
        } else {
            Log.w(TAG, "API call failed: " + errorRef.get() + " — will retry");
            return Result.retry();
        }
    }

    // ── Notifications ─────────────────────────────────────────────────────────
    private void sendNotification(boolean fraud, String sender, String msg, int pct) {
        Context ctx = getApplicationContext();
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        ensureChannels(nm);

        Intent i = new Intent(ctx, MainActivity.class);
        if (fraud) i.putExtra("open_tab", "fraud");
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder b;
        if (fraud) {
            b = new NotificationCompat.Builder(ctx, CH_FRAUD)
                    .setSmallIcon(R.drawable.ic_warning)
                    .setContentTitle("SMS Fraudulento Detectado")
                    .setContentText("De: " + sender + " — Riesgo: " + pct + "%")
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText("De: " + sender + "\n" + msg + "\n\nBloqueado automáticamente"))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true).setContentIntent(pi).setColor(0xFFFF4D6A);
        } else {
            b = new NotificationCompat.Builder(ctx, CH_LEGIT)
                    .setSmallIcon(R.drawable.ic_message)
                    .setContentTitle("SMS de " + sender)
                    .setContentText(msg)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true).setContentIntent(pi);
        }
        nm.notify((int) System.currentTimeMillis(), b.build());
    }

    private void ensureChannels(NotificationManager nm) {
        if (nm.getNotificationChannel(CH_FRAUD) == null) {
            NotificationChannel f = new NotificationChannel(CH_FRAUD, "Fraudes",
                    NotificationManager.IMPORTANCE_HIGH);
            f.enableVibration(true);
            nm.createNotificationChannel(f);
        }
        if (nm.getNotificationChannel(CH_LEGIT) == null) {
            nm.createNotificationChannel(new NotificationChannel(CH_LEGIT, "Legítimos",
                    NotificationManager.IMPORTANCE_DEFAULT));
        }
        if (nm.getNotificationChannel(CH_PENDING) == null) {
            NotificationChannel p = new NotificationChannel(CH_PENDING, "Mensajes en espera",
                    NotificationManager.IMPORTANCE_LOW);
            p.setDescription("Mensajes recibidos sin conexión, pendientes de análisis");
            nm.createNotificationChannel(p);
        }
    }
}
