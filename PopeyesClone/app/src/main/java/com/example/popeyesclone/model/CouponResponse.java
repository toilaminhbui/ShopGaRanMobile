package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

public class CouponResponse {

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private CouponData data;

    public String getMessage() {
        return message;
    }

    public CouponData getData() {
        return data;
    }

    public long getDiscount() {
        if (data != null) {
            return data.getCalculatedDiscount();
        }
        return 0;
    }

    public static class CouponData {
        @SerializedName("id")
        private int id;

        @SerializedName("code")
        private String code;

        @SerializedName("discount_type")
        private String discountType;

        @SerializedName("discount_value")
        private String discountValue;

        @SerializedName("calculated_discount")
        private long calculatedDiscount;

        public int getId() {
            return id;
        }

        public String getCode() {
            return code;
        }

        public String getDiscountType() {
            return discountType;
        }

        public String getDiscountValue() {
            return discountValue;
        }

        public long getCalculatedDiscount() {
            return calculatedDiscount;
        }
    }
}
