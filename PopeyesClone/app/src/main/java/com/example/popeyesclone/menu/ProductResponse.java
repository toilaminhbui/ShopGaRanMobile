package com.example.popeyesclone.menu;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ProductResponse {

    @SerializedName("data")
    private List<Product> data;

    public List<Product> getData() {
        return data;
    }
}
