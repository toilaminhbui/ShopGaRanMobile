package com.example.popeyesclone.home;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class BannerResponse {

    @SerializedName("data")
    private List<Banner> data;

    public List<Banner> getData() {
        return data;
    }
}
