package com.smishguard.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.smishguard.app.R;
import com.smishguard.app.api.PrefsManager;

public class OnboardingActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PrefsManager prefs = new PrefsManager(this);
        if (prefs.isOnboardingDone()) { goMain(); return; }

        setContentView(R.layout.activity_onboarding);

        ((Button) findViewById(R.id.btnElderYes)).setOnClickListener(v -> {
            prefs.setElderMode(true);
            prefs.setAgeGroup("65+");
            prefs.setOnboardingDone(true);
            goMain();
        });
        ((Button) findViewById(R.id.btnElderNo)).setOnClickListener(v -> {
            prefs.setElderMode(false);
            prefs.setAgeGroup("25-34");
            prefs.setOnboardingDone(true);
            goMain();
        });
    }

    private void goMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
