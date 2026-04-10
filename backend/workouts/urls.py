from django.urls import path

from .views import WorkoutSessionDetailView, WorkoutSessionListCreateView


urlpatterns = [
    path("", WorkoutSessionListCreateView.as_view(), name="workout-list-create"),
    path("<int:pk>/", WorkoutSessionDetailView.as_view(), name="workout-detail"),
]
