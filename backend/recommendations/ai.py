from __future__ import annotations

from dataclasses import asdict, dataclass
from typing import List

from pydantic import BaseModel, Field


class AIRecommendationItem(BaseModel):
    insight_type: str = Field(description="One of recovery, nutrition, hydration, training, consistency, or progress.")
    title: str = Field(description="Short recommendation title.")
    message: str = Field(description="Friendly personalized coaching message.")
    priority: str = Field(description="One of high, medium, or low.")


class AIRecommendationBatch(BaseModel):
    recommendations: List[AIRecommendationItem]


@dataclass
class AIContext:
    profile: dict
    daily_summary: dict
    weekly_summary: dict
    recent_checkins: list
    recent_feedback: list
    rules_insights: list

    def to_prompt_payload(self):
        return asdict(self)
