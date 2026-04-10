package com.aihealthassistant.ui.profile;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.aihealthassistant.R;
import com.aihealthassistant.data.model.Profile;
import com.aihealthassistant.data.repository.ProfileRepository;
import com.aihealthassistant.data.repository.RepositoryCallback;
import com.aihealthassistant.databinding.ActivityProfileSetupBinding;
import com.aihealthassistant.util.SelectionFieldHelper;
import com.aihealthassistant.util.UiUtils;

public class ProfileSetupActivity extends AppCompatActivity {
    private ActivityProfileSetupBinding binding;
    private final ProfileRepository repository = new ProfileRepository();
    private boolean profileExists = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileSetupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupSelectionFields();
        binding.saveProfileButton.setOnClickListener(v -> saveProfile());
        loadProfile();
    }

    private void loadProfile() {
        repository.fetchProfile(new RepositoryCallback<Profile>() {
            @Override
            public void onSuccess(Profile data) {
                profileExists = true;
                binding.ageInput.setText(String.valueOf(data.age));
                SelectionFieldHelper.setSelection(binding.genderInput, ProfileSetupActivity.this, R.array.gender_labels, R.array.gender_values, data.gender);
                binding.heightInput.setText(data.height_cm);
                binding.weightInput.setText(data.weight_kg);
                binding.targetWeightInput.setText(data.target_weight_kg);
                SelectionFieldHelper.setSelection(binding.goalInput, ProfileSetupActivity.this, R.array.fitness_goal_labels, R.array.fitness_goal_values, data.fitness_goal);
                SelectionFieldHelper.setSelection(binding.activityInput, ProfileSetupActivity.this, R.array.activity_level_labels, R.array.activity_level_values, data.activity_level);
                SelectionFieldHelper.setSelection(binding.experienceInput, ProfileSetupActivity.this, R.array.gym_experience_labels, R.array.gym_experience_values, data.gym_experience);
                binding.calorieTargetInput.setText(String.valueOf(data.daily_calorie_target));
                binding.proteinTargetInput.setText(data.daily_protein_target);
                binding.carbTargetInput.setText(data.daily_carb_target);
                binding.fatTargetInput.setText(data.daily_fat_target);
                binding.sleepTargetInput.setText(data.sleep_target_hours);
            }

            @Override
            public void onError(String message) {
                profileExists = false;
            }
        });
    }

    private void saveProfile() {
        Profile profile = new Profile();
        profile.age = intValue(binding.ageInput);
        profile.gender = SelectionFieldHelper.getSelectedValue(binding.genderInput, this, R.array.gender_labels, R.array.gender_values);
        profile.height_cm = value(binding.heightInput);
        profile.weight_kg = value(binding.weightInput);
        profile.target_weight_kg = value(binding.targetWeightInput);
        profile.fitness_goal = SelectionFieldHelper.getSelectedValue(binding.goalInput, this, R.array.fitness_goal_labels, R.array.fitness_goal_values);
        profile.activity_level = SelectionFieldHelper.getSelectedValue(binding.activityInput, this, R.array.activity_level_labels, R.array.activity_level_values);
        profile.gym_experience = SelectionFieldHelper.getSelectedValue(binding.experienceInput, this, R.array.gym_experience_labels, R.array.gym_experience_values);
        profile.daily_calorie_target = intValue(binding.calorieTargetInput);
        profile.daily_protein_target = value(binding.proteinTargetInput);
        profile.daily_carb_target = value(binding.carbTargetInput);
        profile.daily_fat_target = value(binding.fatTargetInput);
        profile.sleep_target_hours = value(binding.sleepTargetInput);

        repository.saveProfile(profile, profileExists, new RepositoryCallback<Profile>() {
            @Override
            public void onSuccess(Profile data) {
                UiUtils.toast(ProfileSetupActivity.this, "Profile saved.");
                finish();
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(ProfileSetupActivity.this, message);
            }
        });
    }

    private void setupSelectionFields() {
        SelectionFieldHelper.bind(binding.genderInput, this, R.array.gender_labels);
        SelectionFieldHelper.bind(binding.goalInput, this, R.array.fitness_goal_labels);
        SelectionFieldHelper.bind(binding.activityInput, this, R.array.activity_level_labels);
        SelectionFieldHelper.bind(binding.experienceInput, this, R.array.gym_experience_labels);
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

