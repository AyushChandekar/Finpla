package com.finpla.utils;

import com.finpla.BuildConfig;

public class Constants {
    // Base URLs
    public static final String BASE_URL_API = BuildConfig.BACKEND_BASE_URL;
    public static final String BASE_URL_AI = BuildConfig.AI_BASE_URL;
    
    // SharedPreferences
    public static final String PREF_NAME = "FinPlaPrefs";
    public static final String PREF_USER_EMAIL = "user_email";
    public static final String DEFAULT_USER_EMAIL = "Ayush Chandekar";
    
    // Budget
    public static final String PREF_MONTHLY_BUDGET = "monthly_budget";
    public static final double DEFAULT_BUDGET = 50000.0;
    
    // Date format
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    
    // Transaction types
    public static final String TYPE_EXPENSE = "EXPENSE";
    public static final String TYPE_INCOME = "INCOME";
    
    // Categories
    public static final String[] EXPENSE_CATEGORIES = {
        "FOOD", "TRANSPORT", "ENTERTAINMENT", "SHOPPING", 
        "UTILITIES", "HEALTH", "EDUCATION", "OTHER"
    };
    
    public static final String[] INCOME_CATEGORIES = {
        "SALARY", "INVESTMENT", "BUSINESS", "FREELANCE", "OTHER"
    };
}
