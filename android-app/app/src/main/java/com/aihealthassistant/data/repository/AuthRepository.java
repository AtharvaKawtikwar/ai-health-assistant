package com.aihealthassistant.data.repository;

import com.aihealthassistant.data.api.ApiClient;
import com.aihealthassistant.data.model.AuthRequest;
import com.aihealthassistant.data.model.AuthResponse;
import com.aihealthassistant.data.model.RegisterRequest;
import com.aihealthassistant.data.model.RefreshRequest;
import com.aihealthassistant.data.model.TokenRefreshResponse;
import com.aihealthassistant.data.model.User;
import com.aihealthassistant.util.ApiErrorUtils;
import com.aihealthassistant.util.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {
    public void login(String username, String password, RepositoryCallback<AuthResponse> callback) {
        AuthRequest request = new AuthRequest();
        request.username = username;
        request.password = password;

        ApiClient.getApiService().login(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SessionManager.getInstance().saveSession(response.body().access, response.body().refresh);
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(ApiErrorUtils.extractErrorMessage(response, "Login failed. Check your credentials."));
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable throwable) {
                callback.onError(throwable.getMessage());
            }
        });
    }

    public void register(RegisterRequest request, RepositoryCallback<User> callback) {
        ApiClient.getApiService().register(request).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(ApiErrorUtils.extractErrorMessage(response, "Signup failed. Please review your details."));
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable throwable) {
                callback.onError(throwable.getMessage());
            }
        });
    }

    public void refreshAccessToken(RepositoryCallback<String> callback) {
        String refreshToken = SessionManager.getInstance().getRefreshToken();
        if (refreshToken == null || refreshToken.isEmpty()) {
            callback.onError("Refresh token is missing.");
            return;
        }

        RefreshRequest request = new RefreshRequest();
        request.refresh = refreshToken;

        ApiClient.getApiService().refresh(request).enqueue(new Callback<TokenRefreshResponse>() {
            @Override
            public void onResponse(Call<TokenRefreshResponse> call, Response<TokenRefreshResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().access != null) {
                    SessionManager.getInstance().updateAccessToken(response.body().access);
                    callback.onSuccess(response.body().access);
                } else {
                    SessionManager.getInstance().clearSession();
                    callback.onError(ApiErrorUtils.extractErrorMessage(response, "Unable to refresh session."));
                }
            }

            @Override
            public void onFailure(Call<TokenRefreshResponse> call, Throwable throwable) {
                callback.onError(throwable.getMessage());
            }
        });
    }
}
