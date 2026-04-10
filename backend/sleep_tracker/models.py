from decimal import Decimal

from django.contrib.auth.models import User
from django.core.validators import MaxValueValidator, MinValueValidator
from django.db import models
from django.utils import timezone


class SleepLog(models.Model):
    user = models.ForeignKey(User, on_delete=models.CASCADE, related_name="sleep_logs")
    sleep_start = models.DateTimeField()
    sleep_end = models.DateTimeField()
    duration_hours = models.DecimalField(max_digits=4, decimal_places=2, validators=[MinValueValidator(0)])
    quality_rating = models.PositiveIntegerField(validators=[MinValueValidator(1), MaxValueValidator(5)])
    notes = models.TextField(blank=True)
    date = models.DateField(default=timezone.localdate)

    class Meta:
        ordering = ["-sleep_start"]

    def __str__(self):
        return f"{self.user.username} sleep {self.date}"

    def save(self, *args, **kwargs):
        duration = (self.sleep_end - self.sleep_start).total_seconds() / 3600
        self.duration_hours = Decimal(str(round(duration, 2)))
        self.date = timezone.localtime(self.sleep_end).date()
        super().save(*args, **kwargs)
