package com.example.popeyesclone.auth;

import com.google.gson.annotations.SerializedName;

import com.example.popeyesclone.profile.User;
public class LoginResponse {

    @SerializedName("data")
    private Data data;

    public Data getData() {
        return data;
    }

    public static class Data {

        @SerializedName("user")
        private User user;

        @SerializedName("tokens")
        private Tokens tokens;

        public User getUser() {
            return user;
        }

        public Tokens getTokens() {
            return tokens;
        }
    }

    public static class Tokens {

        @SerializedName("accessToken")
        private String accessToken;

        @SerializedName("refreshToken")
        private String refreshToken;

        public String getAccessToken() {
            return accessToken;
        }

        public String getRefreshToken() {
            return refreshToken;
        }
    }
}
