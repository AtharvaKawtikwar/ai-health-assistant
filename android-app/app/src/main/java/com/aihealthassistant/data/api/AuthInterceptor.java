package com.aihealthassistant.data.api;

import androidx.annotation.NonNull;

import com.aihealthassistant.util.SessionManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {
    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request original = chain.request();
        String token = SessionManager.getInstance().getAccessToken();
        if (token == null || original.header("No-Authentication") != null) {
            return chain.proceed(original);
        }
        return chain.proceed(original.newBuilder().header("Authorization", "Bearer " + token).build());
    }
}

