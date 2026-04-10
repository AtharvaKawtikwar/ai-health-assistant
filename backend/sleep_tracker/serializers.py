from decimal import Decimal

from rest_framework import serializers

from .models import SleepLog


class SleepLogSerializer(serializers.ModelSerializer):
    duration_hours = serializers.DecimalField(max_digits=4, decimal_places=2, read_only=True)

    class Meta:
        model = SleepLog
        fields = [
            "id",
            "sleep_start",
            "sleep_end",
            "duration_hours",
            "quality_rating",
            "notes",
            "date",
        ]
        read_only_fields = ["duration_hours", "date"]

    def validate(self, attrs):
        sleep_start = attrs.get("sleep_start", getattr(self.instance, "sleep_start", None))
        sleep_end = attrs.get("sleep_end", getattr(self.instance, "sleep_end", None))
        if sleep_start and sleep_end and sleep_end <= sleep_start:
            raise serializers.ValidationError({"sleep_end": "Sleep end must be after sleep start."})
        return attrs
