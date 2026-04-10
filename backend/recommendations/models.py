from django.contrib.auth.models import User
from django.core.validators import MaxValueValidator, MinValueValidator
from django.db import models


class DailyInsight(models.Model):
    INSIGHT_TYPES = [
        ("recovery", "Recovery"),
        ("nutrition", "Nutrition"),
        ("hydration", "Hydration"),
        ("training", "Training"),
        ("consistency", "Consistency"),
        ("progress", "Progress"),
    ]
    PRIORITIES = [
        ("high", "High"),
        ("medium", "Medium"),
        ("low", "Low"),
    ]

    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name="daily_insights")
    date = models.DateField()
    insight_type = models.CharField(max_length=32, choices=INSIGHT_TYPES)
    title = models.CharField(max_length=255)
    message = models.TextField()
    priority = models.CharField(max_length=16, choices=PRIORITIES)
    generated_by = models.CharField(max_length=50, default="rules_engine")
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        ordering = ["date", "priority", "id"]

    def __str__(self):
        return f"{self.user.username} {self.date} {self.title}"


class RecommendationFeedback(models.Model):
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name="recommendation_feedback")
    insight = models.ForeignKey(DailyInsight, on_delete=models.CASCADE, related_name="feedback_entries")
    was_helpful = models.BooleanField()
    user_comment = models.TextField(blank=True)
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        ordering = ["-created_at"]
        unique_together = ["user", "insight"]

    def __str__(self):
        return f"{self.user.username} feedback for {self.insight_id}"


class WeeklyCheckIn(models.Model):
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name="weekly_checkins")
    date = models.DateField()
    energy_rating = models.PositiveIntegerField(validators=[MinValueValidator(1), MaxValueValidator(5)])
    soreness_rating = models.PositiveIntegerField(validators=[MinValueValidator(1), MaxValueValidator(5)])
    hunger_rating = models.PositiveIntegerField(validators=[MinValueValidator(1), MaxValueValidator(5)])
    stress_rating = models.PositiveIntegerField(validators=[MinValueValidator(1), MaxValueValidator(5)])
    adherence_rating = models.PositiveIntegerField(validators=[MinValueValidator(1), MaxValueValidator(5)])
    notes = models.TextField(blank=True)
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        ordering = ["-date", "-created_at"]
        unique_together = ["user", "date"]

    def __str__(self):
        return f"{self.user.username} check-in {self.date}"
