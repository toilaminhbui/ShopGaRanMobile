package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ProductDetail {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("price")
    private long price;

    @SerializedName("original_price")
    private long originalPrice;

    @SerializedName("image")
    private String image;

    @SerializedName("option_groups")
    private List<OptionGroup> optionGroups;

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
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

    public List<OptionGroup> getOptionGroups() {
        return optionGroups;
    }
}
