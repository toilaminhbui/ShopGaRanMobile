package com.example.popeyesclone.store;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class StoreListResponse {
    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private List<Store> data;

    public String getMessage() {
        return message;
    }

    public List<Store> getData() {
        return data;
    }
}
