from rest_framework import serializers


class DailyDashboardSerializer(serializers.Serializer):
    date = serializers.DateField()
    total_calories = serializers.DecimalField(max_digits=10, decimal_places=2)
    total_protein = serializers.DecimalField(max_digits=10, decimal_places=2)
    total_carbs = serializers.DecimalField(max_digits=10, decimal_places=2)
    total_fats = serializers.DecimalField(max_digits=10, decimal_places=2)
    total_water = serializers.IntegerField()
    total_sleep_hours = serializers.DecimalField(max_digits=10, decimal_places=2)
    workouts_completed = serializers.IntegerField()
    total_sets = serializers.IntegerField()
    total_volume = serializers.DecimalField(max_digits=12, decimal_places=2)


class WeeklyDashboardSerializer(serializers.Serializer):
    start_date = serializers.DateField()
    end_date = serializers.DateField()
    average_sleep = serializers.DecimalField(max_digits=10, decimal_places=2)
    total_workouts = serializers.IntegerField()
    protein_target_hit_rate = serializers.FloatField()
    calorie_target_hit_rate = serializers.FloatField()
    consistency_score = serializers.FloatField()

