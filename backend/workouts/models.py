from django.contrib.auth.models import User
from django.core.validators import MaxValueValidator, MinValueValidator
from django.db import models
from django.utils import timezone


class WorkoutSession(models.Model):
    WORKOUT_TYPES = [
        ("strength", "Strength"),
        ("cardio", "Cardio"),
        ("mobility", "Mobility"),
        ("sports", "Sports"),
        ("mixed", "Mixed"),
    ]
    MUSCLE_GROUPS = [
        ("full_body", "Full Body"),
        ("chest", "Chest"),
        ("back", "Back"),
        ("legs", "Legs"),
        ("shoulders", "Shoulders"),
        ("arms", "Arms"),
        ("core", "Core"),
        ("cardio", "Cardio"),
    ]

    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name="workout_sessions")
    workout_type = models.CharField(max_length=32, choices=WORKOUT_TYPES)
    muscle_group = models.CharField(max_length=32, choices=MUSCLE_GROUPS)
    duration_minutes = models.PositiveIntegerField(validators=[MinValueValidator(1)])
    energy_rating = models.PositiveIntegerField(validators=[MinValueValidator(1), MaxValueValidator(5)])
    notes = models.TextField(blank=True)
    date = models.DateField(default=timezone.localdate)
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        ordering = ["-date", "-created_at"]

    def __str__(self):
        return f"{self.user.username} {self.workout_type} {self.date}"


class ExerciseLog(models.Model):
    workout_session = models.ForeignKey(WorkoutSession, on_delete=models.CASCADE, related_name="exercises")
    exercise_name = models.CharField(max_length=255)
    set_number = models.PositiveIntegerField(validators=[MinValueValidator(1)])
    reps = models.PositiveIntegerField(validators=[MinValueValidator(1)])
    weight_kg = models.DecimalField(max_digits=6, decimal_places=2, validators=[MinValueValidator(0)])
    rest_seconds = models.PositiveIntegerField(validators=[MinValueValidator(0)])

    class Meta:
        ordering = ["set_number", "id"]

    def __str__(self):
        return f"{self.exercise_name} set {self.set_number}"

