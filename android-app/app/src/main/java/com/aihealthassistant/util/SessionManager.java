package com.aihealthassistant.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREFS = "ai_health_assistant_prefs";
    private static final String KEY_ACCESS = "access_token";
    private static final String KEY_REFRESH = "refresh_token";
    private static SessionManager instance;
    private final SharedPreferences sharedPreferences;

    private SessionManager(Context context) {
        sharedPreferences = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void init(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("SessionManager has not been initialized.");
        }
        return instance;
    }

    public void saveSession(String accessToken, String refreshToken) {
        sharedPreferences.edit().putString(KEY_ACCESS, accessToken).putString(KEY_REFRESH, refreshToken).apply();
    }

    public void updateAccessToken(String accessToken) {
        sharedPreferences.edit().putString(KEY_ACCESS, accessToken).apply();
    }

    public String getAccessToken() {
        return sharedPreferences.getString(KEY_ACCESS, null);
    }

    public String getRefreshToken() {
        return sharedPreferences.getString(KEY_REFRESH, null);
    }

    public void clearSession() {
        sharedPreferences.edit().clear().apply();
    }
}
