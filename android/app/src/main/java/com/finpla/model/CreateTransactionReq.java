package com.finpla.model;

public class CreateTransactionReq {
    public double amount;
    public String type; // INCOME or EXPENSE
    public String category;
    public String date; // yyyy-MM-dd
    public String notes;

    public CreateTransactionReq(double amount, String type, String category, String date, String notes) {
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.date = date;
        this.notes = notes;
    }
}
