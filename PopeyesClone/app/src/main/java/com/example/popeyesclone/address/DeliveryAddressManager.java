package com.example.popeyesclone.address;

import android.content.Context;
import android.content.SharedPreferences;

public class DeliveryAddressManager {

    private static final String PREF_NAME = "popeyes_delivery_address";
    private static final String KEY_ADDRESS = "address";
    private static final String DEFAULT_ADDRESS = "Nhập địa chỉ của bạn";

    private static DeliveryAddressManager instance;

    private DeliveryAddressManager() {
    }

    public static synchronized DeliveryAddressManager getInstance() {
        if (instance == null) {
            instance = new DeliveryAddressManager();
        }
        return instance;
    }

    public String getAddress(Context context) {
        return getPreferences(context).getString(KEY_ADDRESS, DEFAULT_ADDRESS);
    }

    public void saveAddress(Context context, String address) {
        if (address == null || address.trim().isEmpty()) {
            return;
        }
        getPreferences(context).edit().putString(KEY_ADDRESS, address.trim()).apply();
    }

    private SharedPreferences getPreferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
}
