package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

public class RegisterRequest {

    @SerializedName("full_name")
    private final String fullName;

    private final String email;
    private final String phone;
    private final String password;
    private final String gender;
    private final String birthday;

    public RegisterRequest(String fullName, String email, String phone, String password,
                           String gender, String birthday) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.gender = gender;
        this.birthday = birthday;
    }
}
