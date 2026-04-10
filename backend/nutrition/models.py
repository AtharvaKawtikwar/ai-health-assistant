from django.contrib.auth.models import User
from django.core.validators import MinValueValidator
from django.db import models
from django.utils import timezone


class FoodLog(models.Model):
    MEAL_TYPES = [
        ("breakfast", "Breakfast"),
        ("lunch", "Lunch"),
        ("dinner", "Dinner"),
        ("snack", "Snack"),
        ("pre_workout", "Pre Workout"),
        ("post_workout", "Post Workout"),
    ]

    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name="food_logs")
    meal_type = models.CharField(max_length=32, choices=MEAL_TYPES)
    food_name = models.CharField(max_length=255)
    quantity = models.CharField(max_length=100)
    calories = models.DecimalField(max_digits=8, decimal_places=2, validators=[MinValueValidator(0)])
    protein = models.DecimalField(max_digits=8, decimal_places=2, validators=[MinValueValidator(0)])
    carbs = models.DecimalField(max_digits=8, decimal_places=2, validators=[MinValueValidator(0)])
    fats = models.DecimalField(max_digits=8, decimal_places=2, validators=[MinValueValidator(0)])
    fiber = models.DecimalField(max_digits=8, decimal_places=2, validators=[MinValueValidator(0)], default=0)
    water_ml = models.PositiveIntegerField(validators=[MinValueValidator(0)], default=0)
    logged_at = models.DateTimeField(default=timezone.now)
    date = models.DateField(default=timezone.localdate)

    class Meta:
        ordering = ["-logged_at"]

    def __str__(self):
        return f"{self.user.username} - {self.food_name}"

    def save(self, *args, **kwargs):
        if self.logged_at and not self.date:
            self.date = timezone.localtime(self.logged_at).date()
        super().save(*args, **kwargs)

