package com.aihealthassistant.util;

import android.content.Context;
import android.widget.ArrayAdapter;

import androidx.annotation.ArrayRes;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;

public final class SelectionFieldHelper {
    private SelectionFieldHelper() {
    }

    public static void bind(MaterialAutoCompleteTextView view, Context context, @ArrayRes int labelsArrayRes) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                context,
                labelsArrayRes,
                android.R.layout.simple_list_item_1
        );
        view.setAdapter(adapter);
    }

    public static void setSelection(MaterialAutoCompleteTextView view, Context context, @ArrayRes int labelsRes, @ArrayRes int valuesRes, String value) {
        String[] values = context.getResources().getStringArray(valuesRes);
        String[] labels = context.getResources().getStringArray(labelsRes);
        for (int i = 0; i < values.length && i < labels.length; i++) {
            if (values[i].equals(value)) {
                view.setText(labels[i], false);
                return;
            }
        }
        view.setText("", false);
    }

    public static String getSelectedValue(MaterialAutoCompleteTextView view, Context context, @ArrayRes int labelsRes, @ArrayRes int valuesRes) {
        String label = view.getText() != null ? view.getText().toString().trim() : "";
        String[] values = context.getResources().getStringArray(valuesRes);
        String[] labels = context.getResources().getStringArray(labelsRes);
        for (int i = 0; i < labels.length && i < values.length; i++) {
            if (labels[i].equalsIgnoreCase(label)) {
                return values[i];
            }
        }
        return label;
    }
}
