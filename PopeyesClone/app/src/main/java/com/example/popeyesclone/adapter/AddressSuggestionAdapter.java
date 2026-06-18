package com.example.popeyesclone.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popeyesclone.R;
import com.example.popeyesclone.model.AddressSuggestion;

import java.util.ArrayList;
import java.util.List;

public class AddressSuggestionAdapter extends RecyclerView.Adapter<AddressSuggestionAdapter.AddressViewHolder> {

    private final List<AddressSuggestion> suggestions = new ArrayList<>();
    private final OnAddressClickListener listener;

    public AddressSuggestionAdapter(OnAddressClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public AddressViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_address_suggestion, parent, false);
        return new AddressViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AddressViewHolder holder, int position) {
        AddressSuggestion suggestion = suggestions.get(position);
        holder.addressTextView.setText(suggestion.getDisplayName());
        holder.itemView.setOnClickListener(v -> listener.onAddressClick(suggestion));
    }

    @Override
    public int getItemCount() {
        return suggestions.size();
    }

    public void submitList(List<AddressSuggestion> newSuggestions) {
        suggestions.clear();
        if (newSuggestions != null) {
            suggestions.addAll(newSuggestions);
        }
        notifyDataSetChanged();
    }

    static class AddressViewHolder extends RecyclerView.ViewHolder {
        private final TextView addressTextView;

        AddressViewHolder(@NonNull View itemView) {
            super(itemView);
            addressTextView = itemView.findViewById(R.id.address_suggestion_text);
        }
    }

    public interface OnAddressClickListener {
        void onAddressClick(AddressSuggestion suggestion);
    }
}
