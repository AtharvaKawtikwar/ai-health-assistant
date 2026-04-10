from django.urls import path

from .views import ExerciseLogCreateView, ExerciseLogDetailView


urlpatterns = [
    path("", ExerciseLogCreateView.as_view(), name="exercise-create"),
    path("<int:pk>/", ExerciseLogDetailView.as_view(), name="exercise-detail"),
]

