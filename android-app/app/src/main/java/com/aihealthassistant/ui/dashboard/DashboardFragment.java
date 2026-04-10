package com.aihealthassistant.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.aihealthassistant.data.model.DailyDashboardResponse;
import com.aihealthassistant.data.model.DailyInsight;
import com.aihealthassistant.data.model.RecommendationFeedback;
import com.aihealthassistant.data.repository.HealthRepository;
import com.aihealthassistant.data.repository.RepositoryCallback;
import com.aihealthassistant.databinding.FragmentDashboardBinding;
import com.aihealthassistant.ui.food.FoodLogActivity;
import com.aihealthassistant.ui.sleep.SleepLogActivity;
import com.aihealthassistant.ui.weekly.WeeklyCheckInActivity;
import com.aihealthassistant.ui.workout.WorkoutLogActivity;
import com.aihealthassistant.util.DateUtils;
import com.aihealthassistant.util.UiUtils;

import java.util.List;

public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    private final HealthRepository repository = new HealthRepository();
    private final RecommendationAdapter adapter = new RecommendationAdapter(this::submitFeedback);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.recommendationList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recommendationList.setAdapter(adapter);
        binding.swipeRefresh.setOnRefreshListener(this::loadDashboard);
        binding.foodButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), FoodLogActivity.class)));
        binding.sleepButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), SleepLogActivity.class)));
        binding.workoutButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), WorkoutLogActivity.class)));
        binding.checkinButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), WeeklyCheckInActivity.class)));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboard();
    }

    private void loadDashboard() {
        String date = DateUtils.today();
        repository.getTodayDashboard(date, new RepositoryCallback<DailyDashboardResponse>() {
            @Override
            public void onSuccess(DailyDashboardResponse data) {
                binding.caloriesValue.setText(data.total_calories);
                binding.proteinValue.setText(data.total_protein + " g");
                binding.carbsValue.setText(data.total_carbs + " g");
                binding.fatsValue.setText(data.total_fats + " g");
                binding.waterValue.setText(data.total_water + " ml");
                binding.sleepValue.setText(data.total_sleep_hours + " h");
                binding.workoutsValue.setText(String.valueOf(data.workouts_completed));
                binding.volumeValue.setText(data.total_volume + " kg");
                binding.swipeRefresh.setRefreshing(false);
            }

            @Override
            public void onError(String message) {
                binding.swipeRefresh.setRefreshing(false);
                UiUtils.toast(requireContext(), message);
            }
        });

        repository.getTodayRecommendations(date, new RepositoryCallback<List<DailyInsight>>() {
            @Override
            public void onSuccess(List<DailyInsight> data) {
                adapter.submitList(data);
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(requireContext(), message);
            }
        });
    }

    private void submitFeedback(DailyInsight insight, boolean helpful) {
        RecommendationFeedback feedback = new RecommendationFeedback();
        feedback.insight = insight.id;
        feedback.was_helpful = helpful;

        repository.submitRecommendationFeedback(feedback, new RepositoryCallback<RecommendationFeedback>() {
            @Override
            public void onSuccess(RecommendationFeedback data) {
                UiUtils.toast(requireContext(), helpful ? "Marked helpful." : "Marked not helpful.");
            }

            @Override
            public void onError(String message) {
                UiUtils.toast(requireContext(), message);
            }
        });
    }
}
