package com.finpla;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.finpla.activities.AIInsightsActivity;
import com.finpla.databinding.ActivityMainBinding;
import com.finpla.model.TransactionDto;
import com.finpla.network.Network;
import com.finpla.ui.AddTransactionActivity;
import com.finpla.ui.TransactionsActivity;
import com.finpla.utils.Constants;
import com.finpla.utils.PrefsManager;

import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private PrefsManager prefsManager;
    private double totalIncome = 0;
    private double totalExpense = 0;
    private double balance = 0;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        prefsManager = PrefsManager.getInstance(this);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("FinPla - AI Finance Planner");
        }
        
        String userEmail = prefsManager.getUserEmail();
        binding.tvWelcome.setText("Welcome to FinPla\n" + userEmail);
        
        setupNavigationButtons();
        loadDashboardData();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }
    
    private void setupNavigationButtons() {
        binding.cardAddTransaction.setOnClickListener(v -> 
            startActivity(new Intent(this, AddTransactionActivity.class)));
        
        binding.cardViewTransactions.setOnClickListener(v -> 
            startActivity(new Intent(this, TransactionsActivity.class)));
        
        binding.cardAiInsights.setOnClickListener(v -> 
            startActivity(new Intent(this, AIInsightsActivity.class)));
    }
    
    private void loadDashboardData() {
        binding.progressDashboard.setVisibility(View.VISIBLE);
        
        String userEmail = prefsManager.getUserEmail();
        
        Network.backend().listTransactions(userEmail).enqueue(new Callback<List<TransactionDto>>() {
            @Override
            public void onResponse(Call<List<TransactionDto>> call, Response<List<TransactionDto>> response) {
                binding.progressDashboard.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null) {
                    calculateTotals(response.body());
                    updateDashboardUI();
                } else {
                    showDefaultDashboard();
                }
            }
            
            @Override
            public void onFailure(Call<List<TransactionDto>> call, Throwable t) {
                binding.progressDashboard.setVisibility(View.GONE);
                showDefaultDashboard();
            }
        });
    }
    
    private void calculateTotals(List<TransactionDto> transactions) {
        totalIncome = 0;
        totalExpense = 0;
        
        for (TransactionDto txn : transactions) {
            if (Constants.TYPE_INCOME.equals(txn.type)) {
                totalIncome += Math.abs(txn.amount);
            } else if (Constants.TYPE_EXPENSE.equals(txn.type)) {
                totalExpense += Math.abs(txn.amount);
            }
        }
        
        balance = totalIncome - totalExpense;
    }
    
    private void updateDashboardUI() {
        binding.tvTotalIncome.setText("₹" + String.format("%.2f", totalIncome));
        binding.tvTotalExpense.setText("₹" + String.format("%.2f", totalExpense));
        binding.tvBalance.setText("₹" + String.format("%.2f", balance));
        
        // Color code balance
        if (balance >= 0) {
            binding.tvBalance.setTextColor(getColor(android.R.color.holo_green_dark));
        } else {
            binding.tvBalance.setTextColor(getColor(android.R.color.holo_red_dark));
        }
    }
    
    private void showDefaultDashboard() {
        binding.tvTotalIncome.setText("₹0.00");
        binding.tvTotalExpense.setText("₹0.00");
        binding.tvBalance.setText("₹0.00");
    }
}
