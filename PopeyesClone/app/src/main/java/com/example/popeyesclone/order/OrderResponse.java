package com.example.popeyesclone.order;

import com.google.gson.annotations.SerializedName;

public class OrderResponse {

    @SerializedName("message")
    private String message;

    @SerializedName("order_id")
    private String orderId;

    public String getMessage() {
        return message;
    }

    public String getOrderId() {
        return orderId;
    }
}
