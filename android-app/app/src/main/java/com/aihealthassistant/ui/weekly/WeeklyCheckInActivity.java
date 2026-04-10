package com.aihealthassistant.ui.weekly;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.aihealthassistant.data.model.WeeklyCheckIn;
import com.aihealthassistant.data.repository.HealthRepository;
import com.aihealthassistant.data.repository.RepositoryCallback;
import com.aihealthassistant.databinding.ActivityWeeklyCheckInBinding;
import com.aihealthassistant.util.DateUtils;
import com.aihealthassistant.util.UiUtils;

public class WeeklyCheckInActivity extends AppCompatActivity {
    private ActivityWeeklyCheckInBinding binding;
    private final HealthRepository repository = new HealthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWeeklyCheckInBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.dateInput.setText(DateUtils.today());
        binding.saveButton.setOnClickListener(v -> saveCheckIn());
    }

    private void saveCheckIn() {
        WeeklyCheckIn checkIn = new WeeklyCheckIn();
        checkIn.date = value(binding.dateInput);
        checkIn.energy_rating = intValue(binding.energyInput);
        checkIn.soreness_rating = intValue(binding.sorenessInput);
        checkIn.hunger_rating = intValue(binding.hungerInput);
        checkIn.stress_rating = intValue(binding.stressInput);
        checkIn.adherence_rating = intValue(binding.adherenceInput);
        checkIn.notes = value(binding.notesInput);

        repository.submitWeeklyCheckIn(checkIn, new RepositoryCallback<WeeklyCheckIn>() {
            @Override
            public void onSuccess(WeeklyCheckIn data) {
                UiUtils.toast(WeeklyCheckInActivity.this, "Weekly check-in saved.");
                finish();
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(WeeklyCheckInActivity.this, message);
            }
        });
    }

    private String value(com.google.android.material.textfield.TextInputEditText input) {
        return input.getText() != null ? input.getText().toString().trim() : "";
    }

    private int intValue(com.google.android.material.textfield.TextInputEditText input) {
        try {
            return Integer.parseInt(value(input));
        } catch (NumberFormatException exception) {
            return 0;
        }
    }
}

