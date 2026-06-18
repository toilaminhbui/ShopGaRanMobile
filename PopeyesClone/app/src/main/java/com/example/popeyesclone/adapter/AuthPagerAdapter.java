package com.example.popeyesclone.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.popeyesclone.LoginFragment;
import com.example.popeyesclone.RegisterFragment;

public class AuthPagerAdapter extends FragmentStateAdapter {

    public AuthPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return position == 1 ? new RegisterFragment() : new LoginFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
