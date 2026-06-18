package com.example.popeyesclone.model;

public class CouponRequest {

    private final String code;
    private final long cartTotal;

    public CouponRequest(String code, long cartTotal) {
        this.code = code;
        this.cartTotal = cartTotal;
    }
}
