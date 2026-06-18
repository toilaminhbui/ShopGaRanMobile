package com.example.popeyesclone.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class OptionGroup {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("is_required")
    private int isRequired;

    @SerializedName("min_select")
    private int minSelect;

    @SerializedName("max_select")
    private int maxSelect;

    @SerializedName("options")
    private List<Option> options = new ArrayList<>();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isRequired() {
        return isRequired == 1;
    }

    public int getMinSelect() {
        return minSelect;
    }

    public int getMaxSelect() {
        return maxSelect;
    }

    public List<Option> getOptions() {
        if (options == null) {
            options = new ArrayList<>();
        }
        return options;
    }
}
