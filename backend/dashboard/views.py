from rest_framework import permissions, status
from rest_framework.response import Response
from rest_framework.views import APIView

from common.utils import parse_date_param

from .serializers import DailyDashboardSerializer, WeeklyDashboardSerializer
from .services import get_daily_dashboard, get_weekly_dashboard


class TodayDashboardView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def get(self, request):
        selected_date = parse_date_param(request.query_params.get("date"))
        payload = get_daily_dashboard(request.user, selected_date)
        return Response(DailyDashboardSerializer(payload).data, status=status.HTTP_200_OK)


class WeeklyDashboardView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def get(self, request):
        raw_start_date = request.query_params.get("start_date")
        start_date = parse_date_param(raw_start_date, field_name="start_date") if raw_start_date else None
        payload = get_weekly_dashboard(request.user, start_date)
        return Response(WeeklyDashboardSerializer(payload).data, status=status.HTTP_200_OK)
