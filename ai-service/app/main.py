from fastapi import FastAPI, HTTPException
from app.schemas import *
from app.services.classifier import categorize
from app.services.predictor import predict_next
from app.services.advisor import chat as chat_llm

app = FastAPI(title="FinPla AI", version="1.0")

@app.get("/ai/v1/health")
def health_check():
    return {"status": "healthy"}

@app.post("/ai/v1/categorize", response_model=CategorizeRes)
def api_categorize(req: CategorizeReq):
    cat, conf = categorize(req.text, req.amount)
    return CategorizeRes(category=cat, confidence=conf)

@app.post("/ai/v1/predict", response_model=PredictRes)
def api_predict(req: PredictReq):
    # Handle both old format (series with month/spend) and new format (history array)
    if hasattr(req, 'history') and req.history:
        # New format from Android app
        predictions = []
        periods = req.periods if hasattr(req, 'periods') else 3
        
        # Simple moving average prediction
        history = req.history
        for i in range(periods):
            if len(history) >= 3:
                avg = sum(history[-3:]) / 3
            else:
                avg = sum(history) / len(history) if history else 0
            predictions.append(round(avg, 2))
            history.append(avg)  # Add prediction to history for next iteration
        
        return PredictRes(predictions=predictions, method="moving_average")
    else:
        # Old format
        series = [(s.month, s.spend) for s in req.series]
        nm, val = predict_next(series)
        return PredictRes(nextMonth=nm, predictedSpend=val)

@app.post("/ai/v1/insights", response_model=InsightsRes)
def api_insights(req: InsightsReq):
    total = sum(b.amount for b in req.byCategory) or 1.0
    highlights = [f"You spent {round((b.amount/total)*100):d}% on {b.category}" for b in req.byCategory]
    suggestions = ["Reduce entertainment cost", "Set aside 10% income to savings", "Review subscriptions"]
    return InsightsRes(highlights=highlights[:5], suggestions=suggestions)

@app.post("/ai/v1/chat", response_model=ChatRes)
def api_chat(req: ChatReq):
    try:
        # Handle both old format (messages array) and new format (prompt string)
        if hasattr(req, 'prompt') and req.prompt:
            # New format from Android app
            messages = [{"role": "user", "content": req.prompt}]
            reply = chat_llm(messages, req.context or {})
        else:
            # Old format
            reply = chat_llm([m.model_dump() for m in req.messages], req.context or {})
        return ChatRes(reply=reply, response=reply, model="rule-based")
    except Exception as e:
        raise HTTPException(status_code=502, detail=str(e))
