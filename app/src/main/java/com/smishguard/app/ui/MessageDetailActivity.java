package com.smishguard.app.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.text.method.LinkMovementMethod;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.app.ActivityCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.smishguard.app.R;
import com.smishguard.app.api.PrefsManager;
import com.smishguard.app.api.SmishGuardApiClient;
import com.smishguard.app.database.AppDatabase;
import com.smishguard.app.database.SmsMessage;
import com.smishguard.app.models.FeedbackResponse;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;

public class MessageDetailActivity extends AppCompatActivity {

    private TextView tvSender, tvMessage, tvDate, tvStatus,
                     tvProbability, tvConfidence, tvRiskFactors, tvApiResult;
    private View fraudBanner, legitBanner, riskFactorsContainer;
    private ImageButton btnMenu;
    private ProgressBar progressBar;
    private ExecutorService exec;
    private SmishGuardApiClient apiClient;
    private PrefsManager prefs;
    private FusedLocationProviderClient locationClient;
    private boolean elderMode;
    private SmsMessage currentMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs          = new PrefsManager(this);
        elderMode      = prefs.isElderMode();
        exec           = Executors.newSingleThreadExecutor();
        apiClient      = new SmishGuardApiClient(this);
        locationClient = LocationServices.getFusedLocationProviderClient(this);

        setContentView(elderMode
                ? R.layout.activity_message_detail_elder
                : R.layout.activity_message_detail);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        View backBtn = findViewById(R.id.btnDetailBack);
        if (backBtn != null) backBtn.setOnClickListener(v -> finish());

