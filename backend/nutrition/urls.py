from django.urls import path

from .views import FoodLogDetailView, FoodLogListCreateView


urlpatterns = [
    path("", FoodLogListCreateView.as_view(), name="food-list-create"),
    path("<int:pk>/", FoodLogDetailView.as_view(), name="food-detail"),
]

