package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

public class Option {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("price_adjustment")
    private String priceAdjustment = "0";

    @SerializedName("is_default")
    private int isDefault;

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPriceAdjustment() {
        return priceAdjustment;
    }

    public boolean isDefault() {
        return isDefault == 1;
    }

    public double getPriceAdjustmentValue() {
        try {
            return Double.parseDouble(priceAdjustment);
        } catch (Exception e) {
            return 0;
        }
    }
}
