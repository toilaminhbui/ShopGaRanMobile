package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

public class ProductDetailResponse {

    @SerializedName("data")
    private ProductDetail data;

    public ProductDetail getData() {
        return data;
    }
}
