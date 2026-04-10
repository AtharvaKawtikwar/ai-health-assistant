from django.urls import path

from .views import SleepLogDetailView, SleepLogListCreateView


urlpatterns = [
    path("", SleepLogListCreateView.as_view(), name="sleep-list-create"),
    path("<int:pk>/", SleepLogDetailView.as_view(), name="sleep-detail"),
]

