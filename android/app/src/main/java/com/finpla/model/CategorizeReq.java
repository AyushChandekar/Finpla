package com.finpla.model;

public class CategorizeReq {
    public String text;
    public double amount;

    public CategorizeReq(String text, double amount) {
        this.text = text;
        this.amount = amount;
    }
}
