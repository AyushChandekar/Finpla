package com.finpla.network;

import com.finpla.model.CategorizeReq;
import com.finpla.model.CategorizeRes;
import com.finpla.model.ChatRequest;
import com.finpla.model.ChatResponse;
import com.finpla.model.HealthRes;
import com.finpla.model.CreateTransactionReq;
import com.finpla.model.PredictRequest;
import com.finpla.model.PredictResponse;
import com.finpla.model.TransactionDto;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Header;
import java.util.List;

public interface ApiService {
    // Backend API endpoints
    @GET("api/v1/health")
    Call<HealthRes> health();

    @GET("api/v1/transactions")
    Call<List<TransactionDto>> listTransactions(@Header("X-User-Email") String email);

    @POST("api/v1/transactions")
    Call<TransactionDto> createTransaction(@Header("X-User-Email") String email, @Body CreateTransactionReq req);
    
    @DELETE("api/v1/transactions")
    Call<Void> deleteAllTransactions(@Header("X-User-Email") String email);
    
    // AI microservice endpoints
    @GET("ai/v1/health")
    Call<HealthRes> aiHealth();
    
    @POST("ai/v1/categorize")
    Call<CategorizeRes> categorize(@Body CategorizeReq req);
    
    @POST("ai/v1/chat")
    Call<ChatResponse> chat(@Body ChatRequest req);
    
    @POST("ai/v1/predict")
    Call<PredictResponse> predict(@Body PredictRequest req);
}
