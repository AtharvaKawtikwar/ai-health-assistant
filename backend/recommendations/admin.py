from django.contrib import admin

from .models import DailyInsight, RecommendationFeedback, WeeklyCheckIn


@admin.register(DailyInsight)
class DailyInsightAdmin(admin.ModelAdmin):
    list_display = ("user", "date", "insight_type", "priority", "generated_by")
    list_filter = ("insight_type", "priority", "generated_by", "date")
    search_fields = ("user__username", "title", "message")


@admin.register(RecommendationFeedback)
class RecommendationFeedbackAdmin(admin.ModelAdmin):
    list_display = ("user", "insight", "was_helpful", "created_at")
    list_filter = ("was_helpful", "created_at")
    search_fields = ("user__username", "insight__title", "user_comment")


@admin.register(WeeklyCheckIn)
class WeeklyCheckInAdmin(admin.ModelAdmin):
    list_display = ("user", "date", "energy_rating", "soreness_rating", "hunger_rating", "stress_rating", "adherence_rating")
    list_filter = ("date",)
    search_fields = ("user__username", "notes")
