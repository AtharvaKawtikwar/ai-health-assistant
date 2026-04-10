package com.aihealthassistant.data.repository;

import com.aihealthassistant.data.api.ApiClient;
import com.aihealthassistant.data.model.DailyDashboardResponse;
import com.aihealthassistant.data.model.DailyInsight;
import com.aihealthassistant.data.model.ExerciseLog;
import com.aihealthassistant.data.model.FoodLog;
import com.aihealthassistant.data.model.RecommendationFeedback;
import com.aihealthassistant.data.model.SleepLog;
import com.aihealthassistant.data.model.WeeklyDashboardResponse;
import com.aihealthassistant.data.model.WeeklyCheckIn;
import com.aihealthassistant.data.model.WorkoutSession;
import com.aihealthassistant.util.ApiErrorUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HealthRepository {
    public void getTodayDashboard(String date, RepositoryCallback<DailyDashboardResponse> callback) {
        ApiClient.getApiService().getTodayDashboard(date).enqueue(wrapCallback(callback, "Unable to load dashboard."));
    }

    public void getWeeklyDashboard(String startDate, RepositoryCallback<WeeklyDashboardResponse> callback) {
        ApiClient.getApiService().getWeeklyDashboard(startDate).enqueue(wrapCallback(callback, "Unable to load weekly summary."));
    }

    public void generateRecommendations(String date, RepositoryCallback<List<DailyInsight>> callback) {
        Map<String, String> payload = new HashMap<>();
        payload.put("date", date);
        ApiClient.getApiService().generateRecommendations(payload).enqueue(wrapCallback(callback, "Unable to generate recommendations."));
    }

    public void getTodayRecommendations(String date, RepositoryCallback<List<DailyInsight>> callback) {
        ApiClient.getApiService().getTodayRecommendations(date).enqueue(wrapCallback(callback, "Unable to load recommendations."));
    }

    public void submitRecommendationFeedback(RecommendationFeedback feedback, RepositoryCallback<RecommendationFeedback> callback) {
        ApiClient.getApiService().submitRecommendationFeedback(feedback).enqueue(wrapCallback(callback, "Unable to submit recommendation feedback."));
    }

    public void getWeeklyCheckIns(String date, RepositoryCallback<List<WeeklyCheckIn>> callback) {
        ApiClient.getApiService().getWeeklyCheckIns(date).enqueue(wrapCallback(callback, "Unable to load weekly check-ins."));
    }

    public void submitWeeklyCheckIn(WeeklyCheckIn checkIn, RepositoryCallback<WeeklyCheckIn> callback) {
        ApiClient.getApiService().submitWeeklyCheckIn(checkIn).enqueue(wrapCallback(callback, "Unable to save weekly check-in."));
    }

    public void getFoodLogs(String date, RepositoryCallback<List<FoodLog>> callback) {
        ApiClient.getApiService().getFoodLogs(date).enqueue(wrapCallback(callback, "Unable to load food logs."));
    }

    public void addFoodLog(FoodLog foodLog, RepositoryCallback<FoodLog> callback) {
        ApiClient.getApiService().createFoodLog(foodLog).enqueue(wrapCallback(callback, "Unable to save food log."));
    }

    public void updateFoodLog(int id, FoodLog foodLog, RepositoryCallback<FoodLog> callback) {
        ApiClient.getApiService().updateFoodLog(id, foodLog).enqueue(wrapCallback(callback, "Unable to update food log."));
    }

    public void deleteFoodLog(int id, RepositoryCallback<Void> callback) {
        ApiClient.getApiService().deleteFoodLog(id).enqueue(wrapCallback(callback, "Unable to delete food log."));
    }

    public void getSleepLogs(String date, RepositoryCallback<List<SleepLog>> callback) {
        ApiClient.getApiService().getSleepLogs(date).enqueue(wrapCallback(callback, "Unable to load sleep logs."));
    }

    public void addSleepLog(SleepLog sleepLog, RepositoryCallback<SleepLog> callback) {
        ApiClient.getApiService().createSleepLog(sleepLog).enqueue(wrapCallback(callback, "Unable to save sleep log."));
    }

    public void updateSleepLog(int id, SleepLog sleepLog, RepositoryCallback<SleepLog> callback) {
        ApiClient.getApiService().updateSleepLog(id, sleepLog).enqueue(wrapCallback(callback, "Unable to update sleep log."));
    }

    public void deleteSleepLog(int id, RepositoryCallback<Void> callback) {
        ApiClient.getApiService().deleteSleepLog(id).enqueue(wrapCallback(callback, "Unable to delete sleep log."));
    }

    public void getWorkoutSessions(String date, RepositoryCallback<List<WorkoutSession>> callback) {
        ApiClient.getApiService().getWorkoutSessions(date).enqueue(wrapCallback(callback, "Unable to load workout sessions."));
    }

    public void addWorkoutSession(WorkoutSession workoutSession, RepositoryCallback<WorkoutSession> callback) {
        ApiClient.getApiService().createWorkoutSession(workoutSession).enqueue(wrapCallback(callback, "Unable to save workout."));
    }

    public void updateWorkoutSession(int id, WorkoutSession workoutSession, RepositoryCallback<WorkoutSession> callback) {
        ApiClient.getApiService().updateWorkoutSession(id, workoutSession).enqueue(wrapCallback(callback, "Unable to update workout."));
    }

    public void addExercise(ExerciseLog exerciseLog, RepositoryCallback<ExerciseLog> callback) {
        ApiClient.getApiService().createExercise(exerciseLog).enqueue(wrapCallback(callback, "Unable to save exercise."));
    }

    public void updateExercise(int id, ExerciseLog exerciseLog, RepositoryCallback<ExerciseLog> callback) {
        ApiClient.getApiService().updateExercise(id, exerciseLog).enqueue(wrapCallback(callback, "Unable to update exercise."));
    }

    public void deleteWorkoutSession(int id, RepositoryCallback<Void> callback) {
        ApiClient.getApiService().deleteWorkoutSession(id).enqueue(wrapCallback(callback, "Unable to delete workout."));
    }

    public void deleteExercise(int id, RepositoryCallback<Void> callback) {
        ApiClient.getApiService().deleteExercise(id).enqueue(wrapCallback(callback, "Unable to delete exercise."));
    }

    private <T> Callback<T> wrapCallback(RepositoryCallback<T> callback, String fallbackMessage) {
        return new Callback<T>() {
            @Override
            public void onResponse(Call<T> call, Response<T> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else if (response.isSuccessful() && response.code() == 204) {
                    callback.onSuccess(null);
                } else {
                    callback.onError(ApiErrorUtils.extractErrorMessage(response, fallbackMessage));
                }
            }

            @Override
            public void onFailure(Call<T> call, Throwable throwable) {
                callback.onError(throwable.getMessage());
            }
        };
    }
}
