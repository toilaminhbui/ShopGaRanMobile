package com.example.popeyesclone.profile;

import com.google.gson.annotations.SerializedName;

public class ProfileResponse {

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private User data;

    public String getMessage() {
        return message;
    }

    public User getData() {
        return data;
    }
}
