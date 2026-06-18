package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

public class CartUpdateRequest {

    @SerializedName("cartId")
    private String cartId;

    @SerializedName("quantity")
    private int quantity;

    public CartUpdateRequest(String cartId, int quantity) {
        this.cartId = cartId;
        this.quantity = quantity;
    }

    public String getCartId() {
        return cartId;
    }

    public int getQuantity() {
        return quantity;
    }
}
