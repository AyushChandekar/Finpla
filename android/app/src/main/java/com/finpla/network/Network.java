package com.finpla.network;

import com.finpla.utils.Constants;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

public class Network {
    private static Retrofit backendRetrofit;
    private static Retrofit aiRetrofit;
    private static ApiService backendApi;
    private static ApiService aiApi;

    private static OkHttpClient createClient(boolean withLogging) {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS);
        
        if (withLogging) {
            HttpLoggingInterceptor log = new HttpLoggingInterceptor();
            log.setLevel(HttpLoggingInterceptor.Level.BODY);
            builder.addInterceptor(log);
        }
        
        return builder.build();
    }

    public static ApiService backend() {
        if (backendApi == null) {
            backendRetrofit = new Retrofit.Builder()
                    .baseUrl(Constants.BASE_URL_API)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(createClient(true))
                    .build();
            backendApi = backendRetrofit.create(ApiService.class);
        }
        return backendApi;
    }

    public static ApiService ai() {
        if (aiApi == null) {
            aiRetrofit = new Retrofit.Builder()
                    .baseUrl(Constants.BASE_URL_AI)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(createClient(true))
                    .build();
            aiApi = aiRetrofit.create(ApiService.class);
        }
        return aiApi;
    }
}
