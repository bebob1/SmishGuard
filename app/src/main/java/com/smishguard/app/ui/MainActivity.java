package com.smishguard.app.ui;

import android.Manifest;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.smishguard.app.R;
import com.smishguard.app.api.PrefsManager;
import com.smishguard.app.database.AppDatabase;
import com.smishguard.app.database.SmsMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final int PERM_CODE = 100;
    private static final String[] PERMISSIONS = {
            Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS,
            Manifest.permission.SEND_SMS, Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.READ_CONTACTS
    };

    private RecyclerView recyclerView;
    private SmsAdapter adapter;
    private BottomNavigationView bottomNav;
    private View emptyState, topBar, selectionBar;
    private TextView tvTabTitle, tvSubtitle, tvEmptyState, tvSelectionCount;
    private ImageButton btnCancelSelection, btnDeleteSelected;
    private Button btnTabInbox, btnTabFraud, btnElderCompose, btnElderSettings;

    private AppDatabase db;
    private PrefsManager prefs;
    private boolean elderMode;
    private boolean ignoreNavCallback = false;
    private LiveData<List<SmsMessage>> activeLiveData = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs     = new PrefsManager(this);
        elderMode = prefs.isElderMode();
        setContentView(elderMode ? R.layout.activity_main_elder : R.layout.activity_main);

        db = AppDatabase.getInstance(this);
        bindViews();
        setupRecyclerView();
        setupNav();
        requestMissingPermissions();
        promptNotificationAccess();

        String tab = getIntent().getStringExtra("open_tab");
        if ("fraud".equals(tab)) loadTab(true);
        else loadTab(false);
    }

    @Override protected void onResume() {
        super.onResume();
        if (prefs.isElderMode() != elderMode) recreate();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if ("fraud".equals(intent.getStringExtra("open_tab"))) loadTab(true);
    }

    @Override public void onBackPressed() {
        if (adapter.isInSelectionMode()) {
            adapter.clearSelection();
        } else {
            super.onBackPressed();
        }
    }

    private void bindViews() {
        recyclerView    = findViewById(R.id.recyclerView);
        emptyState      = findViewById(R.id.emptyState);
        tvEmptyState    = findViewById(R.id.tvEmptyState);
        tvTabTitle      = findViewById(R.id.tvTabTitle);
        tvSubtitle      = findViewById(R.id.tvSubtitle);
        bottomNav       = findViewById(R.id.bottomNav);
        topBar          = findViewById(R.id.topBar);
        selectionBar    = findViewById(R.id.selectionBar);
        tvSelectionCount= (TextView) selectionBar.findViewById(R.id.tvSelectionCount);
        btnCancelSelection = (ImageButton) selectionBar.findViewById(R.id.btnCancelSelection);
        btnDeleteSelected  = (ImageButton) selectionBar.findViewById(R.id.btnDeleteSelected);

        if (elderMode) {
            btnTabInbox      = findViewById(R.id.btnTabInbox);
            btnTabFraud      = findViewById(R.id.btnTabFraud);
            btnElderCompose  = findViewById(R.id.btnElderCompose);
            btnElderSettings = findViewById(R.id.btnElderSettings);
        }

        btnCancelSelection.setOnClickListener(v -> adapter.clearSelection());
        btnDeleteSelected.setOnClickListener(v -> confirmDeleteSelected());
    }

    private void setupRecyclerView() {
        adapter = new SmsAdapter(new ArrayList<>(), false, elderMode, msg -> {
            Intent i = new Intent(this, MessageDetailActivity.class);
            i.putExtra("message_id", msg.id);
            startActivity(i);
        });
        adapter.setOnSelectionChanged(count -> {
            if (count > 0) {
                topBar.setVisibility(View.GONE);
                selectionBar.setVisibility(View.VISIBLE);
                tvSelectionCount.setText(count + (count == 1 ? " seleccionado" : " seleccionados"));
            } else {
                topBar.setVisibility(View.VISIBLE);
                selectionBar.setVisibility(View.GONE);
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void confirmDeleteSelected() {
        List<Integer> ids = adapter.getSelectedIds();
        if (ids.isEmpty()) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar " + ids.size() + " mensaje" + (ids.size() > 1 ? "s" : ""))
                .setMessage("¿Eliminar los mensajes seleccionados de forma permanente?")
                .setPositiveButton("Eliminar", (d, w) -> {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        db.smsDao().deleteByIds(ids);
                        runOnUiThread(() -> adapter.clearSelection());
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void setupNav() {
        if (elderMode) {
            if (btnTabInbox != null)      btnTabInbox.setOnClickListener(v -> loadTab(false));
            if (btnTabFraud != null)      btnTabFraud.setOnClickListener(v -> loadTab(true));
            if (btnElderCompose != null)  btnElderCompose.setOnClickListener(v ->
                    startActivity(new Intent(this, SendMessageActivity.class)));
            if (btnElderSettings != null) btnElderSettings.setOnClickListener(v ->
                    startActivity(new Intent(this, SettingsActivity.class)));
        } else {
            if (bottomNav != null) {
                bottomNav.setOnItemSelectedListener(item -> {
                    if (ignoreNavCallback) return true;
                    int id = item.getItemId();
                    if (id == R.id.nav_inbox)    { loadTab(false); return true; }
                    if (id == R.id.nav_fraud)    { loadTab(true);  return true; }
                    if (id == R.id.nav_compose)  { startActivity(new Intent(this, SendMessageActivity.class)); return false; }
                    if (id == R.id.nav_settings) { startActivity(new Intent(this, SettingsActivity.class)); return false; }
                    return false;
                });
            }
        }
    }

    private void loadTab(boolean fraud) {
        // Cancel any active selection
        if (adapter.isInSelectionMode()) adapter.clearSelection();

        if (tvTabTitle != null) tvTabTitle.setText(fraud ? "Fraudes" : "Mensajes");
        if (tvSubtitle != null) tvSubtitle.setText(fraud ? "Bloqueados automáticamente" : "Todos verificados");

        if (!elderMode && bottomNav != null) {
            ignoreNavCallback = true;
            bottomNav.setSelectedItemId(fraud ? R.id.nav_fraud : R.id.nav_inbox);
            ignoreNavCallback = false;
        }

        updateTabStyle(fraud);

        if (activeLiveData != null) activeLiveData.removeObservers(this);
        LiveData<List<SmsMessage>> next = fraud
                ? db.smsDao().getFraudMessages()
                : db.smsDao().getLegitimateMessages();
        activeLiveData = next;
        next.observe(this, list -> {
            adapter.updateData(list != null ? list : new ArrayList<>(), fraud, elderMode);
            boolean empty = list == null || list.isEmpty();
            setEmpty(empty, fraud ? "Sin fraudes detectados" : "Sin mensajes");
        });
    }

    private void updateTabStyle(boolean fraudActive) {
        if (!elderMode || btnTabInbox == null || btnTabFraud == null) return;
        int accent   = getColor(R.color.n_accent);
        int danger   = getColor(R.color.n_danger);
        int surface2 = getColor(R.color.n_surface2);
        int white    = getColor(android.R.color.white);
        int gray     = getColor(R.color.n_text_secondary);
        if (fraudActive) {
            btnTabFraud.setBackgroundTintList(android.content.res.ColorStateList.valueOf(danger));
            btnTabFraud.setTextColor(white);
            btnTabInbox.setBackgroundTintList(android.content.res.ColorStateList.valueOf(surface2));
            btnTabInbox.setTextColor(gray);
        } else {
            btnTabInbox.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
            btnTabInbox.setTextColor(white);
            btnTabFraud.setBackgroundTintList(android.content.res.ColorStateList.valueOf(surface2));
            btnTabFraud.setTextColor(gray);
        }
    }

    private void setEmpty(boolean empty, String text) {
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (empty && tvEmptyState != null) tvEmptyState.setText(text);
    }

    private void promptNotificationAccess() {
        try {
            if (!prefs.isNotificationSilencePrompted()) {
                prefs.setNotificationSilencePrompted(true);
                NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                if (nm != null && !nm.isNotificationPolicyAccessGranted())
                    startActivity(new Intent(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
            }
        } catch (Exception ignored) {}
    }

    private void requestMissingPermissions() {
        List<String> needed = new ArrayList<>();
        for (String p : PERMISSIONS)
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED)
                needed.add(p);
        if (!needed.isEmpty())
            ActivityCompat.requestPermissions(this, needed.toArray(new String[0]), PERM_CODE);
    }

    @Override public void onRequestPermissionsResult(int c, @NonNull String[] p, @NonNull int[] r) {
        super.onRequestPermissionsResult(c, p, r);
    }
}
