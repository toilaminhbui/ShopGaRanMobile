package com.example.popeyesclone.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popeyesclone.R;
import com.example.popeyesclone.model.Store;

import java.util.List;

public class StoreAdapter extends RecyclerView.Adapter<StoreAdapter.StoreViewHolder> {

    private final List<Store> stores;

    public StoreAdapter(List<Store> stores) {
        this.stores = stores;
    }

    @NonNull
    @Override
    public StoreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_store, parent, false);
        return new StoreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StoreViewHolder holder, int position) {
        Store store = stores.get(position);

        // Replace brand prefix "Crispc" with "Popeyes" to match mockup styling
        String storeName = store.getName();
        if (storeName != null) {
            if (storeName.startsWith("Crispc - ")) {
                storeName = storeName.replace("Crispc - ", "Popeyes - ");
            } else if (storeName.startsWith("Crispc -")) {
                storeName = storeName.replace("Crispc -", "Popeyes-");
            } else if (storeName.startsWith("Crispc-")) {
                storeName = storeName.replace("Crispc-", "Popeyes-");
            }
        }
        holder.nameText.setText(storeName);

        holder.addressText.setText(store.getAddress());

        // Format Open/Close times
        String openTime = formatTime(store.getOpenTime());
        String closeTime = formatTime(store.getCloseTime());
        holder.hoursText.setText(openTime + " - " + closeTime);
    }

    private String formatTime(String time) {
        if (time == null || time.trim().isEmpty()) {
            return "00:00:00";
        }
        // If time includes seconds, e.g. "08:00:00", we can keep it or format as HH:mm
        // In the mockup image, it is "10:00:00 - 21:30:00" (with seconds).
        // So keeping as-is is perfect.
        return time;
    }

    @Override
    public int getItemCount() {
        return stores != null ? stores.size() : 0;
    }

    static class StoreViewHolder extends RecyclerView.ViewHolder {
        TextView nameText;
        TextView addressText;
        TextView hoursText;

        public StoreViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.item_store_name);
            addressText = itemView.findViewById(R.id.item_store_address);
            hoursText = itemView.findViewById(R.id.item_store_hours);
        }
    }
}
