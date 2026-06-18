package com.example.popeyesclone.voucher;

import com.google.gson.annotations.SerializedName;

public class Coupon {
    @SerializedName("id")
    private int id;

    @SerializedName("code")
    private String code;

    @SerializedName("description")
    private String description;

    @SerializedName("discount_type")
    private String discountType;

    @SerializedName("discount_value")
    private String discountValue;

    @SerializedName("min_order_value")
    private String minOrderValue;

    @SerializedName("max_discount_amount")
    private String maxDiscountAmount;

    @SerializedName("start_date")
    private String startDate;

    @SerializedName("end_date")
    private String endDate;

    @SerializedName("usage_limit")
    private int usageLimit;

    @SerializedName("usage_count")
    private int usageCount;

    @SerializedName("is_active")
    private int isActive;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    public int getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public String getDiscountType() {
        return discountType;
    }

    public String getDiscountValue() {
        return discountValue;
    }

    public String getMinOrderValue() {
        return minOrderValue;
    }

    public String getMaxDiscountAmount() {
        return maxDiscountAmount;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public int getUsageLimit() {
        return usageLimit;
    }

    public int getUsageCount() {
        return usageCount;
    }

    public int getIsActive() {
        return isActive;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
