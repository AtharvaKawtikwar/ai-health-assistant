package com.aihealthassistant.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.aihealthassistant.MainActivity;
import com.aihealthassistant.databinding.ActivitySplashBinding;
import com.aihealthassistant.ui.auth.LoginActivity;
import com.aihealthassistant.util.SessionManager;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySplashBinding binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(
                        SplashActivity.this,
                        SessionManager.getInstance().getAccessToken() == null ? LoginActivity.class : MainActivity.class
                );
                startActivity(intent);
                finish();
            }
        }, 1200);
    }
}

