package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

public class RegisterResponse {

    @SerializedName("data")
    private User data;

    public User getData() {
        return data;
    }
}
