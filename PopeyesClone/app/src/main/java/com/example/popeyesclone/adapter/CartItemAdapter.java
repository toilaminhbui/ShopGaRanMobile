package com.example.popeyesclone.adapter;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popeyesclone.R;
import com.example.popeyesclone.model.CartItem;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartItemAdapter extends RecyclerView.Adapter<CartItemAdapter.CartItemViewHolder> {

    private final List<CartItem> items = new ArrayList<>();
    private final NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
    private final CartItemListener listener;

    public CartItemAdapter(CartItemListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartItemViewHolder holder, int position) {
        CartItem item = items.get(position);
        holder.titleTextView.setText(item.getTitle());
        holder.optionsTextView.setText(item.getSelectedOptions());
        holder.quantityTextView.setText(String.valueOf(item.getQuantity()));
        holder.originalPriceTextView.setText(formatPrice(item.getUnitPrice() + 23000));
        holder.originalPriceTextView.setPaintFlags(
                holder.originalPriceTextView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
        );
        holder.currentPriceTextView.setText(formatPrice(item.getLineTotal()));

        holder.decreaseButton.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {
                listener.onQuantityChanged(item, item.getQuantity() - 1);
            }
        });
        holder.increaseButton.setOnClickListener(v ->
                listener.onQuantityChanged(item, item.getQuantity() + 1)
        );
        holder.deleteButton.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void submitList(List<CartItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    private String formatPrice(long price) {
        return currencyFormat.format(price) + "đ";
    }

    static class CartItemViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleTextView;
        private final TextView optionsTextView;
        private final TextView decreaseButton;
        private final TextView quantityTextView;
        private final TextView increaseButton;
        private final TextView originalPriceTextView;
        private final TextView currentPriceTextView;
        private final TextView deleteButton;

        CartItemViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.cart_item_title);
            optionsTextView = itemView.findViewById(R.id.cart_item_options);
            decreaseButton = itemView.findViewById(R.id.cart_item_decrease);
            quantityTextView = itemView.findViewById(R.id.cart_item_quantity);
            increaseButton = itemView.findViewById(R.id.cart_item_increase);
            originalPriceTextView = itemView.findViewById(R.id.cart_item_original_price);
            currentPriceTextView = itemView.findViewById(R.id.cart_item_current_price);
            deleteButton = itemView.findViewById(R.id.cart_item_delete);
        }
    }

    public interface CartItemListener {
        void onQuantityChanged(CartItem item, int quantity);

        void onDelete(CartItem item);
    }
}
