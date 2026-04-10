from django.urls import path

from .views import TodayDashboardView, WeeklyDashboardView


urlpatterns = [
    path("today/", TodayDashboardView.as_view(), name="dashboard-today"),
    path("weekly/", WeeklyDashboardView.as_view(), name="dashboard-weekly"),
]

