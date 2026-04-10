from rest_framework import generics, permissions

from common.utils import parse_date_param

from .models import FoodLog
from .serializers import FoodLogSerializer


class FoodLogListCreateView(generics.ListCreateAPIView):
    serializer_class = FoodLogSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        selected_date = parse_date_param(self.request.query_params.get("date"))
        return FoodLog.objects.filter(user=self.request.user, date=selected_date)

    def perform_create(self, serializer):
        serializer.save(user=self.request.user)


class FoodLogDetailView(generics.RetrieveUpdateDestroyAPIView):
    serializer_class = FoodLogSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        return FoodLog.objects.filter(user=self.request.user)

