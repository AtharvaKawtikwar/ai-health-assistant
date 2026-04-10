from collections import defaultdict
from datetime import timedelta
from decimal import Decimal

from django.db.models import DecimalField, ExpressionWrapper, F, Sum
from django.utils import timezone

from nutrition.models import FoodLog
from profiles.models import UserProfile
from sleep_tracker.models import SleepLog
from workouts.models import ExerciseLog, WorkoutSession


def _decimal(value):
    return value or Decimal("0")


def get_daily_dashboard(user, selected_date=None):
    selected_date = selected_date or timezone.localdate()
    volume_expression = ExpressionWrapper(
        F("reps") * F("weight_kg"),
        output_field=DecimalField(max_digits=12, decimal_places=2),
    )

    food_logs = FoodLog.objects.filter(user=user, date=selected_date)
    sleep_logs = SleepLog.objects.filter(user=user, date=selected_date)
    workout_sessions = WorkoutSession.objects.filter(user=user, date=selected_date)
    exercise_logs = ExerciseLog.objects.filter(workout_session__user=user, workout_session__date=selected_date)

    food_totals = food_logs.aggregate(
        total_calories=Sum("calories"),
        total_protein=Sum("protein"),
        total_carbs=Sum("carbs"),
        total_fats=Sum("fats"),
        total_water=Sum("water_ml"),
    )
    sleep_total = sleep_logs.aggregate(total_sleep_hours=Sum("duration_hours"))
    total_volume = exercise_logs.aggregate(total_volume=Sum(volume_expression))

    return {
        "date": selected_date,
        "total_calories": _decimal(food_totals["total_calories"]),
        "total_protein": _decimal(food_totals["total_protein"]),
        "total_carbs": _decimal(food_totals["total_carbs"]),
        "total_fats": _decimal(food_totals["total_fats"]),
        "total_water": food_totals["total_water"] or 0,
        "total_sleep_hours": _decimal(sleep_total["total_sleep_hours"]),
        "workouts_completed": workout_sessions.count(),
        "total_sets": exercise_logs.count(),
        "total_volume": _decimal(total_volume["total_volume"]),
    }


def get_weekly_dashboard(user, start_date=None):
    end_date = timezone.localdate()
    start_date = start_date or (end_date - timedelta(days=6))
    day_count = (end_date - start_date).days + 1

    profile = UserProfile.objects.filter(user=user).first()
    food_logs = FoodLog.objects.filter(user=user, date__range=(start_date, end_date))
    sleep_logs = SleepLog.objects.filter(user=user, date__range=(start_date, end_date))
    workout_sessions = WorkoutSession.objects.filter(user=user, date__range=(start_date, end_date))

    daily_nutrition = defaultdict(lambda: {"protein": Decimal("0"), "calories": Decimal("0")})
    for row in food_logs.values("date").annotate(protein=Sum("protein"), calories=Sum("calories")):
        daily_nutrition[row["date"]]["protein"] = _decimal(row["protein"])
        daily_nutrition[row["date"]]["calories"] = _decimal(row["calories"])

    daily_sleep = {row["date"]: _decimal(row["hours"]) for row in sleep_logs.values("date").annotate(hours=Sum("duration_hours"))}

    protein_hit_days = 0
    calorie_hit_days = 0
    sleep_hit_days = 0
    workout_days = set(workout_sessions.values_list("date", flat=True))

    current_day = start_date
    total_sleep = Decimal("0")
    while current_day <= end_date:
        day_sleep = daily_sleep.get(current_day, Decimal("0"))
        total_sleep += day_sleep

        if profile:
            if profile.daily_protein_target and daily_nutrition[current_day]["protein"] >= profile.daily_protein_target:
                protein_hit_days += 1
            if profile.daily_calorie_target and daily_nutrition[current_day]["calories"] >= Decimal(str(profile.daily_calorie_target)):
                calorie_hit_days += 1
            if profile.sleep_target_hours and day_sleep >= profile.sleep_target_hours:
                sleep_hit_days += 1

        current_day += timedelta(days=1)

    protein_rate = round((protein_hit_days / day_count) * 100, 2) if profile else 0.0
    calorie_rate = round((calorie_hit_days / day_count) * 100, 2) if profile else 0.0
    workout_rate = (len(workout_days) / day_count) * 100
    sleep_rate = (sleep_hit_days / day_count) * 100 if profile else 0
    consistency_score = round((protein_rate + calorie_rate + workout_rate + sleep_rate) / 4, 2) if profile else round(workout_rate, 2)

    return {
        "start_date": start_date,
        "end_date": end_date,
        "average_sleep": round(total_sleep / Decimal(str(day_count)), 2) if day_count else Decimal("0"),
        "total_workouts": workout_sessions.count(),
        "protein_target_hit_rate": protein_rate,
        "calorie_target_hit_rate": calorie_rate,
        "consistency_score": consistency_score,
    }
