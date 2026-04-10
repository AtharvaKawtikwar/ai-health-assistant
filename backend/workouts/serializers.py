from rest_framework import serializers

from .models import ExerciseLog, WorkoutSession


class ExerciseLogSerializer(serializers.ModelSerializer):
    class Meta:
        model = ExerciseLog
        fields = ["id", "workout_session", "exercise_name", "set_number", "reps", "weight_kg", "rest_seconds"]


class WorkoutSessionSerializer(serializers.ModelSerializer):
    exercises = ExerciseLogSerializer(many=True, read_only=True)

    class Meta:
        model = WorkoutSession
        exclude = ["user"]
        read_only_fields = ["created_at"]

