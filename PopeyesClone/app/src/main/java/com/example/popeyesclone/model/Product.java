package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

public class Product {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("price")
    private long price;

    @SerializedName("original_price")
    private long originalPrice;

    @SerializedName("image")
    private String image;

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getPrice() {
        return price;
    }

    public long getOriginalPrice() {
        return originalPrice;
    }

    public String getImage() {
        return image;
    }
}
