package com.aihealthassistant.util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Response;

public final class ApiErrorUtils {
    private ApiErrorUtils() {
    }

    public static String extractErrorMessage(Response<?> response, String fallbackMessage) {
        if (response == null) {
            return fallbackMessage;
        }

        ResponseBody errorBody = response.errorBody();
        if (errorBody == null) {
            return fallbackMessage;
        }

        try {
            String raw = errorBody.string();
            if (raw == null || raw.trim().isEmpty()) {
                return fallbackMessage;
            }

            JSONObject json = new JSONObject(raw);
            if (json.has("detail")) {
                return json.optString("detail", fallbackMessage);
            }

            StringBuilder builder = new StringBuilder();
            JSONArray names = json.names();
            if (names == null) {
                return fallbackMessage;
            }

            for (int i = 0; i < names.length(); i++) {
                String key = names.getString(i);
                Object value = json.get(key);
                if (builder.length() > 0) {
                    builder.append("\n");
                }
                builder.append(formatFieldError(key, value));
            }

            return builder.length() > 0 ? builder.toString() : fallbackMessage;
        } catch (Exception exception) {
            return fallbackMessage;
        }
    }

    private static String formatFieldError(String key, Object value) throws JSONException {
        String label = humanize(key);
        if (value instanceof JSONArray) {
            JSONArray array = (JSONArray) value;
            StringBuilder builder = new StringBuilder(label).append(": ");
            for (int i = 0; i < array.length(); i++) {
                if (i > 0) {
                    builder.append(", ");
                }
                builder.append(array.optString(i));
            }
            return builder.toString();
        }
        return label + ": " + String.valueOf(value);
    }

    private static String humanize(String key) {
        if (key == null || key.isEmpty()) {
            return "Error";
        }
        String spaced = key.replace('_', ' ').trim();
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }
}
