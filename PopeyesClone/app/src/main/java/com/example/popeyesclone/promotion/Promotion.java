package com.example.popeyesclone.promotion;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

import com.example.popeyesclone.menu.Product;
public class Promotion {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("slug")
    private String slug;

    @SerializedName("image")
    private String image;

    @SerializedName("description")
    private String description;

    @SerializedName("start_date")
    private String startDate;

    @SerializedName("end_date")
    private String endDate;

    @SerializedName("valid_days")
    private String validDays;

    @SerializedName("is_active")
    private int isActive;

    @SerializedName("products")
    private List<Product> products = new ArrayList<>();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public String getImage() {
        return image;
    }

    public String getDescription() {
        return description;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getValidDays() {
        return validDays;
    }

    public boolean isActive() {
        return isActive == 1;
    }

    public List<Product> getProducts() {
        if (products == null) {
            products = new ArrayList<>();
        }
        return products;
    }
}
