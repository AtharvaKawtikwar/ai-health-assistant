from django.contrib.auth.models import User
from django.core.validators import MaxValueValidator, MinValueValidator
from django.db import models


class UserProfile(models.Model):
    FITNESS_GOALS = [
        ("muscle_gain", "Muscle Gain"),
        ("fat_loss", "Fat Loss"),
        ("maintenance", "Maintenance"),
        ("general_fitness", "General Fitness"),
    ]
    ACTIVITY_LEVELS = [
        ("sedentary", "Sedentary"),
        ("lightly_active", "Lightly Active"),
        ("moderately_active", "Moderately Active"),
        ("very_active", "Very Active"),
    ]
    GYM_EXPERIENCE_LEVELS = [
        ("beginner", "Beginner"),
        ("intermediate", "Intermediate"),
        ("advanced", "Advanced"),
    ]
    GENDER_OPTIONS = [
        ("male", "Male"),
        ("female", "Female"),
        ("other", "Other"),
        ("prefer_not_to_say", "Prefer Not To Say"),
    ]

    user = models.OneToOneField(User, on_delete=models.CASCADE, related_name="profile")
    age = models.PositiveIntegerField(validators=[MinValueValidator(13), MaxValueValidator(120)])
    gender = models.CharField(max_length=32, choices=GENDER_OPTIONS)
    height_cm = models.DecimalField(max_digits=5, decimal_places=2, validators=[MinValueValidator(50)])
    weight_kg = models.DecimalField(max_digits=5, decimal_places=2, validators=[MinValueValidator(20)])
    target_weight_kg = models.DecimalField(max_digits=5, decimal_places=2, validators=[MinValueValidator(20)])
    fitness_goal = models.CharField(max_length=32, choices=FITNESS_GOALS)
    activity_level = models.CharField(max_length=32, choices=ACTIVITY_LEVELS)
    gym_experience = models.CharField(max_length=32, choices=GYM_EXPERIENCE_LEVELS)
    daily_calorie_target = models.PositiveIntegerField(validators=[MinValueValidator(500)])
    daily_protein_target = models.DecimalField(max_digits=6, decimal_places=2, validators=[MinValueValidator(0)])
    daily_carb_target = models.DecimalField(max_digits=6, decimal_places=2, validators=[MinValueValidator(0)])
    daily_fat_target = models.DecimalField(max_digits=6, decimal_places=2, validators=[MinValueValidator(0)])
    sleep_target_hours = models.DecimalField(max_digits=4, decimal_places=2, validators=[MinValueValidator(1)])
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        ordering = ["-updated_at"]

    def __str__(self):
        return f"{self.user.username} profile"

