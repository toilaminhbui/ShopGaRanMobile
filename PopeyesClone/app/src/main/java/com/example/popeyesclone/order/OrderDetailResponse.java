package com.example.popeyesclone.order;

import com.google.gson.annotations.SerializedName;

public class OrderDetailResponse {

    @SerializedName("id")
    private String id;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("phone_number")
    private String phoneNumber;

    @SerializedName("address")
    private String address;

    @SerializedName("note")
    private String note;

    @SerializedName("subtotal")
    private String subtotal;

    @SerializedName("shipping_fee")
    private String shippingFee;

    @SerializedName("discount_amount")
    private String discountAmount;

    @SerializedName("total")
    private String total;

    @SerializedName("payment_method")
    private String paymentMethod;

    @SerializedName("status")
    private String status;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getAddress() {
        return address;
    }

    public String getNote() {
        return note;
    }

    public String getSubtotal() {
        return subtotal;
    }

    public String getShippingFee() {
        return shippingFee;
    }

    public String getDiscountAmount() {
        return discountAmount;
    }

    public String getTotal() {
        return total;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    @SerializedName("items")
    private java.util.List<OrderItemDetail> items;

    public java.util.List<OrderItemDetail> getItems() {
        return items;
    }

    public long getTotalAsLong() {
        try {
            if (total == null) return 0;
            // The value might be like "229000.00", so parse to double first, then round
            double val = Double.parseDouble(total);
            return Math.round(val);
        } catch (Exception e) {
            return 0;
        }
    }

    public static class OrderItemDetail {
        @SerializedName("id")
        private int id;

        @SerializedName("product_id")
        private int productId;

        @SerializedName("product_name")
        private String productName;

        @SerializedName("product_image")
        private String productImage;

        @SerializedName("quantity")
        private int quantity;

        @SerializedName("unit_price")
        private String unitPrice;

        @SerializedName("total_price")
        private String totalPrice;

        @SerializedName("options")
        private String options;

        public int getId() {
            return id;
        }

        public int getProductId() {
            return productId;
        }

        public String getProductName() {
            return productName;
        }

        public String getProductImage() {
            return productImage;
        }

        public int getQuantity() {
            return quantity;
        }

        public String getUnitPrice() {
            return unitPrice;
        }

        public String getTotalPrice() {
            return totalPrice;
        }

        public String getOptions() {
            return options;
        }

        public long getUnitPriceAsLong() {
            try {
                if (unitPrice == null) return 0;
                return Math.round(Double.parseDouble(unitPrice));
            } catch (Exception e) {
                return 0;
            }
        }

        public long getTotalPriceAsLong() {
            try {
                if (totalPrice == null) return 0;
                return Math.round(Double.parseDouble(totalPrice));
            } catch (Exception e) {
                return 0;
            }
        }

        public String getDisplayOptions() {
            if (options == null || options.trim().isEmpty() || "{}".equals(options)) {
                return "";
            }
            try {
                com.google.gson.Gson gson = new com.google.gson.Gson();
                java.lang.reflect.Type type = new com.google.gson.reflect.TypeToken<java.util.Map<String, String>>(){}.getType();
                java.util.Map<String, String> map = gson.fromJson(options, type);
                if (map == null || map.isEmpty()) {
                    return "";
                }
                java.util.List<String> values = new java.util.ArrayList<>(map.values());
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < values.size(); i++) {
                    sb.append(values.get(i));
                    if (i < values.size() - 1) {
                        sb.append(", ");
                    }
                }
                return sb.toString();
            } catch (Exception e) {
                return "";
            }
        }
    }
}
