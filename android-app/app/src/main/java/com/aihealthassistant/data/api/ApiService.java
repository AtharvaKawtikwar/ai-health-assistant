package com.aihealthassistant.data.api;

import com.aihealthassistant.data.model.AuthRequest;
import com.aihealthassistant.data.model.AuthResponse;
import com.aihealthassistant.data.model.DailyDashboardResponse;
import com.aihealthassistant.data.model.DailyInsight;
import com.aihealthassistant.data.model.ExerciseLog;
import com.aihealthassistant.data.model.FoodLog;
import com.aihealthassistant.data.model.Profile;
import com.aihealthassistant.data.model.RefreshRequest;
import com.aihealthassistant.data.model.RegisterRequest;
import com.aihealthassistant.data.model.SleepLog;
import com.aihealthassistant.data.model.RecommendationFeedback;
import com.aihealthassistant.data.model.TokenRefreshResponse;
import com.aihealthassistant.data.model.User;
import com.aihealthassistant.data.model.WeeklyDashboardResponse;
import com.aihealthassistant.data.model.WeeklyCheckIn;
import com.aihealthassistant.data.model.WorkoutSession;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @POST("api/auth/register/")
    Call<User> register(@Body RegisterRequest request);

    @POST("api/auth/login/")
    Call<AuthResponse> login(@Body AuthRequest request);

    @POST("api/auth/refresh/")
    Call<TokenRefreshResponse> refresh(@Body RefreshRequest request);

    @GET("api/auth/me/")
    Call<User> me();

    @GET("api/profile/")
    Call<Profile> getProfile();

    @POST("api/profile/")
    Call<Profile> createProfile(@Body Profile profile);

    @PUT("api/profile/")
    Call<Profile> updateProfile(@Body Profile profile);

    @GET("api/dashboard/today/")
    Call<DailyDashboardResponse> getTodayDashboard(@Query("date") String date);

    @GET("api/dashboard/weekly/")
    Call<WeeklyDashboardResponse> getWeeklyDashboard(@Query("start_date") String startDate);

    @GET("api/recommendations/today/")
    Call<List<DailyInsight>> getTodayRecommendations(@Query("date") String date);

    @POST("api/recommendations/generate/")
    Call<List<DailyInsight>> generateRecommendations(@Body Map<String, String> payload);

    @POST("api/recommendations/feedback/")
    Call<RecommendationFeedback> submitRecommendationFeedback(@Body RecommendationFeedback feedback);

    @GET("api/recommendations/checkins/")
    Call<List<WeeklyCheckIn>> getWeeklyCheckIns(@Query("date") String date);

    @POST("api/recommendations/checkins/")
    Call<WeeklyCheckIn> submitWeeklyCheckIn(@Body WeeklyCheckIn checkIn);

    @GET("api/food/")
    Call<List<FoodLog>> getFoodLogs(@Query("date") String date);

    @POST("api/food/")
    Call<FoodLog> createFoodLog(@Body FoodLog foodLog);

    @PUT("api/food/{id}/")
    Call<FoodLog> updateFoodLog(@Path("id") int id, @Body FoodLog foodLog);

    @DELETE("api/food/{id}/")
    Call<Void> deleteFoodLog(@Path("id") int id);

    @GET("api/sleep/")
    Call<List<SleepLog>> getSleepLogs(@Query("date") String date);

    @POST("api/sleep/")
    Call<SleepLog> createSleepLog(@Body SleepLog sleepLog);

    @PUT("api/sleep/{id}/")
    Call<SleepLog> updateSleepLog(@Path("id") int id, @Body SleepLog sleepLog);

    @DELETE("api/sleep/{id}/")
    Call<Void> deleteSleepLog(@Path("id") int id);

    @GET("api/workouts/")
    Call<List<WorkoutSession>> getWorkoutSessions(@Query("date") String date);

    @POST("api/workouts/")
    Call<WorkoutSession> createWorkoutSession(@Body WorkoutSession workoutSession);

    @PUT("api/workouts/{id}/")
    Call<WorkoutSession> updateWorkoutSession(@Path("id") int id, @Body WorkoutSession workoutSession);

    @DELETE("api/workouts/{id}/")
    Call<Void> deleteWorkoutSession(@Path("id") int id);

    @POST("api/exercises/")
    Call<ExerciseLog> createExercise(@Body ExerciseLog exerciseLog);

    @PUT("api/exercises/{id}/")
    Call<ExerciseLog> updateExercise(@Path("id") int id, @Body ExerciseLog exerciseLog);

    @DELETE("api/exercises/{id}/")
    Call<Void> deleteExercise(@Path("id") int id);
}
