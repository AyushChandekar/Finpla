package com.finpla.model;

import java.util.List;

public class PredictRequest {
    public List<Double> history;
    public int periods;
    
    public PredictRequest(List<Double> history, int periods) {
        this.history = history;
        this.periods = periods;
    }
}
