from datetime import timedelta
from decimal import Decimal

from django.conf import settings
from django.db.models import Case, Count, DecimalField, ExpressionWrapper, F, IntegerField, Q, Sum, Value, When
from django.utils import timezone

from nutrition.models import FoodLog
from profiles.models import UserProfile
from sleep_tracker.models import SleepLog
from workouts.models import ExerciseLog, WorkoutSession

from .ai import AIContext, AIRecommendationBatch
from .models import DailyInsight, RecommendationFeedback, WeeklyCheckIn


def _decimal(value):
    return value or Decimal("0")


def _create_insight(user, date, insight_type, title, message, priority, generated_by="rules_engine"):
    return DailyInsight.objects.create(
        user=user,
        date=date,
        insight_type=insight_type,
        title=title,
        message=message,
        priority=priority,
        generated_by=generated_by,
    )


def _recent_checkin(user, selected_date):
    return (
        WeeklyCheckIn.objects.filter(user=user, date__lte=selected_date)
        .order_by("-date")
        .first()
    )


def _feedback_stats(user, insight_type, selected_date, days=7):
    start_date = selected_date - timedelta(days=days - 1)
    feedback_qs = RecommendationFeedback.objects.filter(
        user=user,
        insight__date__range=(start_date, selected_date),
        insight__insight_type=insight_type,
    )
    stats = feedback_qs.aggregate(
        total=Count("id"),
        helpful=Count("id", filter=Q(was_helpful=True)),
    )
    total = stats["total"] or 0
    helpful = stats["helpful"] or 0
    ratio = helpful / total if total else None
    return total, ratio


def _recent_feedback(user, selected_date, days=7):
    start_date = selected_date - timedelta(days=days - 1)
    feedback_qs = RecommendationFeedback.objects.filter(
        user=user,
        insight__date__range=(start_date, selected_date),
    ).select_related("insight")
    items = []
    for feedback in feedback_qs[:10]:
        items.append(
            {
                "insight_type": feedback.insight.insight_type,
                "title": feedback.insight.title,
                "was_helpful": feedback.was_helpful,
                "comment": feedback.user_comment,
            }
        )
    return items


def _recent_checkins(user, selected_date, days=7):
    start_date = selected_date - timedelta(days=days - 1)
    checkins = []
    for row in WeeklyCheckIn.objects.filter(user=user, date__range=(start_date, selected_date)).order_by("-date").values(
        "date",
        "energy_rating",
        "soreness_rating",
        "hunger_rating",
        "stress_rating",
        "adherence_rating",
        "notes",
    )[:3]:
        row["date"] = str(row["date"])
        checkins.append(row)
    return checkins


def _build_daily_summary(user, selected_date):
    food_logs = FoodLog.objects.filter(user=user, date=selected_date)
    sleep_logs = SleepLog.objects.filter(user=user, date=selected_date)
    workout_sessions = WorkoutSession.objects.filter(user=user, date=selected_date)
    exercise_logs = ExerciseLog.objects.filter(workout_session__user=user, workout_session__date=selected_date)

    volume_expression = ExpressionWrapper(
        F("reps") * F("weight_kg"),
        output_field=DecimalField(max_digits=12, decimal_places=2),
    )
    nutrition_totals = food_logs.aggregate(
        calories=Sum("calories"),
        protein=Sum("protein"),
        carbs=Sum("carbs"),
        fats=Sum("fats"),
        water_ml=Sum("water_ml"),
    )
    sleep_total = sleep_logs.aggregate(total_sleep_hours=Sum("duration_hours"))
    volume_total = exercise_logs.aggregate(total_volume=Sum(volume_expression))

    return {
        "date": str(selected_date),
        "calories": float(_decimal(nutrition_totals["calories"])),
        "protein": float(_decimal(nutrition_totals["protein"])),
        "carbs": float(_decimal(nutrition_totals["carbs"])),
        "fats": float(_decimal(nutrition_totals["fats"])),
        "water_ml": int(nutrition_totals["water_ml"] or 0),
        "sleep_hours": float(_decimal(sleep_total["total_sleep_hours"])),
        "workouts_completed": workout_sessions.count(),
        "total_sets": exercise_logs.count(),
        "total_volume": float(_decimal(volume_total["total_volume"])),
    }


