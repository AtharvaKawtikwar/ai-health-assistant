from django.contrib import admin

from .models import FoodLog


@admin.register(FoodLog)
class FoodLogAdmin(admin.ModelAdmin):
    list_display = ("user", "food_name", "meal_type", "calories", "protein", "date")
    list_filter = ("meal_type", "date")
    search_fields = ("user__username", "food_name")

