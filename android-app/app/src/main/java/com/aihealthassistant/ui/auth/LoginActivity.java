package com.aihealthassistant.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.aihealthassistant.MainActivity;
import com.aihealthassistant.data.model.AuthResponse;
import com.aihealthassistant.data.repository.AuthRepository;
import com.aihealthassistant.data.repository.RepositoryCallback;
import com.aihealthassistant.databinding.ActivityLoginBinding;
import com.aihealthassistant.util.UiUtils;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private final AuthRepository authRepository = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.loginButton.setOnClickListener(v -> login());
        binding.signupLink.setOnClickListener(v -> startActivity(new Intent(this, SignupActivity.class)));
    }

    private void login() {
        String username = value(binding.usernameInput);
        String password = value(binding.passwordInput);
        if (username.isEmpty() || password.isEmpty()) {
            UiUtils.toast(this, "Enter username and password.");
            return;
        }
        setLoading(true);
        authRepository.login(username, password, new RepositoryCallback<AuthResponse>() {
            @Override
            public void onSuccess(AuthResponse data) {
                setLoading(false);
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                UiUtils.toast(LoginActivity.this, message);
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.loginButton.setEnabled(!loading);
    }

    private String value(com.google.android.material.textfield.TextInputEditText input) {
        return input.getText() != null ? input.getText().toString().trim() : "";
    }
}

