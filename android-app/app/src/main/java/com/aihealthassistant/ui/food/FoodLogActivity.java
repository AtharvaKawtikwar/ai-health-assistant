package com.aihealthassistant.ui.food;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.aihealthassistant.data.model.FoodLog;
import com.aihealthassistant.data.repository.HealthRepository;
import com.aihealthassistant.data.repository.RepositoryCallback;
import com.aihealthassistant.databinding.ActivityFoodLogBinding;
import com.aihealthassistant.util.DateUtils;
import com.aihealthassistant.util.UiUtils;

import java.util.List;

public class FoodLogActivity extends AppCompatActivity {
    private ActivityFoodLogBinding binding;
    private final HealthRepository repository = new HealthRepository();
    private FoodLogAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFoodLogBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new FoodLogAdapter(this::deleteItem);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
        binding.dateInput.setText(DateUtils.today());
        binding.saveButton.setOnClickListener(v -> saveFoodLog());
        loadLogs();
    }

    private void loadLogs() {
        repository.getFoodLogs(value(binding.dateInput), new RepositoryCallback<List<FoodLog>>() {
            @Override
            public void onSuccess(List<FoodLog> data) {
                adapter.submitList(data);
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(FoodLogActivity.this, message);
            }
        });
    }

    private void saveFoodLog() {
        FoodLog foodLog = new FoodLog();
        foodLog.date = value(binding.dateInput);
        foodLog.meal_type = value(binding.mealTypeInput);
        foodLog.food_name = value(binding.foodNameInput);
        foodLog.quantity = value(binding.quantityInput);
        foodLog.calories = value(binding.caloriesInput);
        foodLog.protein = value(binding.proteinInput);
        foodLog.carbs = value(binding.carbsInput);
        foodLog.fats = value(binding.fatsInput);
        foodLog.fiber = value(binding.fiberInput);
        foodLog.water_ml = intValue(binding.waterInput);

        repository.addFoodLog(foodLog, new RepositoryCallback<FoodLog>() {
            @Override
            public void onSuccess(FoodLog data) {
                clearForm();
                loadLogs();
                UiUtils.toast(FoodLogActivity.this, "Food log saved.");
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(FoodLogActivity.this, message);
            }
        });
    }

    private void deleteItem(FoodLog item) {
        repository.deleteFoodLog(item.id, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                loadLogs();
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(FoodLogActivity.this, message);
            }
        });
    }

    private void clearForm() {
        binding.foodNameInput.setText("");
        binding.quantityInput.setText("");
        binding.caloriesInput.setText("");
        binding.proteinInput.setText("");
        binding.carbsInput.setText("");
        binding.fatsInput.setText("");
        binding.fiberInput.setText("");
        binding.waterInput.setText("");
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