def _build_weekly_summary(user, selected_date):
    start_date = selected_date - timedelta(days=6)
    end_date = selected_date

    profile = UserProfile.objects.filter(user=user).first()
    food_logs = FoodLog.objects.filter(user=user, date__range=(start_date, end_date))
    sleep_logs = SleepLog.objects.filter(user=user, date__range=(start_date, end_date))
    workout_sessions = WorkoutSession.objects.filter(user=user, date__range=(start_date, end_date))

    daily_nutrition = {}
    for row in food_logs.values("date").annotate(protein=Sum("protein"), calories=Sum("calories")):
        daily_nutrition[str(row["date"])] = {
            "protein": float(_decimal(row["protein"])),
            "calories": float(_decimal(row["calories"])),
        }

    daily_sleep = {
        str(row["date"]): float(_decimal(row["hours"]))
        for row in sleep_logs.values("date").annotate(hours=Sum("duration_hours"))
    }

    return {
        "start_date": str(start_date),
        "end_date": str(end_date),
        "profile": {
            "fitness_goal": profile.fitness_goal if profile else None,
            "daily_calorie_target": int(profile.daily_calorie_target) if profile else None,
            "daily_protein_target": float(profile.daily_protein_target) if profile else None,
            "sleep_target_hours": float(profile.sleep_target_hours) if profile else None,
        },
        "workout_days": [str(day) for day in workout_sessions.values_list("date", flat=True)],
        "daily_nutrition": daily_nutrition,
        "daily_sleep": daily_sleep,
    }


def _call_ai_recommendations(user, selected_date, rules_insights):
    if not getattr(settings, "AI_RECOMMENDATIONS_ENABLED", False):
        return []
    api_key = getattr(settings, "OPENAI_API_KEY", "")
    if not api_key:
        return []

    try:
        from openai import OpenAI
    except Exception:
        return []

    profile = UserProfile.objects.filter(user=user).first()
    context = AIContext(
        profile={
            "age": profile.age if profile else None,
            "gender": profile.gender if profile else None,
            "height_cm": str(profile.height_cm) if profile else None,
            "weight_kg": str(profile.weight_kg) if profile else None,
            "target_weight_kg": str(profile.target_weight_kg) if profile else None,
            "fitness_goal": profile.fitness_goal if profile else None,
            "activity_level": profile.activity_level if profile else None,
            "gym_experience": profile.gym_experience if profile else None,
            "daily_calorie_target": profile.daily_calorie_target if profile else None,
            "daily_protein_target": str(profile.daily_protein_target) if profile else None,
            "daily_carb_target": str(profile.daily_carb_target) if profile else None,
            "daily_fat_target": str(profile.daily_fat_target) if profile else None,
            "sleep_target_hours": str(profile.sleep_target_hours) if profile else None,
        },
        daily_summary=_build_daily_summary(user, selected_date),
        weekly_summary=_build_weekly_summary(user, selected_date),
        recent_checkins=_recent_checkins(user, selected_date),
        recent_feedback=_recent_feedback(user, selected_date),
        rules_insights=rules_insights,
    )

    client = OpenAI(api_key=api_key)
    prompt = (
        "You are a supportive, evidence-based health coach for a small pilot app. "
        "Use only the supplied user data. Do not diagnose, prescribe medication, or mention hidden chain-of-thought. "
        "Write concise, practical, personalized recommendations. Return at most 3 recommendations. "
        "Prioritize the user's stated goal, current logs, weekly check-ins, and any feedback patterns. "
        "If a rule-based recommendation is already present and still useful, improve it instead of repeating it verbatim."
    )
    payload = context.to_prompt_payload()

    try:
        result = client.responses.parse(
            model=getattr(settings, "OPENAI_MODEL", "gpt-5"),
            input=[
                {
                    "role": "system",
                    "content": prompt,
                },
                {
                    "role": "user",
                    "content": f"User context:\n{payload}",
                },
            ],
            text_format=AIRecommendationBatch,
            max_output_tokens=500,
        )
    except Exception:
        return []

    parsed = getattr(result, "output_parsed", None)
    if not parsed:
        return []

    ai_insights = []
    max_insights = getattr(settings, "AI_RECOMMENDATION_MAX_INSIGHTS", 3)
    existing_titles = {item["title"].strip().lower() for item in rules_insights if item.get("title")}
    for item in parsed.recommendations[:max_insights]:
        if item.title.strip().lower() in existing_titles:
            continue
        ai_insights.append(
            DailyInsight.objects.create(
                user=user,
                date=selected_date,
                insight_type=item.insight_type,
                title=item.title,
                message=item.message,
                priority=item.priority,
                generated_by="ai",
            )
        )
    return ai_insights


