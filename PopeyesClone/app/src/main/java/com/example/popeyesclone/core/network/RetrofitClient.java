package com.example.popeyesclone.core.network;

import com.google.gson.GsonBuilder;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    public static final String BASE_URL = "http://10.0.2.2:4000/";
    public static final String IMAGE_BASE_URL = "http://10.0.2.2:4000";

    private static Retrofit retrofit;

    private RetrofitClient() {
    }

    public static synchronized Retrofit getClient() {
        if (retrofit == null) {
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(new AuthInterceptor())
                    .build();
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create(new GsonBuilder().serializeNulls().create()))
                    .build();
        }
        return retrofit;
    }

    public static ApiService getApiService() {
        return getClient().create(ApiService.class);
    }

    public static String getImageUrl(String imagePath) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return "";
        }
        if (imagePath.startsWith("http://localhost:4000")) {
            return imagePath.replace("http://localhost:4000", IMAGE_BASE_URL);
        }
        if (imagePath.startsWith("http")) {
            return imagePath;
        }
        if (imagePath.startsWith("/")) {
            return IMAGE_BASE_URL + imagePath;
        }
        return IMAGE_BASE_URL + "/" + imagePath;
    }
}
