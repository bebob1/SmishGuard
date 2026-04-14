package com.smishguard.app.ui;

import android.Manifest;
import android.app.PendingIntent;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.telephony.SmsManager;
import android.text.*;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.smishguard.app.R;
import com.smishguard.app.api.PrefsManager;
import com.smishguard.app.database.AppDatabase;
import com.smishguard.app.database.SmsMessage;
import java.util.concurrent.*;

public class SendMessageActivity extends AppCompatActivity {

    private static final int PICK_CONTACT  = 201;
    private static final int REQ_SMS_PERM  = 202;
    private static final int REQ_CONTACT_PERM = 203;
    private static final String SMS_SENT_ACTION = "com.smishguard.SMS_SENT";

    private EditText etRecipient, etMessageBody;
    private Button btnSend, btnPickContact;
    private TextView tvCharCount;
    private ProgressBar progressBar;
    private ImageButton btnBack;
    private PrefsManager prefs;
    private ExecutorService exec;

    private BroadcastReceiver sentReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new PrefsManager(this);
        exec  = Executors.newSingleThreadExecutor();

        setContentView(R.layout.activity_send_message);

        etRecipient   = findViewById(R.id.etRecipient);
        etMessageBody = findViewById(R.id.etMessageBody);
        btnSend       = findViewById(R.id.btnSend);
        btnPickContact= findViewById(R.id.btnPickContact);
        tvCharCount   = findViewById(R.id.tvCharCount);
        progressBar   = findViewById(R.id.progressBar);
        btnBack       = findViewById(R.id.btnBack);

        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        // Char counter
        etMessageBody.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                int left = 160 - s.length();
                tvCharCount.setText(String.valueOf(left));
                tvCharCount.setTextColor(left < 20
                        ? getColor(R.color.n_danger)
                        : getColor(R.color.n_text_secondary));
            }
        });

        btnPickContact.setOnClickListener(v -> pickContact());
        btnSend.setOnClickListener(v -> attemptSend());
    }

    private void pickContact() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS}, REQ_CONTACT_PERM);
            return;
        }
        Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
        startActivityForResult(intent, PICK_CONTACT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_CONTACT && resultCode == RESULT_OK && data != null) {
            Uri contactUri = data.getData();
            if (contactUri == null) return;
            try (Cursor cursor = getContentResolver().query(contactUri,
                    new String[]{ContactsContract.CommonDataKinds.Phone.NUMBER,
                                 ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME},
                    null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    String number = cursor.getString(0);
                    String name   = cursor.getString(1);
                    etRecipient.setText(number != null ? number.replaceAll("\\s+", "") : "");
                    // Show name as hint if available
                    if (name != null && !name.isEmpty())
                        etRecipient.setHint(name);
                }
            } catch (Exception e) {
                Toast.makeText(this, "No se pudo leer el contacto", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == REQ_CONTACT_PERM && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) pickContact();
        if (code == REQ_SMS_PERM && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) attemptSend();
    }

    private void attemptSend() {
        String recipient = etRecipient.getText().toString().trim();
        String body      = etMessageBody.getText().toString().trim();

        if (recipient.isEmpty()) {
            etRecipient.setError("Ingresa un número"); etRecipient.requestFocus(); return;
        }
        if (body.isEmpty()) {
            etMessageBody.setError("Escribe un mensaje"); etMessageBody.requestFocus(); return;
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, REQ_SMS_PERM);
            return;
        }
        sendSms(recipient, body);
    }

    @SuppressWarnings("deprecation")
    private void sendSms(String recipient, String body) {
        setLoading(true);

        PendingIntent sentPI = PendingIntent.getBroadcast(this, 0,
                new Intent(SMS_SENT_ACTION), PendingIntent.FLAG_IMMUTABLE);

        sentReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context ctx, Intent intent) {
                setLoading(false);
                unregisterReceiver(this);
                if (getResultCode() == RESULT_OK) {
                    saveSentMessage(recipient, body);
                    Toast.makeText(ctx, "Mensaje enviado", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(ctx, "Error al enviar. Verifica el número.", Toast.LENGTH_LONG).show();
                }
            }
        };
        registerReceiver(sentReceiver, new IntentFilter(SMS_SENT_ACTION));

        try {
            SmsManager.getDefault().sendTextMessage(recipient, null, body, sentPI, null);
        } catch (Exception e) {
            setLoading(false);
            unregisterReceiver(sentReceiver);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void saveSentMessage(String recipient, String body) {
        exec.execute(() -> {
            SmsMessage sms = new SmsMessage(recipient, body, System.currentTimeMillis());
            sms.direction = "sent";
            sms.isRead    = true;
            AppDatabase.getInstance(this).smsDao().insert(sms);
        });
    }

    private void setLoading(boolean on) {
        runOnUiThread(() -> {
            if (progressBar != null) progressBar.setVisibility(on ? View.VISIBLE : View.GONE);
            if (btnSend != null) btnSend.setEnabled(!on);
            if (btnPickContact != null) btnPickContact.setEnabled(!on);
        });
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        try { if (sentReceiver != null) unregisterReceiver(sentReceiver); } catch (Exception ignored) {}
        if (exec != null) exec.shutdown();
    }
}
