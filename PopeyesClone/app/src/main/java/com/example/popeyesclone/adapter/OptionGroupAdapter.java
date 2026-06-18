package com.example.popeyesclone.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popeyesclone.R;
import com.example.popeyesclone.model.Option;
import com.example.popeyesclone.model.OptionGroup;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class OptionGroupAdapter extends RecyclerView.Adapter<OptionGroupAdapter.OptionGroupViewHolder> {

    private final List<OptionGroup> optionGroups = new ArrayList<>();
    private final Map<String, Set<String>> selectedOptionIdsByGroup = new HashMap<>();
    private final NumberFormat numberFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
    private final OnOptionChangedListener listener;

    public OptionGroupAdapter(OnOptionChangedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public OptionGroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_option_group, parent, false);
        return new OptionGroupViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OptionGroupViewHolder holder, int position) {
        OptionGroup group = optionGroups.get(position);
        holder.groupNameTextView.setText(group.getName());
        holder.groupHintTextView.setText(buildGroupHint(group));
        holder.clearTextView.setOnClickListener(v -> {
            selectedOptionIdsByGroup.put(group.getId(), new HashSet<>());
            notifyItemChanged(position);
            listener.onOptionChanged();
        });

        holder.optionsContainer.removeAllViews();
        List<Option> options = group.getOptions();
        if (options == null || options.isEmpty()) {
            return;
        }

        for (Option option : options) {
            if (option == null) {
                continue;
            }
            View optionView = LayoutInflater.from(holder.optionsContainer.getContext())
                    .inflate(R.layout.item_option, holder.optionsContainer, false);
            TextView nameTextView = optionView.findViewById(R.id.option_name);
            TextView priceTextView = optionView.findViewById(R.id.option_price);
            LinearLayout controlContainer = optionView.findViewById(R.id.option_control_container);
            CompoundButton button = createButton(group, option, controlContainer);

            nameTextView.setText(option.getName());
            priceTextView.setText("(" + formatAdjustment(option.getPriceAdjustmentValue()) + ")");
            controlContainer.addView(button);
            holder.optionsContainer.addView(optionView);
        }
    }

    @Override
    public int getItemCount() {
        return optionGroups.size();
    }

    public void submitList(List<OptionGroup> newOptionGroups) {
        optionGroups.clear();
        selectedOptionIdsByGroup.clear();
        if (newOptionGroups != null) {
            optionGroups.addAll(newOptionGroups);
            applyDefaultSelections(newOptionGroups);
        }
        notifyDataSetChanged();
        listener.onOptionChanged();
    }

    public double getSelectedAdjustmentTotal() {
        double total = 0;
        for (OptionGroup group : optionGroups) {
            if (group == null || group.getOptions() == null || group.getOptions().isEmpty()) {
                continue;
            }
            Set<String> selectedIds = selectedOptionIdsByGroup.get(group.getId());
            if (selectedIds == null || selectedIds.isEmpty()) {
                continue;
            }
            for (Option option : group.getOptions()) {
                if (option != null && selectedIds.contains(option.getId())) {
                    total += option.getPriceAdjustmentValue();
                }
            }
        }
        return total;
    }

    public String getSelectedOptionsDescription() {
        StringBuilder builder = new StringBuilder();
        for (OptionGroup group : optionGroups) {
            if (group == null || group.getOptions() == null || group.getOptions().isEmpty()) {
                continue;
            }
            Set<String> selectedIds = selectedOptionIdsByGroup.get(group.getId());
            if (selectedIds == null || selectedIds.isEmpty()) {
                continue;
            }

            List<String> selectedNames = new ArrayList<>();
            for (Option option : group.getOptions()) {
                if (option != null && selectedIds.contains(option.getId())) {
                    selectedNames.add(option.getName());
                }
            }
            if (selectedNames.isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append("\n");
            }
            builder.append(group.getName()).append(": ");
            for (int i = 0; i < selectedNames.size(); i++) {
                if (i > 0) {
                    builder.append(", ");
                }
                builder.append(selectedNames.get(i));
            }
        }
        return builder.toString();
    }

    private CompoundButton createButton(OptionGroup group, Option option, LinearLayout parent) {
        CompoundButton button = getMaxSelect(group) <= 1
                ? new RadioButton(parent.getContext())
                : new CheckBox(parent.getContext());
        button.setButtonTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{
                        parent.getResources().getColor(R.color.popeyes_orange),
                        parent.getResources().getColor(R.color.bottom_nav_gray)
                }
        ));
        Set<String> selectedIds = getSelectedIds(group.getId());
        button.setChecked(selectedIds.contains(option.getId()));
        button.setOnClickListener(v -> handleOptionClick(group, option));
        return button;
    }

    private void handleOptionClick(OptionGroup group, Option option) {
        Set<String> selectedIds = getSelectedIds(group.getId());
        int maxSelect = getMaxSelect(group);
        if (maxSelect <= 1) {
            selectedIds.clear();
            selectedIds.add(option.getId());
        } else if (selectedIds.contains(option.getId())) {
            selectedIds.remove(option.getId());
        } else if (selectedIds.size() < maxSelect) {
            selectedIds.add(option.getId());
        }
        notifyDataSetChanged();
        listener.onOptionChanged();
    }

    private Set<String> getSelectedIds(String groupId) {
        Set<String> selectedIds = selectedOptionIdsByGroup.get(groupId);
        if (selectedIds == null) {
            selectedIds = new HashSet<>();
            selectedOptionIdsByGroup.put(groupId, selectedIds);
        }
        return selectedIds;
    }

    private void applyDefaultSelections(List<OptionGroup> groups) {
        for (OptionGroup group : groups) {
            if (group == null || group.getOptions() == null || group.getOptions().isEmpty()) {
                continue;
            }
            Set<String> selectedIds = getSelectedIds(group.getId());
            for (Option option : group.getOptions()) {
                if (option != null && option.isDefault() && selectedIds.size() < getMaxSelect(group)) {
                    selectedIds.add(option.getId());
                }
            }
        }
    }

    private int getMaxSelect(OptionGroup group) {
        return Math.max(1, group.getMaxSelect());
    }

    private String buildGroupHint(OptionGroup group) {
        String requirement = group.isRequired() ? "Bắt buộc" : "Không bắt buộc";
        return requirement + ", tối đa " + getMaxSelect(group);
    }

    private String formatAdjustment(double adjustment) {
        String sign = adjustment >= 0 ? "+" : "-";
        return sign + numberFormat.format(Math.abs(adjustment)) + "đ";
    }

    public Map<String, String> getSelectedOptionsMap() {
        Map<String, String> map = new HashMap<>();
        for (OptionGroup group : optionGroups) {
            if (group == null || group.getOptions() == null || group.getOptions().isEmpty()) {
                continue;
            }
            Set<String> selectedIds = selectedOptionIdsByGroup.get(group.getId());
            if (selectedIds == null || selectedIds.isEmpty()) {
                continue;
            }
            List<String> selectedNames = new ArrayList<>();
            for (Option option : group.getOptions()) {
                if (option != null && selectedIds.contains(option.getId())) {
                    selectedNames.add(option.getName());
                }
            }
            if (!selectedNames.isEmpty()) {
                map.put(group.getName(), joinStrings(", ", selectedNames));
            }
        }
        return map;
    }

    private String joinStrings(String delimiter, List<String> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i < list.size() - 1) {
                sb.append(delimiter);
            }
        }
        return sb.toString();
    }

    static class OptionGroupViewHolder extends RecyclerView.ViewHolder {
        private final TextView groupNameTextView;
        private final TextView groupHintTextView;
        private final TextView clearTextView;
        private final LinearLayout optionsContainer;

        OptionGroupViewHolder(@NonNull View itemView) {
            super(itemView);
            groupNameTextView = itemView.findViewById(R.id.option_group_name);
            groupHintTextView = itemView.findViewById(R.id.option_group_hint);
            clearTextView = itemView.findViewById(R.id.option_group_clear);
            optionsContainer = itemView.findViewById(R.id.options_container);
        }
    }

    public interface OnOptionChangedListener {
        void onOptionChanged();
    }
}
