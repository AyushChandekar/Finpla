package com.finpla.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.finpla.databinding.ActivityHealthCheckBinding;
import com.finpla.model.HealthRes;
import com.finpla.network.Network;
import com.finpla.utils.NetworkUtils;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HealthCheckActivity extends AppCompatActivity {
    private ActivityHealthCheckBinding binding;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHealthCheckBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Health Check");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        binding.btnCheckBackend.setOnClickListener(v -> checkBackendHealth());
        binding.btnCheckAi.setOnClickListener(v -> checkAiHealth());
        binding.btnCheckBoth.setOnClickListener(v -> {
            checkBackendHealth();
            checkAiHealth();
        });
    }
    
    private void checkBackendHealth() {
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, NetworkUtils.getNetworkErrorMessage(), Toast.LENGTH_SHORT).show();
            return;
        }
        
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvBackendStatus.setText("Checking backend...");
        
        Network.backend().health().enqueue(new Callback<HealthRes>() {
            @Override
            public void onResponse(Call<HealthRes> call, Response<HealthRes> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    binding.tvBackendStatus.setText("✓ Backend: " + response.body().status);
                    binding.tvBackendStatus.setTextColor(getColor(android.R.color.holo_green_dark));
                } else {
                    binding.tvBackendStatus.setText("✗ Backend failed: HTTP " + response.code());
                    binding.tvBackendStatus.setTextColor(getColor(android.R.color.holo_red_dark));
                    Toast.makeText(HealthCheckActivity.this, "Backend error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<HealthRes> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.tvBackendStatus.setText("✗ Backend error: " + t.getMessage());
                binding.tvBackendStatus.setTextColor(getColor(android.R.color.holo_red_dark));
                Toast.makeText(HealthCheckActivity.this, "Backend connection failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void checkAiHealth() {
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, NetworkUtils.getNetworkErrorMessage(), Toast.LENGTH_SHORT).show();
            return;
        }
        
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvAiStatus.setText("Checking AI service...");
        
        Network.ai().aiHealth().enqueue(new Callback<HealthRes>() {
            @Override
            public void onResponse(Call<HealthRes> call, Response<HealthRes> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    binding.tvAiStatus.setText("✓ AI Service: " + response.body().status);
                    binding.tvAiStatus.setTextColor(getColor(android.R.color.holo_green_dark));
                } else {
                    binding.tvAiStatus.setText("✗ AI Service failed: HTTP " + response.code());
                    binding.tvAiStatus.setTextColor(getColor(android.R.color.holo_red_dark));
                    Toast.makeText(HealthCheckActivity.this, "AI service error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<HealthRes> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.tvAiStatus.setText("✗ AI Service error: " + t.getMessage());
                binding.tvAiStatus.setTextColor(getColor(android.R.color.holo_red_dark));
                Toast.makeText(HealthCheckActivity.this, "AI service connection failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
