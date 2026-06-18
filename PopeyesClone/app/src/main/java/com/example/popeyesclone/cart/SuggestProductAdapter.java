package com.example.popeyesclone.cart;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.popeyesclone.R;
import com.example.popeyesclone.menu.Product;
import com.example.popeyesclone.core.network.RetrofitClient;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SuggestProductAdapter extends RecyclerView.Adapter<SuggestProductAdapter.SuggestProductViewHolder> {

    private final List<Product> products = new ArrayList<>();
    private final NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));

    @NonNull
    @Override
    public SuggestProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_suggest_product, parent, false);
        return new SuggestProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SuggestProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.nameTextView.setText(product.getName());
        holder.priceTextView.setText(formatPrice(product.getPrice()));
        Glide.with(holder.imageView)
                .load(RetrofitClient.getImageUrl(product.getImage()))
                .placeholder(R.drawable.ic_product_placeholder)
                .error(R.drawable.ic_product_placeholder)
                .centerCrop()
                .into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public void submitList(List<Product> newProducts) {
        products.clear();
        if (newProducts != null) {
            products.addAll(newProducts);
        }
        notifyDataSetChanged();
    }

    private String formatPrice(long price) {
        return currencyFormat.format(price) + " đ";
    }

    static class SuggestProductViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageView;
        private final TextView nameTextView;
        private final TextView priceTextView;

        SuggestProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.suggest_product_image);
            nameTextView = itemView.findViewById(R.id.suggest_product_name);
            priceTextView = itemView.findViewById(R.id.suggest_product_price);
        }
    }
}
