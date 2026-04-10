from django.contrib import admin

from .models import UserProfile


@admin.register(UserProfile)
class UserProfileAdmin(admin.ModelAdmin):
    list_display = ("user", "fitness_goal", "activity_level", "daily_calorie_target", "sleep_target_hours")
    search_fields = ("user__username", "user__email")

