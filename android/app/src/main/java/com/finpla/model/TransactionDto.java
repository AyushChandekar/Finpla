package com.finpla.model;

public class TransactionDto {
    public String id;
    public String userEmail;
    public double amount;
    public String type; // INCOME or EXPENSE
    public String category;
    public String date; // ISO yyyy-MM-dd
    public String notes;
}
