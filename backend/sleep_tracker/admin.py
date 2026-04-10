from django.contrib import admin

from .models import SleepLog


@admin.register(SleepLog)
class SleepLogAdmin(admin.ModelAdmin):
    list_display = ("user", "date", "duration_hours", "quality_rating")
    list_filter = ("date", "quality_rating")
    search_fields = ("user__username",)

