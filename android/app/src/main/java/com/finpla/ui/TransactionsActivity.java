package com.finpla.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.finpla.databinding.ActivityTransactionsBinding;
import com.finpla.model.TransactionDto;
import com.finpla.network.Network;
import com.finpla.utils.NetworkUtils;
import com.finpla.utils.PrefsManager;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransactionsActivity extends AppCompatActivity {
    private ActivityTransactionsBinding binding;
    private TxnAdapter adapter;
    private final List<TransactionDto> data = new ArrayList<>();
    private PrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTransactionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        prefsManager = PrefsManager.getInstance(this);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Transactions");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        binding.recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TxnAdapter(data);
        binding.recycler.setAdapter(adapter);

        binding.btnAdd.setOnClickListener(v -> startActivity(new Intent(this, AddTransactionActivity.class)));
        binding.btnClearAll.setOnClickListener(v -> showClearConfirmationDialog());
        binding.swipeRefresh.setOnRefreshListener(this::loadTransactions);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTransactions();
    }

    private void loadTransactions() {
        if (!NetworkUtils.isNetworkAvailable(this)) {
            binding.swipeRefresh.setRefreshing(false);
            Toast.makeText(this, NetworkUtils.getNetworkErrorMessage(), Toast.LENGTH_SHORT).show();
            showEmptyState("No internet connection");
            return;
        }
        
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvEmpty.setVisibility(View.GONE);
        
        String userEmail = prefsManager.getUserEmail();
        
        Network.backend().listTransactions(userEmail).enqueue(new Callback<List<TransactionDto>>() {
            @Override
            public void onResponse(Call<List<TransactionDto>> call, Response<List<TransactionDto>> response) {
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isEmpty()) {
                        showEmptyState("No transactions yet. Add your first transaction!");
                    } else {
                        binding.tvEmpty.setVisibility(View.GONE);
                        adapter.updateData(response.body());
                    }
                } else {
                    Toast.makeText(TransactionsActivity.this, 
                            "Failed to load transactions: HTTP " + response.code(), 
                            Toast.LENGTH_SHORT).show();
                    showEmptyState("Failed to load transactions");
                }
            }
            
            @Override
            public void onFailure(Call<List<TransactionDto>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(TransactionsActivity.this, 
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                showEmptyState("Failed to load transactions");
            }
        });
    }
    
    private void showEmptyState(String message) {
        binding.tvEmpty.setText(message);
        binding.tvEmpty.setVisibility(View.VISIBLE);
    }
    
    private void showClearConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear All Transactions")
                .setMessage("Are you sure you want to delete ALL transactions? This action cannot be undone.")
                .setPositiveButton("Yes, Clear All", (dialog, which) -> clearAllTransactions())
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }
    
    private void clearAllTransactions() {
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, NetworkUtils.getNetworkErrorMessage(), Toast.LENGTH_SHORT).show();
            return;
        }
        
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnClearAll.setEnabled(false);
        
        String userEmail = prefsManager.getUserEmail();
        
        Network.backend().deleteAllTransactions(userEmail).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnClearAll.setEnabled(true);
                
                if (response.isSuccessful()) {
                    Toast.makeText(TransactionsActivity.this, 
                            "All transactions cleared successfully", Toast.LENGTH_SHORT).show();
                    data.clear();
                    adapter.notifyDataSetChanged();
                    showEmptyState("No transactions yet. Add your first transaction!");
                } else {
                    Toast.makeText(TransactionsActivity.this, 
                            "Failed to clear transactions: HTTP " + response.code(), 
                            Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnClearAll.setEnabled(true);
                Toast.makeText(TransactionsActivity.this, 
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
