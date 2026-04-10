package com.aihealthassistant.ui.workout;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.aihealthassistant.R;
import com.aihealthassistant.data.model.ExerciseLog;
import com.aihealthassistant.data.model.WorkoutSession;
import com.aihealthassistant.data.repository.HealthRepository;
import com.aihealthassistant.data.repository.RepositoryCallback;
import com.aihealthassistant.databinding.ActivityWorkoutLogBinding;
import com.aihealthassistant.util.DateUtils;
import com.aihealthassistant.util.SelectionFieldHelper;
import com.aihealthassistant.util.UiUtils;

import java.util.List;

public class WorkoutLogActivity extends AppCompatActivity {
    private ActivityWorkoutLogBinding binding;
    private final HealthRepository repository = new HealthRepository();
    private WorkoutSessionAdapter adapter;
    private Integer latestWorkoutId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWorkoutLogBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new WorkoutSessionAdapter(this::deleteWorkout);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
        setupSelectionFields();
        binding.dateInput.setText(DateUtils.today());
        binding.saveWorkoutButton.setOnClickListener(v -> saveWorkout());
        binding.addExerciseButton.setOnClickListener(v -> addExercise());
        loadWorkouts();
    }

    private void loadWorkouts() {
        repository.getWorkoutSessions(value(binding.dateInput), new RepositoryCallback<List<WorkoutSession>>() {
            @Override
            public void onSuccess(List<WorkoutSession> data) {
                adapter.submitList(data);
                if (data != null && !data.isEmpty()) {
                    latestWorkoutId = data.get(0).id;
                }
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(WorkoutLogActivity.this, message);
            }
        });
    }

    private void saveWorkout() {
        WorkoutSession session = new WorkoutSession();
        session.date = value(binding.dateInput);
        session.workout_type = SelectionFieldHelper.getSelectedValue(binding.workoutTypeInput, this, R.array.workout_type_labels, R.array.workout_type_values);
        session.muscle_group = SelectionFieldHelper.getSelectedValue(binding.muscleGroupInput, this, R.array.muscle_group_labels, R.array.muscle_group_values);
        session.duration_minutes = intValue(binding.durationInput);
        session.energy_rating = intValue(binding.energyInput);
        session.notes = value(binding.notesInput);

        repository.addWorkoutSession(session, new RepositoryCallback<WorkoutSession>() {
            @Override
            public void onSuccess(WorkoutSession data) {
                latestWorkoutId = data.id;
                loadWorkouts();
                UiUtils.toast(WorkoutLogActivity.this, "Workout saved. Add exercises below.");
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(WorkoutLogActivity.this, message);
            }
        });
    }

    private void addExercise() {
        if (latestWorkoutId == null) {
            UiUtils.toast(this, "Save a workout session before adding exercises.");
            return;
        }

        ExerciseLog exerciseLog = new ExerciseLog();
        exerciseLog.workout_session = latestWorkoutId;
        exerciseLog.exercise_name = value(binding.exerciseNameInput);
        exerciseLog.set_number = intValue(binding.setNumberInput);
        exerciseLog.reps = intValue(binding.repsInput);
        exerciseLog.weight_kg = value(binding.weightInput);
        exerciseLog.rest_seconds = intValue(binding.restInput);

        repository.addExercise(exerciseLog, new RepositoryCallback<ExerciseLog>() {
            @Override
            public void onSuccess(ExerciseLog data) {
                binding.exerciseNameInput.setText("");
                binding.setNumberInput.setText("");
                binding.repsInput.setText("");
                binding.weightInput.setText("");
                binding.restInput.setText("");
                loadWorkouts();
                UiUtils.toast(WorkoutLogActivity.this, "Exercise added.");
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(WorkoutLogActivity.this, message);
            }
        });
    }

    private void deleteWorkout(WorkoutSession item) {
        repository.deleteWorkoutSession(item.id, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                loadWorkouts();
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(WorkoutLogActivity.this, message);
            }
        });
    }

    private void setupSelectionFields() {
        SelectionFieldHelper.bind(binding.workoutTypeInput, this, R.array.workout_type_labels);
        SelectionFieldHelper.bind(binding.muscleGroupInput, this, R.array.muscle_group_labels);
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

