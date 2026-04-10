package com.aihealthassistant.data.repository;

import com.aihealthassistant.data.api.ApiClient;
import com.aihealthassistant.data.model.Profile;
import com.aihealthassistant.util.ApiErrorUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileRepository {
    public interface ProfileCallback {
        void onSuccess(boolean exists);
        void onError(String message);
    }

    public void fetchProfile(RepositoryCallback<Profile> callback) {
        ApiClient.getApiService().getProfile().enqueue(new Callback<Profile>() {
            @Override
            public void onResponse(Call<Profile> call, Response<Profile> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else if (response.code() == 404) {
                    callback.onError("Profile not found");
                } else {
                    callback.onError(ApiErrorUtils.extractErrorMessage(response, "Unable to load profile."));
                }
            }

            @Override
            public void onFailure(Call<Profile> call, Throwable throwable) {
                callback.onError(throwable.getMessage());
            }
        });
    }

    public void fetchProfile(ProfileCallback callback) {
        ApiClient.getApiService().getProfile().enqueue(new Callback<Profile>() {
            @Override
            public void onResponse(Call<Profile> call, Response<Profile> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(true);
                } else if (response.code() == 404) {
                    callback.onSuccess(false);
                } else {
                    callback.onError("Unable to load profile.");
                }
            }

            @Override
            public void onFailure(Call<Profile> call, Throwable throwable) {
                callback.onError(throwable.getMessage());
            }
        });
    }

    public void saveProfile(Profile profile, boolean isUpdate, RepositoryCallback<Profile> callback) {
        Call<Profile> call = isUpdate
                ? ApiClient.getApiService().updateProfile(profile)
                : ApiClient.getApiService().createProfile(profile);
        call.enqueue(new Callback<Profile>() {
            @Override
            public void onResponse(Call<Profile> call, Response<Profile> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(ApiErrorUtils.extractErrorMessage(response, "Unable to save profile."));
                }
            }

            @Override
            public void onFailure(Call<Profile> call, Throwable throwable) {
                callback.onError(throwable.getMessage());
            }
        });
    }
}

