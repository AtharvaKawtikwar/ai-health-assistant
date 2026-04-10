from datetime import datetime

from django.utils import timezone
from rest_framework.exceptions import ValidationError


def parse_date_param(value, field_name="date"):
    if not value:
        return timezone.localdate()

    try:
        return datetime.strptime(value, "%Y-%m-%d").date()
    except ValueError as exc:
        raise ValidationError({field_name: "Expected format YYYY-MM-DD."}) from exc

