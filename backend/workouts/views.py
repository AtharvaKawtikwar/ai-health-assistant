from rest_framework import generics, permissions
from rest_framework.exceptions import ValidationError

from common.utils import parse_date_param

from .models import ExerciseLog, WorkoutSession
from .serializers import ExerciseLogSerializer, WorkoutSessionSerializer


class WorkoutSessionListCreateView(generics.ListCreateAPIView):
    serializer_class = WorkoutSessionSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        selected_date = parse_date_param(self.request.query_params.get("date"))
        return WorkoutSession.objects.filter(user=self.request.user, date=selected_date).prefetch_related("exercises")

    def perform_create(self, serializer):
        serializer.save(user=self.request.user)


class WorkoutSessionDetailView(generics.RetrieveUpdateDestroyAPIView):
    serializer_class = WorkoutSessionSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        return WorkoutSession.objects.filter(user=self.request.user).prefetch_related("exercises")


class ExerciseLogCreateView(generics.CreateAPIView):
    serializer_class = ExerciseLogSerializer
    permission_classes = [permissions.IsAuthenticated]

    def perform_create(self, serializer):
        workout_session = serializer.validated_data["workout_session"]
        if workout_session.user != self.request.user:
            raise ValidationError({"workout_session": "You can only add exercises to your own workout sessions."})
        serializer.save()


class ExerciseLogDetailView(generics.RetrieveUpdateDestroyAPIView):
    serializer_class = ExerciseLogSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        return ExerciseLog.objects.filter(workout_session__user=self.request.user).select_related("workout_session")

    def perform_update(self, serializer):
        workout_session = serializer.validated_data.get("workout_session", serializer.instance.workout_session)
        if workout_session.user != self.request.user:
            raise ValidationError({"workout_session": "You can only assign exercises to your own workout sessions."})
        serializer.save()

