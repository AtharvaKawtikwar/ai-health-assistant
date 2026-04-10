from django.db.models import Case, IntegerField, Value, When
from rest_framework import permissions, status
from rest_framework.response import Response
from rest_framework.views import APIView

from common.utils import parse_date_param

from .serializers import DailyInsightSerializer, RecommendationFeedbackSerializer, WeeklyCheckInSerializer
from .services import generate_daily_recommendations


class TodayRecommendationsView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def get(self, request):
        selected_date = parse_date_param(request.query_params.get("date"))
        insights = request.user.daily_insights.filter(date=selected_date).annotate(
            priority_rank=Case(
                When(priority="high", then=Value(0)),
                When(priority="medium", then=Value(1)),
                When(priority="low", then=Value(2)),
                default=Value(99),
                output_field=IntegerField(),
            )
        ).order_by("priority_rank", "id")
        if not insights.exists():
            insights = generate_daily_recommendations(request.user, selected_date)
        return Response(DailyInsightSerializer(insights, many=True).data, status=status.HTTP_200_OK)


class GenerateRecommendationsView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request):
        selected_date = parse_date_param(request.data.get("date") or request.query_params.get("date"))
        insights = generate_daily_recommendations(request.user, selected_date)
        return Response(DailyInsightSerializer(insights, many=True).data, status=status.HTTP_200_OK)


class RecommendationFeedbackCreateView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request):
        serializer = RecommendationFeedbackSerializer(data=request.data, context={"request": request})
        serializer.is_valid(raise_exception=True)
        feedback = serializer.save(user=request.user)
        return Response(RecommendationFeedbackSerializer(feedback).data, status=status.HTTP_201_CREATED)


class WeeklyCheckInListCreateView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def get(self, request):
        selected_date = parse_date_param(request.query_params.get("date"))
        checkins = request.user.weekly_checkins.filter(date=selected_date)
        return Response(WeeklyCheckInSerializer(checkins, many=True).data, status=status.HTTP_200_OK)

    def post(self, request):
        serializer = WeeklyCheckInSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        checkin = serializer.save(user=request.user)
        return Response(WeeklyCheckInSerializer(checkin).data, status=status.HTTP_201_CREATED)
