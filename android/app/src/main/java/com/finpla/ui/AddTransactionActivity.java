package com.finpla.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.finpla.databinding.ActivityAddTransactionBinding;
import com.finpla.model.CreateTransactionReq;
import com.finpla.model.TransactionDto;
import com.finpla.network.Network;
import com.finpla.utils.Constants;
import com.finpla.utils.NetworkUtils;
import com.finpla.utils.PrefsManager;
import com.finpla.utils.ValidationUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddTransactionActivity extends AppCompatActivity {
    private ActivityAddTransactionBinding binding;
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern(Constants.DATE_FORMAT);
    private PrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddTransactionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        prefsManager = PrefsManager.getInstance(this);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Add Transaction");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        binding.etDate.setText(LocalDate.now().format(fmt));
        
        // Setup type spinner
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, 
                new String[]{Constants.TYPE_EXPENSE, Constants.TYPE_INCOME});
        binding.spnType.setAdapter(typeAdapter);
        
        // Setup category spinner - default to expense categories
        updateCategorySpinner(Constants.EXPENSE_CATEGORIES);
        
        // Update categories when type changes
        binding.spnType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String type = binding.spnType.getSelectedItem().toString();
                if (Constants.TYPE_EXPENSE.equals(type)) {
                    updateCategorySpinner(Constants.EXPENSE_CATEGORIES);
                } else {
                    updateCategorySpinner(Constants.INCOME_CATEGORIES);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });

        binding.btnSave.setOnClickListener(v -> saveTransaction());
    }
    
    private void updateCategorySpinner(String[] categories) {
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_spinner_dropdown_item, categories);
        binding.spnCategory.setAdapter(categoryAdapter);
    }

    private void saveTransaction() {
        String type = binding.spnType.getSelectedItem().toString();
        String category = binding.spnCategory.getSelectedItem().toString();
        String date = binding.etDate.getText().toString().trim();
        String notes = binding.etText.getText().toString().trim();
        String amountStr = binding.etAmount.getText().toString().trim();
        
        // Validate inputs
        if (!ValidationUtils.isNotEmpty(notes)) {
            Toast.makeText(this, "Please enter transaction description", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (!ValidationUtils.isValidAmount(amountStr)) {
            Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (!ValidationUtils.isValidDate(date)) {
            Toast.makeText(this, "Invalid date format. Use yyyy-MM-dd", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, NetworkUtils.getNetworkErrorMessage(), Toast.LENGTH_SHORT).show();
            return;
        }
        
        double amount = ValidationUtils.parseAmount(amountStr);
        String userEmail = prefsManager.getUserEmail();

        CreateTransactionReq req = new CreateTransactionReq(amount, type, category, date, notes);
        
        binding.btnSave.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);
        
        Network.backend().createTransaction(userEmail, req).enqueue(new Callback<TransactionDto>() {
            @Override
            public void onResponse(Call<TransactionDto> call, Response<TransactionDto> response) {
                binding.btnSave.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(AddTransactionActivity.this, "Transaction saved successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddTransactionActivity.this, "Save failed: HTTP " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<TransactionDto> call, Throwable t) {
                binding.btnSave.setEnabled(true);
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(AddTransactionActivity.this, "Save error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