        initViews();
        int id = getIntent().getIntExtra("message_id", -1);
        if (id >= 0) loadMessage(id);
    }

    private void initViews() {
        tvSender             = findViewById(R.id.tvSender);
        tvMessage            = findViewById(R.id.tvMessage);
        tvDate               = findViewById(R.id.tvDate);
        tvStatus             = findViewById(R.id.tvStatus);
        tvProbability        = findViewById(R.id.tvProbability);
        tvConfidence         = findViewById(R.id.tvConfidence);
        tvRiskFactors        = findViewById(R.id.tvRiskFactors);
        tvApiResult          = findViewById(R.id.tvApiResult);
        fraudBanner          = findViewById(R.id.fraudBanner);
        legitBanner          = findViewById(R.id.legitBanner);
        riskFactorsContainer = findViewById(R.id.riskFactorsContainer);
        btnMenu              = findViewById(R.id.btnMenu);
        progressBar          = findViewById(R.id.progressBar);
    }

    private void loadMessage(int id) {
        exec.execute(() -> {
            SmsMessage msg = AppDatabase.getInstance(this).smsDao().getMessageById(id);
            AppDatabase.getInstance(this).smsDao().markAsRead(id);
            if (msg != null) runOnUiThread(() -> display(msg));
        });
    }

    @SuppressLint("SetTextI18n")
    private void display(SmsMessage msg) {
        this.currentMessage = msg;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.getDefault());

        tvSender.setText(msg.sender);
        tvDate.setText(sdf.format(new Date(msg.timestamp)));

        tvMessage.setText(msg.message);
        if (msg.isFraud) {
            tvMessage.setMovementMethod(null);
            tvMessage.setLinksClickable(false);
        } else {
            tvMessage.setMovementMethod(LinkMovementMethod.getInstance());
            android.text.util.Linkify.addLinks(tvMessage, android.text.util.Linkify.WEB_URLS);
        }

        if (msg.isFraud) {
            if (!elderMode) showFraudAlertDialog();
            else showElderFraudAlert();

            fraudBanner.setVisibility(View.VISIBLE);
            legitBanner.setVisibility(View.GONE);
            tvStatus.setText(elderMode ? "⛔ MENSAJE PELIGROSO" : "Mensaje fraudulento");
            tvStatus.setTextColor(Color.parseColor("#FF4D6A"));

            int pct = (int)(msg.fraudProbability * 100);
            tvProbability.setText((elderMode ? "Riesgo: " : "Probabilidad de fraude: ") + pct + "%");
            tvConfidence.setText(msg.confidenceLevel != null ? msg.confidenceLevel : "");

            if (msg.riskFactors != null && !msg.riskFactors.isEmpty()) {
                Gson gson = new Gson();
                Type t = new TypeToken<List<String>>(){}.getType();
                List<String> factors = gson.fromJson(msg.riskFactors, t);
                StringBuilder sb = new StringBuilder();
                for (String f : factors) sb.append("• ").append(f.replace("_", " ")).append("\n");
                tvRiskFactors.setText(sb.toString().trim());
                if (riskFactorsContainer != null) riskFactorsContainer.setVisibility(View.VISIBLE);
            }

            if (msg.analysisResult != null && !msg.analysisResult.isEmpty()) {
                tvApiResult.setText(cleanResult(msg.analysisResult));
                tvApiResult.setVisibility(View.VISIBLE);
            }
        } else {
            fraudBanner.setVisibility(View.GONE);
            legitBanner.setVisibility(View.VISIBLE);
            tvStatus.setText(elderMode ? "✅ Mensaje Seguro" : "Mensaje seguro");
            tvStatus.setTextColor(Color.parseColor("#00D68F"));
            tvProbability.setText(elderMode ? "Este mensaje no es peligroso" : "Sin indicadores de fraude");
            tvConfidence.setText("Verificado correctamente");

            if (msg.analysisResult != null && !msg.analysisResult.isEmpty()) {
                tvApiResult.setText(cleanResult(msg.analysisResult));
                tvApiResult.setVisibility(View.VISIBLE);
            }
        }

        // 3-dot menu — non-elder only
        if (!elderMode && btnMenu != null) {
            btnMenu.setVisibility(View.VISIBLE);
            btnMenu.setOnClickListener(v -> showActionsMenu(v, msg));
        }
    }

    // ── 3-dot popup menu ──────────────────────────────────────────────────────
    private void showActionsMenu(View anchor, SmsMessage msg) {
        exec.execute(() -> {
            boolean blocked = AppDatabase.getInstance(this)
                    .smsDao().isSenderBlocked(msg.sender) > 0;
            runOnUiThread(() -> buildAndShowMenu(anchor, msg, blocked));
        });
    }

    private void buildAndShowMenu(View anchor, SmsMessage msg, boolean senderBlocked) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add(0, 1, 0, "Eliminar mensaje");
        if (senderBlocked) {
            popup.getMenu().add(0, 5, 1, "Desbloquear remitente");
        } else {
            popup.getMenu().add(0, 2, 1, "Bloquear remitente");
        }
        if (msg.isFraud) {
            popup.getMenu().add(0, 3, 2, "Marcar como legítimo");
        } else {
            popup.getMenu().add(0, 4, 2, "Marcar como fraudulento");
        }
        popup.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1: confirmDelete(msg);          return true;
                case 2: blockSender(msg.sender);     return true;
                case 5: unblockSender(msg.sender);   return true;
                case 3: confirmFalsePositive(msg);   return true;
                case 4: confirmFalseNegative(msg);   return true;
            }
            return false;
        });
        popup.show();
    }

    // ── Block / Unblock ───────────────────────────────────────────────────────
    private void blockSender(String sender) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Bloquear remitente")
                .setMessage("¿Bloquear mensajes de \"" + sender + "\"?\n\nSus mensajes futuros serán ignorados automáticamente.")
                .setPositiveButton("Bloquear", (d, w) -> exec.execute(() -> {
                    AppDatabase.getInstance(this).smsDao().blockSender(sender);
                    runOnUiThread(() -> { Toast.makeText(this, "Remitente bloqueado", Toast.LENGTH_SHORT).show(); finish(); });
                }))
                .setNegativeButton("Cancelar", null).show();
    }

    private void unblockSender(String sender) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Desbloquear remitente")
                .setMessage("¿Permitir mensajes de \"" + sender + "\" de nuevo?")
                .setPositiveButton("Desbloquear", (d, w) -> exec.execute(() -> {
                    AppDatabase.getInstance(this).smsDao().unblockSender(sender);
                    runOnUiThread(() -> { Toast.makeText(this, "Remitente desbloqueado", Toast.LENGTH_SHORT).show(); finish(); });
                }))
                .setNegativeButton("Cancelar", null).show();
    }

    private void confirmDelete(SmsMessage msg) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar mensaje")
                .setMessage("¿Eliminar este mensaje de forma permanente?")
                .setPositiveButton("Eliminar", (d, w) -> exec.execute(() -> {
                    AppDatabase.getInstance(this).smsDao().deleteById(msg.id);
                    runOnUiThread(this::finish);
                }))
                .setNegativeButton("Cancelar", null).show();
    }

    // ── False-negative: legítimo → fraude ────────────────────────────────────
    private void confirmFalseNegative(SmsMessage msg) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("¿Reportar como fraudulento?")
                .setMessage("Enviarás un reporte indicando que este mensaje es fraude aunque no fue detectado así.")
                .setPositiveButton("Reportar", (d, w) -> fetchLocationThenReportFraud(msg))
                .setNegativeButton("Cancelar", null).show();
    }

    /**
     * Get current GPS location, then call /feedback/false-negative with it.
     * If location is unavailable, sends the report without ubicacion.
     */
    private void fetchLocationThenReportFraud(SmsMessage msg) {
        setLoading(true);

        boolean hasPermission =
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED;

        if (hasPermission) {
            locationClient.getLastLocation()
                    .addOnSuccessListener(loc -> {
                        String ubicacion = null;
                        if (loc != null) {
                            ubicacion = String.format(Locale.US, "%.4f,%.4f",
                                    loc.getLatitude(), loc.getLongitude());
                        }
                        doFalseNegative(msg, ubicacion);
                    })
                    .addOnFailureListener(e -> doFalseNegative(msg, null));
        } else {
            doFalseNegative(msg, null);
        }
    }

    private void doFalseNegative(SmsMessage msg, String ubicacion) {
        apiClient.reportFalseNegative(
                msg.message, msg.sender, msg.fraudProbability,
                getAndroidId(), prefs.getAgeGroup(), ubicacion,
                new SmishGuardApiClient.FeedbackCallback() {
                    @Override public void onSuccess(FeedbackResponse r) {
                        runOnUiThread(() -> {
                            setLoading(false);
                            exec.execute(() -> {
                                AppDatabase db = AppDatabase.getInstance(MessageDetailActivity.this);
                                db.smsDao().markAsFraud(msg.id);
                                if (r.getMessageId() > 0)
                                    db.smsDao().updateApiRecordId(msg.id, r.getMessageId());
                            });
                            showResult("Reportado como fraudulento. Gracias.");
                        });
                    }
                    @Override public void onFailure(String err) {
                        runOnUiThread(() -> { setLoading(false); showError(err); });
                    }
                });
    }

    // ── False-positive: fraude → legítimo ────────────────────────────────────
    private void confirmFalsePositive(SmsMessage msg) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("¿Marcar como legítimo?")
                .setMessage("Enviarás un reporte indicando que este mensaje fue marcado como fraude por error.")
                .setPositiveButton("Corregir", (d, w) -> doFalsePositive(msg))
                .setNegativeButton("Cancelar", null).show();
    }

    private void doFalsePositive(SmsMessage msg) {
        if (msg.apiRecordId <= 0) {
            exec.execute(() -> {
                AppDatabase.getInstance(this).smsDao().markAsLegitimate(msg.id);
                runOnUiThread(() -> showResult("Mensaje marcado como legítimo."));
            });
            return;
        }
        setLoading(true);
        apiClient.reportFalsePositive(msg.apiRecordId, getAndroidId(), prefs.getAgeGroup(),
                new SmishGuardApiClient.FeedbackCallback() {
                    @Override public void onSuccess(FeedbackResponse r) {
                        runOnUiThread(() -> { setLoading(false);
                            exec.execute(() -> AppDatabase.getInstance(MessageDetailActivity.this)
                                    .smsDao().markAsLegitimate(msg.id));
                            showResult("Mensaje corregido como legítimo.");
                        });
                    }
                    @Override public void onFailure(String err) {
                        runOnUiThread(() -> { setLoading(false); showError(err); });
                    }
                });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    @SuppressLint("HardwareIds")
    private String getAndroidId() {
        try { return Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID); }
        catch (Exception e) { return "unknown_device"; }
    }

    private void setLoading(boolean on) {
        if (progressBar != null) progressBar.setVisibility(on ? View.VISIBLE : View.GONE);
        if (btnMenu != null) btnMenu.setEnabled(!on);
    }

    private void showFraudAlertDialog() {
        new MaterialAlertDialogBuilder(this)
                .setIcon(R.drawable.ic_warning)
                .setTitle("Zona de mensajes fraudulentos")
                .setMessage("• Los enlaces están deshabilitados\n• No compartas información con este remitente")
                .setPositiveButton("Entendido", null)
                .setCancelable(false).show();
    }

    private void showElderFraudAlert() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("⛔ ¡Cuidado!")
                .setMessage("Este mensaje es PELIGROSO.\n\nNo hagas clic en ningún enlace.\nNo llames al número remitente.\nNo des información personal.")
                .setPositiveButton("Entendido", null)
                .setCancelable(false).show();
    }

    private void showResult(String msg) {
        new MaterialAlertDialogBuilder(this).setTitle("Listo").setMessage(msg)
                .setPositiveButton("OK", (d, w) -> finish()).show();
    }

    private void showError(String msg) {
        new MaterialAlertDialogBuilder(this).setTitle("Error").setMessage(msg)
                .setPositiveButton("OK", null).show();
    }

    private String cleanResult(String raw) {
        if (raw == null) return "";
        return raw.replaceAll("\\s+con\\s+ID\\s+\\d+\\.?", "")
                  .replaceAll("\\s+ID\\s+\\d+\\.?$", "")
                  .replaceAll("^[⚠️✅ℹ️]+\\s*", "").trim();
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (exec != null) exec.shutdown();
    }
}
