from django.contrib import admin

from .models import ExerciseLog, WorkoutSession


class ExerciseLogInline(admin.TabularInline):
    model = ExerciseLog
    extra = 0


@admin.register(WorkoutSession)
class WorkoutSessionAdmin(admin.ModelAdmin):
    list_display = ("user", "workout_type", "muscle_group", "duration_minutes", "date")
    list_filter = ("workout_type", "muscle_group", "date")
    search_fields = ("user__username", "notes")
    inlines = [ExerciseLogInline]


@admin.register(ExerciseLog)
class ExerciseLogAdmin(admin.ModelAdmin):
    list_display = ("exercise_name", "workout_session", "set_number", "reps", "weight_kg")
    search_fields = ("exercise_name", "workout_session__user__username")

