package com.example.popeyesclone.order;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class OrderHistoryResponse {

    @SerializedName("data")
    private List<OrderDetailResponse> data;

    public List<OrderDetailResponse> getData() {
        return data;
    }
}
