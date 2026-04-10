from django.utils import timezone
from rest_framework import serializers

from .models import FoodLog


class FoodLogSerializer(serializers.ModelSerializer):
    class Meta:
        model = FoodLog
        exclude = ["user"]

    def validate(self, attrs):
        logged_at = attrs.get("logged_at", getattr(self.instance, "logged_at", timezone.now()))
        attrs["date"] = attrs.get("date") or timezone.localtime(logged_at).date()
        return attrs

