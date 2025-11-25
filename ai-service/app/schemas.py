from pydantic import BaseModel
from typing import List, Optional

class CategorizeReq(BaseModel):
    text: str
    amount: float

class CategorizeRes(BaseModel):
    category: str
    confidence: float

class SeriesItem(BaseModel):
    month: str
    spend: float

class PredictReq(BaseModel):
    userId: Optional[str] = None
    series: Optional[List[SeriesItem]] = None
    history: Optional[List[float]] = None  # New format from Android
    periods: Optional[int] = 3  # New format from Android

class PredictRes(BaseModel):
    nextMonth: Optional[str] = None
    predictedSpend: Optional[float] = None
    predictions: Optional[List[float]] = None  # New format for Android
    method: Optional[str] = None  # New format for Android

class ByCategoryItem(BaseModel):
    category: str
    amount: float

class InsightsReq(BaseModel):
    byCategory: List[ByCategoryItem]
    totalIncome: float
    totalExpense: float

class InsightsRes(BaseModel):
    highlights: List[str]
    suggestions: List[str]

class ChatMessage(BaseModel):
    role: str
    content: str

class ChatReq(BaseModel):
    userId: Optional[str] = None
    messages: Optional[List[ChatMessage]] = None
    prompt: Optional[str] = None  # New format from Android
    context: Optional[str] = None  # Can be dict or string

class ChatRes(BaseModel):
    reply: Optional[str] = None
    response: Optional[str] = None  # Alias for Android
    model: Optional[str] = "rule-based"
