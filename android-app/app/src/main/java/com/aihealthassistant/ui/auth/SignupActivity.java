package com.aihealthassistant.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.aihealthassistant.MainActivity;
import com.aihealthassistant.data.model.AuthResponse;
import com.aihealthassistant.data.model.RegisterRequest;
import com.aihealthassistant.data.model.User;
import com.aihealthassistant.data.repository.AuthRepository;
import com.aihealthassistant.data.repository.RepositoryCallback;
import com.aihealthassistant.databinding.ActivitySignupBinding;
import com.aihealthassistant.util.UiUtils;

public class SignupActivity extends AppCompatActivity {
    private ActivitySignupBinding binding;
    private final AuthRepository authRepository = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.createAccountButton.setOnClickListener(v -> signup());
        binding.loginLink.setOnClickListener(v -> finish());
    }

    private void signup() {
        RegisterRequest request = new RegisterRequest();
        request.first_name = value(binding.firstNameInput);
        request.last_name = value(binding.lastNameInput);
        request.username = value(binding.usernameInput);
        request.email = value(binding.emailInput);
        request.password = value(binding.passwordInput);
        request.confirm_password = value(binding.confirmPasswordInput);

        if (request.username.isEmpty() || request.email.isEmpty() || request.password.isEmpty()) {
            UiUtils.toast(this, "Complete the required fields.");
            return;
        }

        setLoading(true);
        authRepository.register(request, new RepositoryCallback<User>() {
            @Override
            public void onSuccess(User data) {
                authRepository.login(request.username, request.password, new RepositoryCallback<AuthResponse>() {
                    @Override
                    public void onSuccess(AuthResponse data) {
                        setLoading(false);
                        startActivity(new Intent(SignupActivity.this, MainActivity.class));
                        finishAffinity();
                    }

                    @Override
                    public void onError(String message) {
                        setLoading(false);
                        UiUtils.toast(SignupActivity.this, message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                UiUtils.toast(SignupActivity.this, message);
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.createAccountButton.setEnabled(!loading);
    }

    private String value(com.google.android.material.textfield.TextInputEditText input) {
        return input.getText() != null ? input.getText().toString().trim() : "";
    }
}

