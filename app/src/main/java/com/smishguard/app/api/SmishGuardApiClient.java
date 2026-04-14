package com.smishguard.app.api;

import android.content.Context;
import com.google.gson.Gson;
import com.smishguard.app.models.ApiResponse;
import com.smishguard.app.models.FeedbackResponse;
import org.json.JSONObject;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import okhttp3.*;

public class SmishGuardApiClient {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private final OkHttpClient http;
    private final Gson gson;
    private final PrefsManager prefs;

    public interface ApiCallback      { void onSuccess(ApiResponse r);      void onFailure(String e); }
    public interface FeedbackCallback { void onSuccess(FeedbackResponse r); void onFailure(String e); }

    public SmishGuardApiClient(Context ctx) {
        prefs = new PrefsManager(ctx);
        gson  = new Gson();
        http  = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build();
    }

    // ── POST /predict (sin ubicación — mantiene compatibilidad) ───────────────
    public void analyzeMessage(String mensaje, String remitente, ApiCallback cb) {
        analyzeMessage(mensaje, remitente, null, cb);
    }

    // ── POST /predict (con ubicación) ─────────────────────────────────────────
    // ubicacion formato: "4.6280,-74.1419"
    public void analyzeMessage(String mensaje, String remitente, String ubicacion, ApiCallback cb) {
        try {
            JSONObject body = new JSONObject();
            body.put("mensaje",   mensaje);
            body.put("remitente", remitente);
            if (ubicacion != null && !ubicacion.isEmpty()) {
                body.put("ubicacion", ubicacion);
            }
            post(prefs.getApiUrl(), body.toString(), new Callback() {
                @Override public void onFailure(Call c, IOException e) { cb.onFailure("Conexión: " + e.getMessage()); }
                @Override public void onResponse(Call c, Response r) throws IOException {
                    String raw = r.body() != null ? r.body().string() : "";
                    if (r.isSuccessful()) cb.onSuccess(gson.fromJson(raw, ApiResponse.class));
                    else cb.onFailure("Servidor " + r.code());
                }
            });
        } catch (Exception e) { cb.onFailure(e.getMessage()); }
    }

    // ── POST /feedback/false-negative (sin ubicación — compatibilidad) ────────
    public void reportFalseNegative(String messageBody, String senderNumber,
                                     double detectionScore, String deviceId,
                                     String ageGroup, FeedbackCallback cb) {
        reportFalseNegative(messageBody, senderNumber, detectionScore, deviceId, ageGroup, null, cb);
    }

    // ── POST /feedback/false-negative (con ubicación) ─────────────────────────
    // ubicacion formato: "4.6280,-74.1419"  — null si no está disponible
    public void reportFalseNegative(String messageBody, String senderNumber,
                                     double detectionScore, String deviceId,
                                     String ageGroup, String ubicacion,
                                     FeedbackCallback cb) {
        try {
            JSONObject body = new JSONObject();
            body.put("message_body",    messageBody);
            body.put("sender_number",   senderNumber);
            body.put("detection_score", detectionScore);
            body.put("device_id",       deviceId);
            body.put("age_group",       ageGroup);
            body.put("device_type",     "Android");
            if (ubicacion != null && !ubicacion.isEmpty()) {
                body.put("ubicacion", ubicacion);  // ej: "4.6280,-74.1419"
            }
            post(prefs.getFeedbackBaseUrl() + "/false-negative", body.toString(), new Callback() {
                @Override public void onFailure(Call c, IOException e) { cb.onFailure("Conexión: " + e.getMessage()); }
                @Override public void onResponse(Call c, Response r) throws IOException {
                    String raw = r.body() != null ? r.body().string() : "";
                    if (r.isSuccessful()) cb.onSuccess(gson.fromJson(raw, FeedbackResponse.class));
                    else cb.onFailure("Error " + r.code() + ": " + raw);
                }
            });
        } catch (Exception e) { cb.onFailure(e.getMessage()); }
    }

    // ── POST /feedback/false-positive (fraude → legítimo) ────────────────────
    public void reportFalsePositive(int apiMessageId, String deviceId,
                                     String ageGroup, FeedbackCallback cb) {
        try {
            JSONObject body = new JSONObject();
            body.put("message_id",  apiMessageId);
            body.put("device_id",   deviceId);
            body.put("age_group",   ageGroup);
            body.put("device_type", "Android");
            post(prefs.getFeedbackBaseUrl() + "/false-positive", body.toString(), new Callback() {
                @Override public void onFailure(Call c, IOException e) { cb.onFailure("Conexión: " + e.getMessage()); }
                @Override public void onResponse(Call c, Response r) throws IOException {
                    String raw = r.body() != null ? r.body().string() : "";
                    if (r.isSuccessful()) cb.onSuccess(gson.fromJson(raw, FeedbackResponse.class));
                    else if (r.code() == 404) cb.onFailure("Mensaje no encontrado en servidor (ID " + apiMessageId + ")");
                    else cb.onFailure("Error " + r.code() + ": " + raw);
                }
            });
        } catch (Exception e) { cb.onFailure(e.getMessage()); }
    }

    private void post(String url, String json, Callback cb) {
        Request req = new Request.Builder()
                .url(url)
                .post(RequestBody.create(json, JSON))
                .addHeader("Content-Type", "application/json")
                .addHeader("X-API-Key", prefs.getApiKey())
                .build();
        http.newCall(req).enqueue(cb);
    }
}
