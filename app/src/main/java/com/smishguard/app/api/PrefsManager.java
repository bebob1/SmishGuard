package com.smishguard.app.api;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {
    private static final String PREFS = "SmishGuardPrefs";

    public static final String KEY_API_URL          = "api_url";
    public static final String KEY_API_KEY          = "api_key";
    public static final String KEY_FEEDBACK_URL     = "feedback_url";
    public static final String KEY_ONBOARDING       = "onboarding_done";
    public static final String KEY_ELDER_MODE       = "elder_mode";
    public static final String KEY_AGE_GROUP        = "age_group";
    public static final String KEY_NOTIF_PROMPTED   = "notif_silence_prompted";

    public static final String DEFAULT_API_URL      = "http://212.56.33.56:6000/predict";
    public static final String DEFAULT_FEEDBACK_URL = "http://212.56.33.56:6000/feedback";
    public static final String DEFAULT_API_KEY      = "smishing-secret-token-2024";

    private final SharedPreferences sp;

    public PrefsManager(Context ctx) {
        sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public String  getApiUrl()          { return sp.getString(KEY_API_URL, DEFAULT_API_URL); }
    public String  getApiKey()          { return sp.getString(KEY_API_KEY, DEFAULT_API_KEY); }
    public String  getFeedbackBaseUrl() { return sp.getString(KEY_FEEDBACK_URL, DEFAULT_FEEDBACK_URL); }
    public boolean isOnboardingDone()   { return sp.getBoolean(KEY_ONBOARDING, false); }
    public boolean isElderMode()        { return sp.getBoolean(KEY_ELDER_MODE, false); }
    public String  getAgeGroup()        { return sp.getString(KEY_AGE_GROUP, "25-34"); }
    public boolean isNotificationSilencePrompted() { return sp.getBoolean(KEY_NOTIF_PROMPTED, false); }

    public void setOnboardingDone(boolean v)              { sp.edit().putBoolean(KEY_ONBOARDING, v).apply(); }
    public void setElderMode(boolean v)                   { sp.edit().putBoolean(KEY_ELDER_MODE, v).apply(); }
    public void setAgeGroup(String v)                     { sp.edit().putString(KEY_AGE_GROUP, v).apply(); }
    public void setApiUrl(String v)                       { sp.edit().putString(KEY_API_URL, v).apply(); }
    public void setApiKey(String v)                       { sp.edit().putString(KEY_API_KEY, v).apply(); }
    public void setFeedbackUrl(String v)                  { sp.edit().putString(KEY_FEEDBACK_URL, v).apply(); }
    public void setNotificationSilencePrompted(boolean v) { sp.edit().putBoolean(KEY_NOTIF_PROMPTED, v).apply(); }
}
