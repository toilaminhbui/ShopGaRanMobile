package com.example.popeyesclone.auth;

import com.google.gson.annotations.SerializedName;

import com.example.popeyesclone.profile.User;
public class RegisterResponse {

    @SerializedName("data")
    private User data;

    public User getData() {
        return data;
    }
}