def _should_emit_soft_nudge(user, insight_type, selected_date):
    total, ratio = _feedback_stats(user, insight_type, selected_date)
    if total < 3:
        return True
    return ratio is None or ratio >= 0.34


def generate_daily_recommendations(user, selected_date=None):
    selected_date = selected_date or timezone.localdate()
    DailyInsight.objects.filter(user=user, date=selected_date, generated_by__in=["rules_engine", "ai"]).delete()

    profile = UserProfile.objects.filter(user=user).first()
    insights = []
    volume_expression = ExpressionWrapper(
        F("reps") * F("weight_kg"),
        output_field=DecimalField(max_digits=12, decimal_places=2),
    )
    recent_checkin = _recent_checkin(user, selected_date)

    food_logs = FoodLog.objects.filter(user=user, date=selected_date)
    sleep_logs = SleepLog.objects.filter(user=user, date=selected_date)
    workout_sessions = WorkoutSession.objects.filter(user=user, date=selected_date)

    nutrition_totals = food_logs.aggregate(
        calories=Sum("calories"),
        protein=Sum("protein"),
        water_ml=Sum("water_ml"),
    )
    total_calories = _decimal(nutrition_totals["calories"])
    total_protein = _decimal(nutrition_totals["protein"])
    total_water_ml = nutrition_totals["water_ml"] or 0
    total_sleep = _decimal(sleep_logs.aggregate(total=Sum("duration_hours"))["total"])

    if total_sleep and total_sleep < Decimal("6"):
        insights.append(
            _create_insight(
                user,
                selected_date,
                "recovery",
                "Prioritize recovery today",
                "You slept under 6 hours. Dial back training intensity and focus on rest, hydration, and mobility work.",
                "high",
            )
        )
    elif total_sleep and Decimal("6") <= total_sleep < Decimal("7"):
        if _should_emit_soft_nudge(user, "recovery", selected_date):
            insights.append(
                _create_insight(
                    user,
                    selected_date,
                    "recovery",
                    "Keep training lighter",
                    "Your sleep landed between 6 and 7 hours. A lighter workout or reduced volume would support recovery better today.",
                    "medium",
                )
            )

    if recent_checkin:
        if recent_checkin.energy_rating <= 2:
            insights.append(
                _create_insight(
                    user,
                    selected_date,
                    "recovery",
                    "Energy looks low this week",
                    "Your recent check-in shows low energy. Keep the next session lighter and prioritize carbs, sleep, and hydration.",
                    "high",
                )
            )
        if recent_checkin.soreness_rating >= 4:
            insights.append(
                _create_insight(
                    user,
                    selected_date,
                    "recovery",
                    "You seem quite sore",
                    "High soreness from your recent check-in suggests a recovery day, mobility work, or lower volume would be smart.",
                    "medium",
                )
            )
        if profile and recent_checkin.hunger_rating >= 4 and total_calories < Decimal("0.9") * Decimal(str(profile.daily_calorie_target)):
            insights.append(
                _create_insight(
                    user,
                    selected_date,
                    "nutrition",
                    "Hunger is high",
                    "You reported a high hunger level. An extra balanced snack or meal may help your recovery and consistency.",
                    "medium",
                )
            )
        if recent_checkin.stress_rating >= 4:
            insights.append(
                _create_insight(
                    user,
                    selected_date,
                    "recovery",
                    "Stress is elevated",
                    "High stress often hurts recovery. Keep training simple today and aim for a steady routine rather than max effort.",
                    "medium",
                )
            )

    is_evening_or_past = selected_date < timezone.localdate() or timezone.localtime().hour >= 18
    if profile and is_evening_or_past and profile.daily_protein_target:
        if total_protein < Decimal("0.7") * profile.daily_protein_target:
            insights.append(
                _create_insight(
                    user,
                    selected_date,
                    "nutrition",
                    "Protein intake is trailing",
                    "You are below 70% of your protein target by evening. Add a high-protein meal or snack to close the gap.",
                    "high",
                )
            )

    if profile and profile.fitness_goal == "muscle_gain" and profile.daily_calorie_target:
        if total_calories < Decimal("0.85") * Decimal(str(profile.daily_calorie_target)):
            insights.append(
                _create_insight(
                    user,
                    selected_date,
                    "nutrition",
                    "Calories look low for muscle gain",
                    "Your intake is below the level usually needed for muscle gain. Consider an extra balanced meal later today.",
                    "medium",
                )
            )

    if total_water_ml < 2000 and _should_emit_soft_nudge(user, "hydration", selected_date):
        insights.append(
            _create_insight(
                user,
                selected_date,
                "hydration",
                "Hydration reminder",
                "Your logged water intake is low. Try adding another 500 to 1000 ml across the rest of the day.",
                "medium",
            )
        )

    same_group = False
    previous_date = selected_date - timedelta(days=1)
    previous_groups = set(
        WorkoutSession.objects.filter(user=user, date=previous_date).values_list("muscle_group", flat=True)
    )
    for session in workout_sessions:
        if session.muscle_group in previous_groups:
            same_group = True
            break

    if same_group and _should_emit_soft_nudge(user, "training", selected_date):
        insights.append(
            _create_insight(
                user,
                selected_date,
                "training",
                "Recovery reminder for repeated muscle group",
                "You trained the same muscle group on consecutive days. Consider reducing intensity or switching focus to recovery.",
                "medium",
            )
        )

    if profile and profile.fitness_goal == "muscle_gain" and _should_emit_soft_nudge(user, "consistency", selected_date):
        last_three_days = [selected_date - timedelta(days=offset) for offset in range(0, 3)]
        workouts_last_three_days = WorkoutSession.objects.filter(user=user, date__in=last_three_days).exists()
        if not workouts_last_three_days:
            insights.append(
                _create_insight(
                    user,
                    selected_date,
                    "consistency",
                    "Consistency check-in",
                    "You have missed the last 3 workout days while aiming for muscle gain. A short session today can help rebuild momentum.",
                    "high",
                )
            )

    current_week_start = selected_date - timedelta(days=6)
    previous_week_start = current_week_start - timedelta(days=7)
    previous_week_end = current_week_start - timedelta(days=1)

    current_volume = (
        ExerciseLog.objects.filter(workout_session__user=user, workout_session__date__range=(current_week_start, selected_date))
        .aggregate(total=Sum(volume_expression))["total"]
        or Decimal("0")
    )
    previous_volume = (
        ExerciseLog.objects.filter(
            workout_session__user=user,
            workout_session__date__range=(previous_week_start, previous_week_end),
        ).aggregate(total=Sum(volume_expression))["total"]
        or Decimal("0")
    )

    if current_volume > previous_volume and current_volume > 0:
        insights.append(
            _create_insight(
                user,
                selected_date,
                "progress",
                "Training volume is improving",
                "Your weekly training volume is up compared with last week. Nice work building momentum.",
                "low",
            )
        )

    if not insights:
        insights.append(
            _create_insight(
                user,
                selected_date,
                "progress",
                "Solid day so far",
                "Your current logs do not trigger any warnings. Keep following your routine and logging consistently.",
                "low",
            )
        )

    rules_payload = [
        {
            "insight_type": insight.insight_type,
            "title": insight.title,
            "message": insight.message,
            "priority": insight.priority,
        }
        for insight in insights
    ]
    _call_ai_recommendations(user, selected_date, rules_payload)

    return (
        DailyInsight.objects.filter(user=user, date=selected_date)
        .annotate(
            priority_rank=Case(
                When(priority="high", then=Value(0)),
                When(priority="medium", then=Value(1)),
                When(priority="low", then=Value(2)),
                default=Value(99),
                output_field=IntegerField(),
            )
        )
        .order_by("priority_rank", "id")
    )
