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
import com.example.popeyesclone.model.Promotion;
import com.example.popeyesclone.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

public class PromotionAdapter extends RecyclerView.Adapter<PromotionAdapter.PromotionViewHolder> {

    private final List<Promotion> promotions = new ArrayList<>();
    private final OnPromotionClickListener listener;

    public PromotionAdapter(OnPromotionClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public PromotionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_promotion, parent, false);
        return new PromotionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PromotionViewHolder holder, int position) {
        Promotion promotion = promotions.get(position);
        holder.nameTextView.setText(promotion.getName());
        holder.descriptionTextView.setText(promotion.getDescription());

        String validDays = promotion.getValidDays();
        boolean hasValidDays = validDays != null
                && !validDays.trim().isEmpty()
                && !"All".equalsIgnoreCase(validDays.trim());
        holder.validDaysTextView.setVisibility(hasValidDays ? View.VISIBLE : View.GONE);
        holder.validDaysTextView.setText(hasValidDays ? "☷  " + validDays : "");

        if (promotion.isActive()) {
            holder.actionTextView.setText("Đặt ngay");
            holder.actionTextView.setEnabled(true);
            holder.actionTextView.setBackgroundResource(R.drawable.bg_add_to_cart_button);
            holder.actionTextView.setTextColor(holder.itemView.getResources().getColor(android.R.color.white));
        } else {
            holder.actionTextView.setText("Không khả dụng hôm nay");
            holder.actionTextView.setEnabled(false);
            holder.actionTextView.setBackgroundResource(R.drawable.bg_disabled_pill);
            holder.actionTextView.setTextColor(holder.itemView.getResources().getColor(android.R.color.white));
        }

        Glide.with(holder.imageView)
                .load(RetrofitClient.getImageUrl(promotion.getImage()))
                .placeholder(R.color.banner_placeholder)
                .error(R.color.banner_placeholder)
                .centerCrop()
                .into(holder.imageView);

        holder.itemView.setOnClickListener(v -> listener.onPromotionClick(promotion));
    }

    @Override
    public int getItemCount() {
        return promotions.size();
    }

    public void submitList(List<Promotion> newPromotions) {
        promotions.clear();
        if (newPromotions != null) {
            promotions.addAll(newPromotions);
        }
        notifyDataSetChanged();
    }

    static class PromotionViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageView;
        private final TextView nameTextView;
        private final TextView descriptionTextView;
        private final TextView validDaysTextView;
        private final TextView actionTextView;

        PromotionViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.promotion_image);
            nameTextView = itemView.findViewById(R.id.promotion_name);
            descriptionTextView = itemView.findViewById(R.id.promotion_description);
            validDaysTextView = itemView.findViewById(R.id.promotion_valid_days);
            actionTextView = itemView.findViewById(R.id.promotion_action);
        }
    }

    public interface OnPromotionClickListener {
        void onPromotionClick(Promotion promotion);
    }
}
