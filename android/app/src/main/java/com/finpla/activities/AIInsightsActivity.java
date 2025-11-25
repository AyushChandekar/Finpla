package com.finpla.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.finpla.databinding.ActivityAiInsightsBinding;
import com.finpla.model.ChatRequest;
import com.finpla.model.ChatResponse;
import com.finpla.model.PredictRequest;
import com.finpla.model.PredictResponse;
import com.finpla.model.TransactionDto;
import com.finpla.network.Network;
import com.finpla.utils.Constants;
import com.finpla.utils.NetworkUtils;
import com.finpla.utils.PrefsManager;
import com.finpla.utils.ValidationUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AIInsightsActivity extends AppCompatActivity {
    private ActivityAiInsightsBinding binding;
    private PrefsManager prefsManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAiInsightsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        prefsManager = PrefsManager.getInstance(this);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("AI Insights");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        binding.btnGetAdvice.setOnClickListener(v -> getSpendingAdvice());
        binding.btnPredictSpending.setOnClickListener(v -> predictSpending());
        binding.btnCustomQuery.setOnClickListener(v -> customQuery());
    }
    
    private void getSpendingAdvice() {
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, NetworkUtils.getNetworkErrorMessage(), Toast.LENGTH_SHORT).show();
            return;
        }
        
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvResults.setText("Analyzing your spending patterns...");
        
        String userEmail = prefsManager.getUserEmail();
        
        // First, fetch transactions to analyze spending
        Network.backend().listTransactions(userEmail).enqueue(new Callback<List<TransactionDto>>() {
            @Override
            public void onResponse(Call<List<TransactionDto>> call, Response<List<TransactionDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    analyzeAndGetAdvice(response.body());
                } else {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(AIInsightsActivity.this, 
                            "Failed to load transactions", Toast.LENGTH_SHORT).show();
                    binding.tvResults.setText("Unable to analyze spending. Please add some transactions first.");
                }
            }
            
            @Override
            public void onFailure(Call<List<TransactionDto>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(AIInsightsActivity.this, 
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                binding.tvResults.setText("Error loading transaction data.");
            }
        });
    }
    
    private void analyzeAndGetAdvice(List<TransactionDto> transactions) {
        if (transactions.isEmpty()) {
            binding.progressBar.setVisibility(View.GONE);
            binding.tvResults.setText("No transactions found. Add some transactions to get personalized spending advice.");
            return;
        }
        
        // Calculate spending by category
        double totalExpense = 0;
        double totalIncome = 0;
        java.util.Map<String, Double> categorySpending = new java.util.HashMap<>();
        
        for (TransactionDto txn : transactions) {
            if (Constants.TYPE_EXPENSE.equals(txn.type)) {
                totalExpense += Math.abs(txn.amount);
                String category = txn.category != null ? txn.category : "OTHER";
                categorySpending.put(category, categorySpending.getOrDefault(category, 0.0) + Math.abs(txn.amount));
            } else if (Constants.TYPE_INCOME.equals(txn.type)) {
                totalIncome += Math.abs(txn.amount);
            }
        }
        
        // Find top spending category
        String topCategory = "FOOD";
        double topAmount = 0;
        for (java.util.Map.Entry<String, Double> entry : categorySpending.entrySet()) {
            if (entry.getValue() > topAmount) {
                topAmount = entry.getValue();
                topCategory = entry.getKey();
            }
        }
        
        // Build context for AI
        String context = String.format(
            "User has %d transactions. Total income: ₹%.2f, Total expenses: ₹%.2f. " +
            "Top spending category: %s (₹%.2f). Balance: ₹%.2f.",
            transactions.size(), totalIncome, totalExpense, topCategory, topAmount, (totalIncome - totalExpense)
        );
        
        String prompt = String.format(
            "Based on my spending data: I spend most on %s (₹%.2f). " +
            "My total expenses are ₹%.2f and income is ₹%.2f. " +
            "Give me 3-4 practical tips to reduce my expenses and improve my financial health.",
            topCategory, topAmount, totalExpense, totalIncome
        );
        
        ChatRequest request = new ChatRequest(prompt, context);
        
        Network.ai().chat(request).enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                binding.progressBar.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null) {
                    String advice = formatAIResponse("💡 Spending Advice Based on Your Data", response.body().response);
                    binding.tvResults.setText(advice);
                } else {
                    Toast.makeText(AIInsightsActivity.this, 
                            "Failed to get advice: HTTP " + response.code(), 
                            Toast.LENGTH_SHORT).show();
                    binding.tvResults.setText("Failed to get advice. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<ChatResponse> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(AIInsightsActivity.this, 
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                binding.tvResults.setText("Error connecting to AI service.");
            }
        });
    }
    
    private void predictSpending() {
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, NetworkUtils.getNetworkErrorMessage(), Toast.LENGTH_SHORT).show();
            return;
        }
        
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvResults.setText("Analyzing spending patterns...");
        
        String userEmail = prefsManager.getUserEmail();
        
        // First, fetch transactions to build history
        Network.backend().listTransactions(userEmail).enqueue(new Callback<List<TransactionDto>>() {
            @Override
            public void onResponse(Call<List<TransactionDto>> call, Response<List<TransactionDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Double> history = new ArrayList<>();
                    
                    // Get last 6 months of expenses grouped by month
                    for (int i = 5; i >= 0; i--) {
                        String month = LocalDate.now().minusMonths(i).format(DateTimeFormatter.ofPattern("yyyy-MM"));
                        double monthExpenses = 0;
                        
                        for (TransactionDto txn : response.body()) {
                            if (txn.date != null && txn.date.startsWith(month) && 
                                Constants.TYPE_EXPENSE.equals(txn.type)) {
                                monthExpenses += Math.abs(txn.amount);
                            }
                        }
                        history.add(monthExpenses);
                    }
                    
                    // Check if we have enough data
                    boolean hasData = history.stream().anyMatch(v -> v > 0);
                    if (!hasData) {
                        binding.progressBar.setVisibility(View.GONE);
                        binding.tvResults.setText(
                            "📊 No Historical Data\n\n" +
                            "You need at least 2-3 months of transaction data to predict future spending.\n\n" +
                            "Keep adding your transactions regularly, and come back in a few weeks to see predictions!"
                        );
                        return;
                    }
                    
                    // Now call predict endpoint
                    PredictRequest predictRequest = new PredictRequest(history, 3);
                    Network.ai().predict(predictRequest).enqueue(new Callback<PredictResponse>() {
                        @Override
                        public void onResponse(Call<PredictResponse> call, Response<PredictResponse> response) {
                            binding.progressBar.setVisibility(View.GONE);
                            
                            if (response.isSuccessful() && response.body() != null) {
                                StringBuilder result = new StringBuilder();
                                result.append("📊 Spending Predictions\n");
                                result.append("\u2500".repeat(40)).append("\n\n");
                                
                                result.append("📅 Historical Data (Last 6 Months)\n\n");
                                for (int i = 0; i < history.size(); i++) {
                                    if (history.get(i) > 0) {
                                        result.append(String.format("  • Month %d: ₹%.2f\n", i + 1, history.get(i)));
                                    }
                                }
                                
                                List<Double> predictions = response.body().predictions;
                                result.append("\n🔮 Predicted Spending (Next 3 Months)\n\n");
                                for (int i = 0; i < predictions.size(); i++) {
                                    result.append(String.format("  • Month %d: ₹%.2f\n", i + 1, predictions.get(i)));
                                }
                                
                                // Calculate average and insights
                                double avgHistorical = history.stream().mapToDouble(Double::doubleValue).average().orElse(0);
                                double avgPredicted = predictions.stream().mapToDouble(Double::doubleValue).average().orElse(0);
                                double change = ((avgPredicted - avgHistorical) / avgHistorical) * 100;
                                
                                result.append("\n\u2500".repeat(40)).append("\n");
                                result.append("\n📊 Analysis\n\n");
                                result.append(String.format("  • Average (Historical): ₹%.2f\n", avgHistorical));
                                result.append(String.format("  • Average (Predicted): ₹%.2f\n", avgPredicted));
                                
                                if (change > 5) {
                                    result.append(String.format("\n  ⚠️ Spending may increase by %.1f%%\n", change));
                                    result.append("  Consider setting a budget to control expenses.");
                                } else if (change < -5) {
                                    result.append(String.format("\n  ✅ Spending may decrease by %.1f%%\n", Math.abs(change)));
                                    result.append("  Great job on reducing expenses!");
                                } else {
                                    result.append("\n  ℹ️ Spending is expected to remain stable.");
                                }
                                
                                result.append("\n\n🧠 Method: ").append(response.body().method);
                                binding.tvResults.setText(result.toString());
                            } else {
                                Toast.makeText(AIInsightsActivity.this, 
                                        "Prediction failed: HTTP " + response.code(), 
                                        Toast.LENGTH_SHORT).show();
                                binding.tvResults.setText("Failed to generate predictions.");
                            }
                        }
                        
                        @Override
                        public void onFailure(Call<PredictResponse> call, Throwable t) {
                            binding.progressBar.setVisibility(View.GONE);
                            Toast.makeText(AIInsightsActivity.this, 
                                    "Prediction error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            binding.tvResults.setText("Error generating predictions.");
                        }
                    });
                } else {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(AIInsightsActivity.this, 
                            "Failed to load transaction history", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<List<TransactionDto>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(AIInsightsActivity.this, 
                        "Error loading transactions: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void customQuery() {
        String query = binding.etCustomQuery.getText().toString().trim();
        
        if (!ValidationUtils.isNotEmpty(query)) {
            Toast.makeText(this, "Please enter a question", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, NetworkUtils.getNetworkErrorMessage(), Toast.LENGTH_SHORT).show();
            return;
        }
        
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvResults.setText("Processing your question...");
        
        ChatRequest request = new ChatRequest(query, "User is asking about personal finance management.");
        
        Network.ai().chat(request).enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                binding.progressBar.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null) {
                    String answer = formatAIResponse("💬 AI Response", response.body().response);
                    binding.tvResults.setText(answer);
                } else {
                    Toast.makeText(AIInsightsActivity.this, 
                            "Failed to process question: HTTP " + response.code(), 
                            Toast.LENGTH_SHORT).show();
                    binding.tvResults.setText("Failed to get response.");
                }
            }
            
            @Override
            public void onFailure(Call<ChatResponse> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(AIInsightsActivity.this, 
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                binding.tvResults.setText("Error connecting to AI service.");
            }
        });
    }
    
    private String formatAIResponse(String title, String response) {
        if (response == null || response.isEmpty()) {
            return "No response received.";
        }
        
        StringBuilder formatted = new StringBuilder();
        formatted.append(title).append("\n");
        formatted.append("─".repeat(40)).append("\n\n");
        
        // Split by double newline for paragraphs
        String[] paragraphs = response.split("\\n\\n");
        
        for (String para : paragraphs) {
            // Split by single newline for lines within paragraph
            String[] lines = para.split("\\n");
            
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                // Format numbered lists
                if (line.matches("^\\d+[\\.\\)].*")) {
                    formatted.append("\n  ").append(line).append("\n");
                }
                // Format bullet points
                else if (line.startsWith("-") || line.startsWith("*") || line.startsWith("•")) {
                    formatted.append("  • ").append(line.substring(1).trim()).append("\n");
                }
                // Format headers (lines ending with :)
                else if (line.endsWith(":")) {
                    formatted.append("\n📌 ").append(line).append("\n");
                }
                // Regular text
                else {
                    formatted.append(line).append("\n");
                }
            }
            formatted.append("\n");
        }
        
        return formatted.toString().trim();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
