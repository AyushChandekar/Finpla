package com.finpla.utils;

import android.text.TextUtils;
import android.util.Patterns;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ValidationUtils {
    
    public static boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
    
    public static boolean isValidAmount(String amountStr) {
        if (TextUtils.isEmpty(amountStr)) return false;
        try {
            double amount = Double.parseDouble(amountStr);
            return amount > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static boolean isValidDate(String dateStr) {
        if (TextUtils.isEmpty(dateStr)) return false;
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constants.DATE_FORMAT);
            LocalDate.parse(dateStr, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
    
    public static boolean isNotEmpty(String str) {
        return !TextUtils.isEmpty(str) && !str.trim().isEmpty();
    }
    
    public static double parseAmount(String amountStr) {
        try {
            return Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
    
    public static String getErrorMessage(String field, String value) {
        if (TextUtils.isEmpty(value)) {
            return field + " is required";
        }
        
        switch (field.toLowerCase()) {
            case "email":
                return "Invalid email address";
            case "amount":
                return "Amount must be a positive number";
            case "date":
                return "Invalid date format (use yyyy-MM-dd)";
            default:
                return field + " is invalid";
        }
    }
}
