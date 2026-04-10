from rest_framework import serializers

from .models import DailyInsight, RecommendationFeedback, WeeklyCheckIn


class DailyInsightSerializer(serializers.ModelSerializer):
    class Meta:
        model = DailyInsight
        exclude = ["user"]
        read_only_fields = ["generated_by", "created_at"]


class RecommendationFeedbackSerializer(serializers.ModelSerializer):
    class Meta:
        model = RecommendationFeedback
        exclude = ["user"]
        read_only_fields = ["created_at"]

    def validate(self, attrs):
        insight = attrs.get("insight")
        request = self.context.get("request")
        if request and insight and insight.user_id != request.user.id:
            raise serializers.ValidationError({"insight": "You can only rate your own recommendations."})
        return attrs


class WeeklyCheckInSerializer(serializers.ModelSerializer):
    class Meta:
        model = WeeklyCheckIn
        exclude = ["user"]
        read_only_fields = ["created_at"]
