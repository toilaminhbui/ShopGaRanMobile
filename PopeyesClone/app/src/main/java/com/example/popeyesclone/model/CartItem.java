package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

public class CartItem {

    @SerializedName("id")
    private String id;

    @SerializedName("cartId")
    private String cartId;

    @SerializedName("title")
    private String title;

    @SerializedName("image")
    private String image;

    @SerializedName("price")
    private double price;

    @SerializedName("unitPrice")
    private double unitPrice;

    @SerializedName("quantity")
    private int quantity;

    @SerializedName("selectedOptions")
    private com.google.gson.JsonElement selectedOptions;

    public CartItem(String id, String title, String image, long price, String cartId,
                    com.google.gson.JsonElement selectedOptions, int quantity, long unitPrice) {
        this.id = id;
        this.title = title;
        this.image = image;
        this.price = price;
        this.cartId = cartId;
        this.selectedOptions = selectedOptions;
        this.quantity = Math.max(1, quantity);
        this.unitPrice = unitPrice;
    }

    public String getId() {
        return id;
    }

    public String getCartId() {
        return cartId;
    }

    public String getTitle() {
        return title;
    }

    public String getImage() {
        return image;
    }

    public long getPrice() {
        return Math.round(price);
    }

    public long getUnitPrice() {
        return Math.round(unitPrice > 0 ? unitPrice : price);
    }

    public int getQuantity() {
        return quantity;
    }

    public String getSelectedOptions() {
        if (selectedOptions == null || selectedOptions.isJsonNull()) {
            return "";
        }
        if (selectedOptions.isJsonPrimitive()) {
            return selectedOptions.getAsString();
        }
        if (selectedOptions.isJsonObject()) {
            com.google.gson.JsonObject obj = selectedOptions.getAsJsonObject();
            StringBuilder sb = new StringBuilder();
            for (java.util.Map.Entry<String, com.google.gson.JsonElement> entry : obj.entrySet()) {
                if (sb.length() > 0) {
                    sb.append("\n");
                }
                sb.append(entry.getKey()).append(": ").append(entry.getValue().getAsString());
            }
            return sb.toString();
        }
        return "";
    }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(1, quantity);
    }

    public long getLineTotal() {
        return getUnitPrice() * quantity;
    }
}
