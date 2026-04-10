from django.urls import path

from .views import CustomTokenObtainPairView, CustomTokenRefreshView, MeView, RegisterView


urlpatterns = [
    path("register/", RegisterView.as_view(), name="register"),
    path("login/", CustomTokenObtainPairView.as_view(), name="login"),
    path("refresh/", CustomTokenRefreshView.as_view(), name="refresh"),
    path("me/", MeView.as_view(), name="me"),
]

