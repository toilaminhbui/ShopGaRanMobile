package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;

public class OrderRequest {

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("phone_number")
    private String phoneNumber;

    @SerializedName("address")
    private String address;

    @SerializedName("note")
    private String note;

    @SerializedName("payment_method")
    private String paymentMethod;

    @SerializedName("subtotal")
    private long subtotal;

    @SerializedName("shipping_fee")
    private long shippingFee;

    @SerializedName("discount_amount")
    private long discountAmount;

    @SerializedName("coupon_code")
    private String couponCode;

    @SerializedName("total")
    private long total;

    @SerializedName("items")
    private List<OrderItem> items;

    public OrderRequest(String fullName, String phoneNumber, String address, String note,
                        String paymentMethod, long subtotal, long shippingFee,
                        long discountAmount, String couponCode, long total,
                        List<OrderItem> items) {
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.note = note;
        this.paymentMethod = paymentMethod;
        this.subtotal = subtotal;
        this.shippingFee = shippingFee;
        this.discountAmount = discountAmount;
        this.couponCode = couponCode;
        this.total = total;
        this.items = items;
    }

    public static class OrderItem {
        @SerializedName("id")
        private int id;

        @SerializedName("title")
        private String title;

        @SerializedName("image")
        private String image;

        @SerializedName("unitPrice")
        private long unitPrice;

        @SerializedName("quantity")
        private int quantity;

        @SerializedName("selectedOptions")
        private Map<String, String> selectedOptions;

        public OrderItem(int id, String title, String image, long unitPrice, int quantity, Map<String, String> selectedOptions) {
            this.id = id;
            this.title = title;
            this.image = image;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
            this.selectedOptions = selectedOptions;
        }
    }
}
