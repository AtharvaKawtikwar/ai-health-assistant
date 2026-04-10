package com.aihealthassistant.ui.profile;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.aihealthassistant.data.model.Profile;
import com.aihealthassistant.data.repository.ProfileRepository;
import com.aihealthassistant.data.repository.RepositoryCallback;
import com.aihealthassistant.databinding.ActivityProfileSetupBinding;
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

        binding.saveProfileButton.setOnClickListener(v -> saveProfile());
        loadProfile();
    }

    private void loadProfile() {
        repository.fetchProfile(new RepositoryCallback<Profile>() {
            @Override
            public void onSuccess(Profile data) {
                profileExists = true;
                binding.ageInput.setText(String.valueOf(data.age));
                binding.genderInput.setText(data.gender);
                binding.heightInput.setText(data.height_cm);
                binding.weightInput.setText(data.weight_kg);
                binding.targetWeightInput.setText(data.target_weight_kg);
                binding.goalInput.setText(data.fitness_goal);
                binding.activityInput.setText(data.activity_level);
                binding.experienceInput.setText(data.gym_experience);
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
        profile.gender = value(binding.genderInput);
        profile.height_cm = value(binding.heightInput);
        profile.weight_kg = value(binding.weightInput);
        profile.target_weight_kg = value(binding.targetWeightInput);
        profile.fitness_goal = value(binding.goalInput);
        profile.activity_level = value(binding.activityInput);
        profile.gym_experience = value(binding.experienceInput);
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

