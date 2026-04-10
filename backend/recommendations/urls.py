from django.urls import path

from .views import (
    GenerateRecommendationsView,
    RecommendationFeedbackCreateView,
    TodayRecommendationsView,
    WeeklyCheckInListCreateView,
)


urlpatterns = [
    path("today/", TodayRecommendationsView.as_view(), name="recommendations-today"),
    path("generate/", GenerateRecommendationsView.as_view(), name="recommendations-generate"),
    path("feedback/", RecommendationFeedbackCreateView.as_view(), name="recommendations-feedback"),
    path("checkins/", WeeklyCheckInListCreateView.as_view(), name="weekly-checkins"),
]
