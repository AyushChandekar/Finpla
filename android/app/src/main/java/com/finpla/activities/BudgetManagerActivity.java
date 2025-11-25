package com.finpla.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.finpla.databinding.ActivityBudgetManagerBinding;
import com.finpla.model.TransactionDto;
import com.finpla.network.Network;
import com.finpla.utils.Constants;
import com.finpla.utils.NetworkUtils;
import com.finpla.utils.PrefsManager;
import com.finpla.utils.ValidationUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BudgetManagerActivity extends AppCompatActivity {
    private ActivityBudgetManagerBinding binding;
    private PrefsManager prefsManager;
    private double currentBudget;
    private double totalExpenses = 0;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBudgetManagerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        prefsManager = PrefsManager.getInstance(this);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Budget Manager");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        currentBudget = prefsManager.getMonthlyBudget();
        binding.etBudget.setText(String.valueOf(currentBudget));
        
        binding.btnSaveBudget.setOnClickListener(v -> saveBudget());
        binding.btnCalculateExpenses.setOnClickListener(v -> calculateMonthlyExpenses());
        
        updateBudgetDisplay();
    }
    
    private void saveBudget() {
        String budgetStr = binding.etBudget.getText().toString().trim();
        
        if (!ValidationUtils.isValidAmount(budgetStr)) {
            Toast.makeText(this, "Please enter a valid budget amount", Toast.LENGTH_SHORT).show();
            return;
        }
        
        double budget = ValidationUtils.parseAmount(budgetStr);
        prefsManager.setMonthlyBudget(budget);
        currentBudget = budget;
        
        Toast.makeText(this, "Budget saved successfully", Toast.LENGTH_SHORT).show();
        updateBudgetDisplay();
    }
    
    private void calculateMonthlyExpenses() {
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, NetworkUtils.getNetworkErrorMessage(), Toast.LENGTH_SHORT).show();
            return;
        }
        
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvExpensesInfo.setText("Calculating...");
        
        String userEmail = prefsManager.getUserEmail();
        
        Network.backend().listTransactions(userEmail).enqueue(new Callback<List<TransactionDto>>() {
            @Override
            public void onResponse(Call<List<TransactionDto>> call, Response<List<TransactionDto>> response) {
                binding.progressBar.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null) {
                    // Calculate current month's expenses
                    totalExpenses = 0;
                    String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
                    
                    for (TransactionDto txn : response.body()) {
                        if (txn.date != null && txn.date.startsWith(currentMonth) && 
                            Constants.TYPE_EXPENSE.equals(txn.type)) {
                            totalExpenses += Math.abs(txn.amount);
                        }
                    }
                    
                    updateBudgetDisplay();
                } else {
                    Toast.makeText(BudgetManagerActivity.this, 
                            "Failed to load transactions: HTTP " + response.code(), 
                            Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<List<TransactionDto>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(BudgetManagerActivity.this, 
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void updateBudgetDisplay() {
        binding.tvCurrentBudget.setText("Monthly Budget: ₹" + String.format("%.2f", currentBudget));
        binding.tvTotalExpenses.setText("This Month's Expenses: ₹" + String.format("%.2f", totalExpenses));
        
        double remaining = currentBudget - totalExpenses;
        double percentage = (totalExpenses / currentBudget) * 100;
        
        binding.tvRemaining.setText("Remaining: ₹" + String.format("%.2f", remaining));
        binding.tvPercentage.setText(String.format("%.1f%% of budget used", percentage));
        
        // Color code based on percentage
        int color;
        String status;
        if (percentage >= 100) {
            color = getColor(android.R.color.holo_red_dark);
            status = "⚠ Budget exceeded!";
        } else if (percentage >= 80) {
            color = getColor(android.R.color.holo_orange_dark);
            status = "⚠ Warning: High spending";
        } else if (percentage >= 60) {
            color = getColor(android.R.color.holo_blue_light);
            status = "ℹ On track";
        } else {
            color = getColor(android.R.color.holo_green_dark);
            status = "✓ Under budget";
        }
        
        binding.tvStatus.setText(status);
        binding.tvStatus.setTextColor(color);
        binding.tvPercentage.setTextColor(color);
        
        String info = "Track your monthly spending and stay within budget. " +
                     "Tap 'Calculate Expenses' to refresh your current month's data.";
        binding.tvExpensesInfo.setText(info);
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
