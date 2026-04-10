package com.aihealthassistant.ui.sleep;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.aihealthassistant.data.model.SleepLog;
import com.aihealthassistant.data.repository.HealthRepository;
import com.aihealthassistant.data.repository.RepositoryCallback;
import com.aihealthassistant.databinding.ActivitySleepLogBinding;
import com.aihealthassistant.util.DateUtils;
import com.aihealthassistant.util.UiUtils;

import java.util.List;

public class SleepLogActivity extends AppCompatActivity {
    private ActivitySleepLogBinding binding;
    private final HealthRepository repository = new HealthRepository();
    private SleepLogAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySleepLogBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new SleepLogAdapter(this::deleteItem);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
        binding.dateInput.setText(DateUtils.today());
        binding.saveButton.setOnClickListener(v -> saveSleepLog());
        loadLogs();
    }

    private void loadLogs() {
        repository.getSleepLogs(value(binding.dateInput), new RepositoryCallback<List<SleepLog>>() {
            @Override
            public void onSuccess(List<SleepLog> data) {
                adapter.submitList(data);
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(SleepLogActivity.this, message);
            }
        });
    }

    private void saveSleepLog() {
        SleepLog sleepLog = new SleepLog();
        sleepLog.date = value(binding.dateInput);
        sleepLog.sleep_start = value(binding.sleepStartInput);
        sleepLog.sleep_end = value(binding.sleepEndInput);
        sleepLog.quality_rating = intValue(binding.qualityInput);
        sleepLog.notes = value(binding.notesInput);

        repository.addSleepLog(sleepLog, new RepositoryCallback<SleepLog>() {
            @Override
            public void onSuccess(SleepLog data) {
                binding.notesInput.setText("");
                loadLogs();
                UiUtils.toast(SleepLogActivity.this, "Sleep log saved.");
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(SleepLogActivity.this, message);
            }
        });
    }

    private void deleteItem(SleepLog item) {
        repository.deleteSleepLog(item.id, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                loadLogs();
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(SleepLogActivity.this, message);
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

