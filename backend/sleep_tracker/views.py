from rest_framework import generics, permissions

from common.utils import parse_date_param

from .models import SleepLog
from .serializers import SleepLogSerializer


class SleepLogListCreateView(generics.ListCreateAPIView):
    serializer_class = SleepLogSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        selected_date = parse_date_param(self.request.query_params.get("date"))
        return SleepLog.objects.filter(user=self.request.user, date=selected_date)

    def perform_create(self, serializer):
        serializer.save(user=self.request.user)


class SleepLogDetailView(generics.RetrieveUpdateDestroyAPIView):
    serializer_class = SleepLogSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        return SleepLog.objects.filter(user=self.request.user)

