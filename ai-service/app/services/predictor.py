import numpy as np
from sklearn.linear_model import LinearRegression
from datetime import datetime
from typing import List, Tuple

def _to_xy(series: List[Tuple[str, float]]):
    xs, ys = [], []
    for i, (m, v) in enumerate(sorted(series, key=lambda x: x[0])):
        xs.append([i]); ys.append(v)
    return np.array(xs), np.array(ys)

def predict_next(series: list[tuple[str, float]]) -> tuple[str, float]:
    if len(series) < 2:
        m = datetime.utcnow().strftime("%Y-%m")
        return (m, series[-1][1] if series else 0.0)
    X, y = _to_xy(series)
    model = LinearRegression()
    model.fit(X, y)
    next_idx = [[len(series)]]
    pred = float(model.predict(next_idx)[0])
    last_month = sorted(series, key=lambda x: x[0])[-1][0]
    y_, m_ = map(int, last_month.split("-"))
    if m_ == 12:
        y_, m_ = y_ + 1, 1
    else:
        m_ += 1
    return (f"{y_}-{m_:02d}", max(pred, 0.0))
