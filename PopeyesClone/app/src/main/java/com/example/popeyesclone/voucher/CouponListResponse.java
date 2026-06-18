package com.example.popeyesclone.voucher;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CouponListResponse {
    @SerializedName("data")
    private List<Coupon> data;

    public List<Coupon> getData() {
        return data;
    }
}
