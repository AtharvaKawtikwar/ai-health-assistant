from django.contrib import admin
from django.urls import include, path


urlpatterns = [
    path("admin/", admin.site.urls),
    path("api/auth/", include("accounts.urls")),
    path("api/profile/", include("profiles.urls")),
    path("api/food/", include("nutrition.urls")),
    path("api/sleep/", include("sleep_tracker.urls")),
    path("api/workouts/", include("workouts.urls")),
    path("api/exercises/", include("workouts.exercise_urls")),
    path("api/recommendations/", include("recommendations.urls")),
    path("api/dashboard/", include("dashboard.urls")),
]
