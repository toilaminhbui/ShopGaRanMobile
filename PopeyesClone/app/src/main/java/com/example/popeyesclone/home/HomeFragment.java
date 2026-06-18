package com.example.popeyesclone.home;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.popeyesclone.menu.ProductResponse;
import com.example.popeyesclone.core.network.ApiService;
import com.example.popeyesclone.core.network.RetrofitClient;
import com.google.android.material.card.MaterialCardView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.example.popeyesclone.address.DeliveryAddressManager;
import com.example.popeyesclone.auth.WelcomeActivity;
import com.example.popeyesclone.core.session.UserSession;
import com.example.popeyesclone.R;
public class HomeFragment extends Fragment {

    private static final long BANNER_SCROLL_DELAY_MS = 3000;

    private final Handler bannerHandler = new Handler(Looper.getMainLooper());
    private final Runnable bannerRunnable = new Runnable() {
        @Override
        public void run() {
            if (bannerViewPager == null || bannerAdapter.getItemCount() <= 1) {
                return;
            }
            int nextItem = (bannerViewPager.getCurrentItem() + 1) % bannerAdapter.getItemCount();
            bannerViewPager.setCurrentItem(nextItem, true);
            bannerHandler.postDelayed(this, BANNER_SCROLL_DELAY_MS);
        }
    };

    private ApiService apiService;
    private BannerAdapter bannerAdapter;
    private ProductAdapter productAdapter;
    private ViewPager2 bannerViewPager;
    private LinearLayout bannerIndicator;
    private ProgressBar bannerProgress;
    private ProgressBar productProgress;
    private TextView loginTextView;
    private TextView addressTextView;
    private Call<BannerResponse> bannerCall;
    private Call<ProductResponse> productCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        apiService = RetrofitClient.getApiService();
        loginTextView = view.findViewById(R.id.home_login_text);
        addressTextView = view.findViewById(R.id.home_address_text);
        view.findViewById(R.id.home_address_box).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_global_addressFragment)
        );
        view.findViewById(R.id.home_view_all_button).setOnClickListener(v -> {
            com.google.android.material.bottomnavigation.BottomNavigationView bottomNav =
                    requireActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.menuFragment);
            } else {
                Navigation.findNavController(v).navigate(R.id.menuFragment);
            }
        });
        loginTextView.setOnClickListener(v -> {
            if (!UserSession.getInstance().isLoggedIn(requireContext())) {
                startActivity(new Intent(requireContext(), WelcomeActivity.class));
            }
        });
        updateLoginText();
        updateAddressText();
        setupBanner(view);
        setupProducts(view);
        loadHomeData();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateLoginText();
        updateAddressText();
    }

    private void updateAddressText() {
        if (addressTextView == null || !isAdded()) {
            return;
        }
        addressTextView.setText(DeliveryAddressManager.getInstance().getAddress(requireContext()));
    }

    private void updateLoginText() {
        if (loginTextView == null || !isAdded()) {
            return;
        }
        if (UserSession.getInstance().isLoggedIn(requireContext())) {
            String fullName = UserSession.getInstance().getFullName(requireContext());
            loginTextView.setText(fullName == null || fullName.trim().isEmpty() ? "Tài khoản" : fullName);
        } else {
            loginTextView.setText("Đăng nhập");
        }
    }

    private void setupBanner(@NonNull View view) {
        bannerAdapter = new BannerAdapter();
        bannerViewPager = view.findViewById(R.id.banner_view_pager);
        bannerIndicator = view.findViewById(R.id.banner_indicator);
        bannerProgress = view.findViewById(R.id.banner_progress);

        bannerViewPager.setAdapter(bannerAdapter);
        bannerViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateBannerIndicator(position);
            }
        });

        MaterialCardView bannerCard = view.findViewById(R.id.banner_card);
        bannerCard.post(() -> {
            ViewGroup.LayoutParams params = bannerCard.getLayoutParams();
            params.height = bannerCard.getWidth() * 7 / 16;
            bannerCard.setLayoutParams(params);
        });
    }

    private void setupProducts(@NonNull View view) {
        productAdapter = new ProductAdapter();
        productProgress = view.findViewById(R.id.product_progress);

        RecyclerView productRecyclerView = view.findViewById(R.id.product_recycler_view);
        productRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        productRecyclerView.setNestedScrollingEnabled(false);
        productRecyclerView.setAdapter(productAdapter);
    }

    private void loadHomeData() {
        loadBanners();
        loadProducts();
    }

    private void loadBanners() {
        bannerProgress.setVisibility(View.VISIBLE);
        bannerCall = apiService.getHomeBanners();
        bannerCall.enqueue(new Callback<BannerResponse>() {
            @Override
            public void onResponse(@NonNull Call<BannerResponse> call,
                                   @NonNull Response<BannerResponse> response) {
                bannerProgress.setVisibility(View.GONE);
                if (!response.isSuccessful() || response.body() == null) {
                    showToast("Không tải được banner");
                    return;
                }
                bannerAdapter.submitList(response.body().getData());
                setupBannerIndicator();
                startBannerAutoScroll();
            }

            @Override
            public void onFailure(@NonNull Call<BannerResponse> call, @NonNull Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                bannerProgress.setVisibility(View.GONE);
                showToast("Lỗi tải banner: " + t.getMessage());
            }
        });
    }

    private void loadProducts() {
        productProgress.setVisibility(View.VISIBLE);
        productCall = apiService.getProducts("best-seller", 4);
        productCall.enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(@NonNull Call<ProductResponse> call,
                                   @NonNull Response<ProductResponse> response) {
                productProgress.setVisibility(View.GONE);
                if (!response.isSuccessful() || response.body() == null) {
                    showToast("Không tải được sản phẩm");
                    return;
                }
                productAdapter.submitList(response.body().getData());
            }

            @Override
            public void onFailure(@NonNull Call<ProductResponse> call, @NonNull Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                productProgress.setVisibility(View.GONE);
                showToast("Lỗi tải sản phẩm: " + t.getMessage());
            }
        });
    }

    private void setupBannerIndicator() {
        bannerIndicator.removeAllViews();
        int count = bannerAdapter.getItemCount();
        for (int i = 0; i < count; i++) {
            View dot = new View(requireContext());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dpToPx(8), dpToPx(8));
            params.setMargins(dpToPx(4), 0, dpToPx(4), 0);
            dot.setLayoutParams(params);
            bannerIndicator.addView(dot);
        }
        updateBannerIndicator(bannerViewPager.getCurrentItem());
    }

    private void updateBannerIndicator(int selectedPosition) {
        if (bannerIndicator == null) {
            return;
        }
        for (int i = 0; i < bannerIndicator.getChildCount(); i++) {
            View dot = bannerIndicator.getChildAt(i);
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.OVAL);
            drawable.setColor(i == selectedPosition
                    ? Color.parseColor("#F97316")
                    : Color.parseColor("#D9D9D9"));
            dot.setBackground(drawable);
        }
    }

    private void startBannerAutoScroll() {
        bannerHandler.removeCallbacks(bannerRunnable);
        if (bannerAdapter.getItemCount() > 1) {
            bannerHandler.postDelayed(bannerRunnable, BANNER_SCROLL_DELAY_MS);
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void showToast(String message) {
        if (isAdded()) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        bannerHandler.removeCallbacks(bannerRunnable);
        if (bannerCall != null) {
            bannerCall.cancel();
        }
        if (productCall != null) {
            productCall.cancel();
        }
        bannerViewPager = null;
        bannerIndicator = null;
        bannerProgress = null;
        productProgress = null;
        super.onDestroyView();
    }
}
