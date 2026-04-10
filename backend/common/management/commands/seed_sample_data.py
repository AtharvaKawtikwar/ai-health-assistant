from datetime import timedelta
from decimal import Decimal

from django.contrib.auth.models import User
from django.core.management.base import BaseCommand
from django.utils import timezone

from nutrition.models import FoodLog
from profiles.models import UserProfile
from recommendations.services import generate_daily_recommendations
from sleep_tracker.models import SleepLog
from workouts.models import ExerciseLog, WorkoutSession


class Command(BaseCommand):
    help = "Seeds sample data for local development."

    def handle(self, *args, **options):
        username = "demo_user"
        user, created = User.objects.get_or_create(
            username=username,
            defaults={"email": "demo@example.com", "first_name": "Demo", "last_name": "User"},
        )
        if created:
            user.set_password("DemoPass123!")
            user.save()

        UserProfile.objects.update_or_create(
            user=user,
            defaults={
                "age": 27,
                "gender": "male",
                "height_cm": Decimal("178.00"),
                "weight_kg": Decimal("76.00"),
                "target_weight_kg": Decimal("80.00"),
                "fitness_goal": "muscle_gain",
                "activity_level": "moderately_active",
                "gym_experience": "intermediate",
                "daily_calorie_target": 2800,
                "daily_protein_target": Decimal("160.00"),
                "daily_carb_target": Decimal("320.00"),
                "daily_fat_target": Decimal("80.00"),
                "sleep_target_hours": Decimal("8.00"),
            },
        )

        today = timezone.localdate()
        FoodLog.objects.get_or_create(
            user=user,
            food_name="Oats with whey protein",
            meal_type="breakfast",
            quantity="1 bowl",
            calories=Decimal("450.00"),
            protein=Decimal("32.00"),
            carbs=Decimal("48.00"),
            fats=Decimal("12.00"),
            fiber=Decimal("8.00"),
            water_ml=400,
            date=today,
        )
        FoodLog.objects.get_or_create(
            user=user,
            food_name="Chicken rice bowl",
            meal_type="lunch",
            quantity="1 plate",
            calories=Decimal("720.00"),
            protein=Decimal("48.00"),
            carbs=Decimal("72.00"),
            fats=Decimal("20.00"),
            fiber=Decimal("6.00"),
            water_ml=600,
            date=today,
        )

        sleep_end = timezone.now() - timedelta(hours=1)
        sleep_start = sleep_end - timedelta(hours=6, minutes=15)
        SleepLog.objects.get_or_create(
            user=user,
            sleep_start=sleep_start,
            sleep_end=sleep_end,
            quality_rating=3,
            notes="Sample seeded sleep log.",
            date=today,
            defaults={"duration_hours": Decimal("6.25")},
        )

        session, _ = WorkoutSession.objects.get_or_create(
            user=user,
            date=today,
            workout_type="strength",
            muscle_group="chest",
            defaults={"duration_minutes": 60, "energy_rating": 4, "notes": "Seeded sample workout."},
        )
        ExerciseLog.objects.get_or_create(
            workout_session=session,
            exercise_name="Bench Press",
            set_number=1,
            defaults={"reps": 8, "weight_kg": Decimal("60.00"), "rest_seconds": 90},
        )
        ExerciseLog.objects.get_or_create(
            workout_session=session,
            exercise_name="Incline Dumbbell Press",
            set_number=2,
            defaults={"reps": 10, "weight_kg": Decimal("22.50"), "rest_seconds": 75},
        )

        generate_daily_recommendations(user, today)
        self.stdout.write(self.style.SUCCESS("Sample data seeded. Username: demo_user Password: DemoPass123!"))

