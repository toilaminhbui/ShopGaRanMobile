package com.example.popeyesclone.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.popeyesclone.R;
import com.example.popeyesclone.model.Product;
import com.example.popeyesclone.network.RetrofitClient;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MenuProductAdapter extends RecyclerView.Adapter<MenuProductAdapter.MenuProductViewHolder> {

    private final List<Product> products = new ArrayList<>();
    private final NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
    private final OnProductClickListener listener;

    public MenuProductAdapter(List<Product> products, OnProductClickListener listener) {
        if (products != null) {
            this.products.addAll(products);
        }
        this.listener = listener;
    }

    @NonNull
    @Override
    public MenuProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_menu_product, parent, false);
        return new MenuProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.nameTextView.setText(product.getName());
        holder.priceTextView.setText(formatPrice(product.getPrice()));

        Glide.with(holder.productImageView)
                .load(RetrofitClient.getImageUrl(product.getImage()))
                .placeholder(R.drawable.ic_product_placeholder)
                .error(R.drawable.ic_product_placeholder)
                .centerCrop()
                .into(holder.productImageView);

        holder.itemView.setOnClickListener(v -> listener.onProductClick(product));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    private String formatPrice(long price) {
        return currencyFormat.format(price) + " đ";
    }

    static class MenuProductViewHolder extends RecyclerView.ViewHolder {
        private final ImageView productImageView;
        private final TextView nameTextView;
        private final TextView priceTextView;

        MenuProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productImageView = itemView.findViewById(R.id.menu_product_image);
            nameTextView = itemView.findViewById(R.id.menu_product_name);
            priceTextView = itemView.findViewById(R.id.menu_product_price);
        }
    }

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }
}
