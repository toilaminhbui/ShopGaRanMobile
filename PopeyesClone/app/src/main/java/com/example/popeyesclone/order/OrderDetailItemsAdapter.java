package com.example.popeyesclone.order;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.popeyesclone.R;
import com.example.popeyesclone.order.OrderDetailResponse.OrderItemDetail;
import com.example.popeyesclone.core.network.RetrofitClient;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderDetailItemsAdapter extends RecyclerView.Adapter<OrderDetailItemsAdapter.ItemViewHolder> {

    private final List<OrderItemDetail> items = new ArrayList<>();
    private final NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_detail_product, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        OrderItemDetail item = items.get(position);

        holder.titleText.setText(item.getProductName());

        // Format options for display
        String options = item.getDisplayOptions();
        if (options.isEmpty()) {
            holder.optionsText.setVisibility(View.GONE);
        } else {
            holder.optionsText.setText(options);
            holder.optionsText.setVisibility(View.VISIBLE);
        }

        // Render quantity & unit price
        holder.priceQtyText.setText(currencyFormat.format(item.getUnitPriceAsLong()) + " đ x " + item.getQuantity());

        // Render line total
        holder.totalPriceText.setText(currencyFormat.format(item.getTotalPriceAsLong()) + " đ");

        // Load image
        Glide.with(holder.imageView.getContext())
                .load(RetrofitClient.getImageUrl(item.getProductImage()))
                .placeholder(R.drawable.ic_product_placeholder)
                .error(R.drawable.ic_product_placeholder)
                .centerCrop()
                .into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void submitList(List<OrderItemDetail> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageView;
        private final TextView titleText;
        private final TextView optionsText;
        private final TextView priceQtyText;
        private final TextView totalPriceText;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.detail_prod_image);
            titleText = itemView.findViewById(R.id.detail_prod_title);
            optionsText = itemView.findViewById(R.id.detail_prod_options);
            priceQtyText = itemView.findViewById(R.id.detail_prod_price_qty);
            totalPriceText = itemView.findViewById(R.id.detail_prod_total_price);
        }
    }
}
