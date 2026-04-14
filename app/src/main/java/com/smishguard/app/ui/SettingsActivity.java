package com.smishguard.app.ui;

import android.app.role.RoleManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Telephony;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.smishguard.app.R;
import com.smishguard.app.api.PrefsManager;

public class SettingsActivity extends AppCompatActivity {

    private static final int REQUEST_DEFAULT_SMS = 300;

    private SwitchMaterial switchElder;
    private TextView tvElderDesc, tvDefaultStatus;
    private Spinner spinnerAge;
    private Button btnSetDefault;
    private PrefsManager prefs;

    private static final String[] AGE_GROUPS = {
            "Menor de 18", "18-24", "25-34", "35-44", "45-54", "55-64", "65+"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = new PrefsManager(this);

        // Apply correct theme based on elder mode
        setContentView(R.layout.activity_settings);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Configuración");
        }

        switchElder    = findViewById(R.id.switchElderMode);
        tvElderDesc    = findViewById(R.id.tvElderDesc);
        spinnerAge     = findViewById(R.id.spinnerAge);
        btnSetDefault  = findViewById(R.id.btnSetDefault);
        tvDefaultStatus= findViewById(R.id.tvDefaultStatus);

        // Age spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, AGE_GROUPS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAge.setAdapter(adapter);

        // Restore saved values
        switchElder.setChecked(prefs.isElderMode());
        updateElderDesc(prefs.isElderMode());
        String saved = prefs.getAgeGroup();
        for (int i = 0; i < AGE_GROUPS.length; i++)
            if (AGE_GROUPS[i].equals(saved)) { spinnerAge.setSelection(i); break; }

        switchElder.setOnCheckedChangeListener((btn, checked) -> {
            prefs.setElderMode(checked);
            updateElderDesc(checked);
        });

        spinnerAge.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                prefs.setAgeGroup(AGE_GROUPS[pos]);
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        // Default SMS app
        updateDefaultStatus();
        btnSetDefault.setOnClickListener(v -> requestDefaultSmsApp());
    }

    @Override protected void onResume() {
        super.onResume();
        updateDefaultStatus();
    }

    private void updateElderDesc(boolean on) {
        tvElderDesc.setText(on
                ? "Activado: texto más grande y botones más prominentes."
                : "Activa para una interfaz más sencilla y accesible.");
    }

    private void updateDefaultStatus() {
        boolean isDefault = isDefaultSmsApp();
        if (tvDefaultStatus != null) {
            if (isDefault) {
                tvDefaultStatus.setText("✓ SmishGuard es la app de SMS predeterminada");
                tvDefaultStatus.setVisibility(View.VISIBLE);
                if (btnSetDefault != null) btnSetDefault.setEnabled(false);
            } else {
                tvDefaultStatus.setVisibility(View.GONE);
                if (btnSetDefault != null) btnSetDefault.setEnabled(true);
            }
        }
    }

    private boolean isDefaultSmsApp() {
        try {
            String defaultApp = Telephony.Sms.getDefaultSmsPackage(this);
            return getPackageName().equals(defaultApp);
        } catch (Exception e) { return false; }
    }

    private void requestDefaultSmsApp() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            RoleManager roleManager = (RoleManager) getSystemService(ROLE_SERVICE);
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_SMS)
                    && !roleManager.isRoleHeld(RoleManager.ROLE_SMS)) {
                Intent intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_SMS);
                startActivityForResult(intent, REQUEST_DEFAULT_SMS);
            }
        } else {
            Intent intent = new Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT);
            intent.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, getPackageName());
            startActivityForResult(intent, REQUEST_DEFAULT_SMS);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_DEFAULT_SMS) updateDefaultStatus();
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
