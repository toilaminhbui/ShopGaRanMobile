package com.example.popeyesclone.auth;

import android.os.Bundle;
import android.view.Window;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import com.example.popeyesclone.core.session.UserSession;
import com.example.popeyesclone.R;
public class AuthActivity extends AppCompatActivity {

    private ViewPager2 viewPager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        UserSession.getInstance().init(this);
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.setStatusBarColor(getResources().getColor(android.R.color.transparent));
        setContentView(R.layout.activity_auth);

        TabLayout tabLayout = findViewById(R.id.auth_tab_layout);
        viewPager = findViewById(R.id.auth_view_pager);
        viewPager.setAdapter(new AuthPagerAdapter(this));
        findViewById(R.id.auth_top_back_area).setOnClickListener(v -> finish());

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) ->
                tab.setText(position == 0 ? "Đăng nhập" : "Đăng ký")
        ).attach();

        int defaultTab = getIntent().getIntExtra(WelcomeActivity.EXTRA_AUTH_TAB, WelcomeActivity.TAB_LOGIN);
        viewPager.setCurrentItem(defaultTab == WelcomeActivity.TAB_REGISTER ? 1 : 0, false);
    }

    public void showLoginTab() {
        viewPager.setCurrentItem(0, true);
    }
}
