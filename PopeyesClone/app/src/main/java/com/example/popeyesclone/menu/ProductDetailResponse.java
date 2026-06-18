package com.example.popeyesclone.menu;

import com.google.gson.annotations.SerializedName;

public class ProductDetailResponse {

    @SerializedName("data")
    private ProductDetail data;

    public ProductDetail getData() {
        return data;
    }
}
