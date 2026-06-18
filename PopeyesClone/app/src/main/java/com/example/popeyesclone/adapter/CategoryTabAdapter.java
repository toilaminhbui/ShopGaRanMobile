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
import com.example.popeyesclone.model.Category;
import com.example.popeyesclone.network.RetrofitClient;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class CategoryTabAdapter extends RecyclerView.Adapter<CategoryTabAdapter.CategoryTabViewHolder> {

    private final List<Category> categories = new ArrayList<>();
    private final OnCategoryClickListener listener;
    private int selectedPosition;

    public CategoryTabAdapter(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryTabViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_tab, parent, false);
        return new CategoryTabViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryTabViewHolder holder, int position) {
        Category category = categories.get(position);
        boolean isSelected = position == selectedPosition;

        holder.nameTextView.setText(category.getName());
        holder.nameTextView.setTextColor(holder.itemView.getResources().getColor(
                isSelected ? R.color.popeyes_orange : R.color.text_primary
        ));
        holder.iconFrame.setStrokeWidth(isSelected ? 3 : 0);

        if (position == 0) {
            holder.iconImageView.setImageResource(R.drawable.ic_restaurant_menu);
        } else {
            Glide.with(holder.iconImageView)
                    .load(RetrofitClient.getImageUrl(category.getImage()))
                    .placeholder(R.drawable.ic_restaurant_menu)
                    .error(R.drawable.ic_restaurant_menu)
                    .centerInside()
                    .into(holder.iconImageView);
        }

        int orangeColor = holder.itemView.getResources().getColor(R.color.popeyes_orange);
        int blackColor = holder.itemView.getResources().getColor(R.color.text_primary);
        holder.iconImageView.setColorFilter(isSelected ? orangeColor : blackColor);

        holder.itemView.setOnClickListener(v -> {
            int newPosition = holder.getBindingAdapterPosition();
            if (newPosition == RecyclerView.NO_POSITION) {
                return;
            }
            int oldPosition = selectedPosition;
            selectedPosition = newPosition;
            if (oldPosition != RecyclerView.NO_POSITION) {
                notifyItemChanged(oldPosition);
            }
            notifyItemChanged(selectedPosition);
            listener.onCategoryClick(categories.get(selectedPosition), selectedPosition);
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    public void submitList(List<Category> newCategories) {
        categories.clear();
        categories.add(Category.allCategory());
        if (newCategories != null) {
            categories.addAll(newCategories);
        }
        selectedPosition = 0;
        notifyDataSetChanged();
    }

    public int setSelectedCategory(String slug) {
        if (slug == null) return -1;
        int targetPos = -1;
        for (int i = 0; i < categories.size(); i++) {
            if (slug.equals(categories.get(i).getSlug())) {
                targetPos = i;
                break;
            }
        }
        if (targetPos != -1 && targetPos != selectedPosition) {
            int oldPos = selectedPosition;
            selectedPosition = targetPos;
            if (oldPos != RecyclerView.NO_POSITION) {
                notifyItemChanged(oldPos);
            }
            notifyItemChanged(selectedPosition);
        }
        return targetPos;
    }

    static class CategoryTabViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView iconFrame;
        private final ImageView iconImageView;
        private final TextView nameTextView;

        CategoryTabViewHolder(@NonNull View itemView) {
            super(itemView);
            iconFrame = itemView.findViewById(R.id.category_icon_frame);
            iconImageView = itemView.findViewById(R.id.category_icon);
            nameTextView = itemView.findViewById(R.id.category_name);
        }
    }

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category, int position);
    }
}
