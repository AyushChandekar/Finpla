def categorize(text: str, amount: float) -> tuple[str, float]:
    t = text.lower()
    if any(k in t for k in ["grocery", "supermarket", "food", "restaurant"]):
        return "FOOD", 0.9
    if any(k in t for k in ["uber", "bus", "train", "taxi", "fuel"]):
        return "TRANSPORT", 0.85
    if any(k in t for k in ["netflix", "movie", "music", "game"]):
        return "ENTERTAINMENT", 0.8
    if amount >= 500 and any(k in t for k in ["rent", "lease"]):
        return "RENT", 0.95
    return "OTHER", 0.5
