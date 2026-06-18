package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class PromotionResponse {

    @SerializedName("data")
    private List<Promotion> data;

    public List<Promotion> getData() {
        return data;
    }
}
