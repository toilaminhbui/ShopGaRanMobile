package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CartResponse {

    @SerializedName("data")
    private List<CartItem> data;

    public List<CartItem> getData() {
        return data;
    }
}
