package com.example.popeyesclone.core.network;

import androidx.annotation.NonNull;

import com.example.popeyesclone.core.session.UserSession;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONObject;

public class AuthInterceptor implements Interceptor {

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request originalRequest = chain.request();
        String accessToken = UserSession.getInstance().getAccessToken();
        
        Request requestToSend = originalRequest;
        if (accessToken != null && !accessToken.trim().isEmpty()) {
            requestToSend = originalRequest.newBuilder()
                    .header("Authorization", "Bearer " + accessToken)
                    .build();
        }

        Response response = chain.proceed(requestToSend);

        // If request fails due to authentication (401 or 403), attempt token refresh
        if ((response.code() == 401 || response.code() == 403) && accessToken != null) {
            synchronized (this) {
                // Check if another concurrent request already refreshed the token
                String currentToken = UserSession.getInstance().getAccessToken();
                if (currentToken != null && !currentToken.equals(accessToken)) {
                    response.close();
                    Request retryRequest = originalRequest.newBuilder()
                            .header("Authorization", "Bearer " + currentToken)
                            .build();
                    return chain.proceed(retryRequest);
                }

                // Retrieve saved refresh token
                String refreshToken = UserSession.getInstance().getRefreshToken();
                if (refreshToken != null && !refreshToken.trim().isEmpty()) {
                    String refreshResponseStr = performTokenRefresh(refreshToken);
                    if (refreshResponseStr != null) {
                        try {
                            JSONObject json = new JSONObject(refreshResponseStr);
                            String newAccessToken = null;
                            String newRefreshToken = null;

                            // Handle various wrapped formats gracefully
                            if (json.has("data")) {
                                JSONObject dataJson = json.getJSONObject("data");
                                if (dataJson.has("tokens")) {
                                    JSONObject tokensJson = dataJson.getJSONObject("tokens");
                                    newAccessToken = tokensJson.optString("accessToken", null);
                                    newRefreshToken = tokensJson.optString("refreshToken", null);
                                } else {
                                    newAccessToken = dataJson.optString("accessToken", null);
                                    newRefreshToken = dataJson.optString("refreshToken", null);
                                }
                            }

                            if (newAccessToken == null) {
                                newAccessToken = json.optString("accessToken", null);
                            }
                            if (newRefreshToken == null) {
                                newRefreshToken = json.optString("refreshToken", null);
                            }

                            if (newAccessToken != null && !newAccessToken.trim().isEmpty()) {
                                // Save refreshed tokens
                                UserSession.getInstance().saveLogin(
                                        UserSession.getInstance().getAppContext(),
                                        null,
                                        newAccessToken,
                                        newRefreshToken != null ? newRefreshToken : refreshToken
                                );

                                // Close the old response
                                response.close();

                                // Retry original request with new token
                                Request retryRequest = originalRequest.newBuilder()
                                        .header("Authorization", "Bearer " + newAccessToken)
                                        .build();
                                return chain.proceed(retryRequest);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }

        return response;
    }

    private String performTokenRefresh(String refreshToken) {
        try {
            OkHttpClient client = new OkHttpClient();
            MediaType mediaType = MediaType.parse("application/json; charset=utf-8");
            String jsonBody = "{\"refreshToken\":\"" + refreshToken + "\"}";
            RequestBody body = RequestBody.create(mediaType, jsonBody);

            Request refreshRequest = new Request.Builder()
                    .url(RetrofitClient.BASE_URL + "api/auth/refresh-token")
                    .post(body)
                    .build();

            try (Response refreshResponse = client.newCall(refreshRequest).execute()) {
                if (refreshResponse.isSuccessful() && refreshResponse.body() != null) {
                    return refreshResponse.body().string();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
