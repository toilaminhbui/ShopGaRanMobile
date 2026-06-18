package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

public class Banner {

    @SerializedName("id")
    private String id;

    @SerializedName("title")
    private String title;

    @SerializedName("image_mobile")
    private String imageMobile;

    @SerializedName("promotion_slug")
    private String promotionSlug;

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getImageMobile() {
        return imageMobile;
    }

    public String getPromotionSlug() {
        return promotionSlug;
    }
}
