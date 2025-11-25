package com.finpla.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {
    private static PrefsManager instance;
    private final SharedPreferences prefs;
    
    private PrefsManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
    }
    
    public static synchronized PrefsManager getInstance(Context context) {
        if (instance == null) {
            instance = new PrefsManager(context);
        }
        return instance;
    }
    
    public void setUserEmail(String email) {
        prefs.edit().putString(Constants.PREF_USER_EMAIL, email).apply();
    }
    
    public String getUserEmail() {
        return prefs.getString(Constants.PREF_USER_EMAIL, Constants.DEFAULT_USER_EMAIL);
    }
    
    public void setMonthlyBudget(double budget) {
        prefs.edit().putFloat(Constants.PREF_MONTHLY_BUDGET, (float) budget).apply();
    }
    
    public double getMonthlyBudget() {
        return prefs.getFloat(Constants.PREF_MONTHLY_BUDGET, (float) Constants.DEFAULT_BUDGET);
    }
    
    public void clearAll() {
        prefs.edit().clear().apply();
    }
}
