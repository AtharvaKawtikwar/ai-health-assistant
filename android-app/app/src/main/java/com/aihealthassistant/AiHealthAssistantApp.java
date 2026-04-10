package com.aihealthassistant;

import android.app.Application;

import com.aihealthassistant.util.SessionManager;

public class AiHealthAssistantApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        SessionManager.init(this);
    }
}

