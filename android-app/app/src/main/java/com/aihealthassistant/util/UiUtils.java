package com.aihealthassistant.util;

import android.content.Context;
import android.widget.Toast;

public class UiUtils {
    private UiUtils() {
    }

    public static void toast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }
}

