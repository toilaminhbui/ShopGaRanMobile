package com.example.popeyesclone.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popeyesclone.R;
import com.example.popeyesclone.model.OrderDetailResponse;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder> {

    private final List<OrderDetailResponse> orders = new ArrayList<>();
    private final NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
    private final OnOrderClickListener listener;

    public OrderHistoryAdapter(OnOrderClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_history, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderDetailResponse order = orders.get(position);

        // Render status
        String status = order.getStatus();
        String statusText;
        int statusColor;
        if ("pending".equalsIgnoreCase(status)) {
            statusText = "Đang xử lý";
            statusColor = Color.parseColor("#F97316"); // Orange
        } else if ("processing".equalsIgnoreCase(status)) {
            statusText = "Đang chuẩn bị";
            statusColor = Color.parseColor("#3B82F6"); // Blue
        } else if ("completed".equalsIgnoreCase(status)) {
            statusText = "Đã giao";
            statusColor = Color.parseColor("#10B981"); // Green
        } else if ("cancelled".equalsIgnoreCase(status)) {
            statusText = "Đã hủy";
            statusColor = Color.parseColor("#6B7280"); // Gray
        } else {
            statusText = status;
            statusColor = Color.parseColor("#9CA3AF");
        }

        holder.statusBadge.setText(statusText);
        holder.statusBadge.setBackgroundTintList(ColorStateList.valueOf(statusColor));

        // Render order ID (Limit ID display if too long, or show full)
        String orderId = order.getId();
        if (orderId != null && orderId.length() > 14) {
            holder.orderIdText.setText("Đơn #" + orderId.substring(0, 11) + "...");
        } else {
            holder.orderIdText.setText("Đơn #" + orderId);
        }

        // Render date
        holder.dateText.setText(formatIsoDate(order.getCreatedAt()));

        // Render payment method
        String payment = order.getPaymentMethod();
        String paymentText = "Thanh toán: ";
        if ("qrcode".equalsIgnoreCase(payment)) {
            paymentText += "QR Code";
        } else if ("cod".equalsIgnoreCase(payment)) {
            paymentText += "Tiền mặt";
        } else if ("banking".equalsIgnoreCase(payment)) {
            paymentText += "Chuyển khoản";
        } else {
            paymentText += payment;
        }
        holder.paymentMethodText.setText(paymentText);

        // Render total price
        holder.totalPriceText.setText(currencyFormat.format(order.getTotalAsLong()) + " đ");

        // Action details
        holder.detailButton.setOnClickListener(v -> listener.onOrderClick(order));
        holder.itemView.setOnClickListener(v -> listener.onOrderClick(order));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public void submitList(List<OrderDetailResponse> newOrders) {
        orders.clear();
        if (newOrders != null) {
            orders.addAll(newOrders);
        }
        notifyDataSetChanged();
    }

    private String formatIsoDate(String isoString) {
        if (isoString == null || isoString.trim().isEmpty()) {
            return "";
        }
        try {
            // "2026-06-17T08:58:50.000Z" -> "17/06/2026 15:58"
            // We can split or parse
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
            // Fallback just in case SSS is missing
            inputFormat.setLenient(true);
            Date date = inputFormat.parse(isoString);
            if (date == null) {
                SimpleDateFormat altInput = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                date = altInput.parse(isoString);
            }
            if (date != null) {
                // Adjust to local timezone (approx or system default)
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                return outputFormat.format(date);
            }
        } catch (Exception e) {
            // Parse fallback: just extract date and time substrings
            try {
                if (isoString.length() >= 16) {
                    String datePart = isoString.substring(0, 10); // yyyy-MM-dd
                    String timePart = isoString.substring(11, 16); // HH:mm
                    String[] parts = datePart.split("-");
                    if (parts.length == 3) {
                        return parts[2] + "/" + parts[1] + "/" + parts[0] + " " + timePart;
                    }
                }
            } catch (Exception ignored) {}
        }
        return isoString;
    }

    public interface OnOrderClickListener {
        void onOrderClick(OrderDetailResponse order);
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        private final TextView statusBadge;
        private final TextView dateText;
        private final TextView orderIdText;
        private final TextView paymentMethodText;
        private final TextView totalPriceText;
        private final View detailButton;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            statusBadge = itemView.findViewById(R.id.item_order_status_badge);
            dateText = itemView.findViewById(R.id.item_order_date);
            orderIdText = itemView.findViewById(R.id.item_order_id);
            paymentMethodText = itemView.findViewById(R.id.item_order_payment_method);
            totalPriceText = itemView.findViewById(R.id.item_order_total_price);
            detailButton = itemView.findViewById(R.id.item_order_detail_button);
        }
    }
}
