package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

public class PromotionDetailResponse {

    @SerializedName("data")
    private Promotion data;

    public Promotion getData() {
        return data;
    }
}
