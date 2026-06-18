package com.example.popeyesclone;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.popeyesclone.adapter.PromotionProductAdapter;
import com.example.popeyesclone.model.Product;
import com.example.popeyesclone.model.Promotion;
import com.example.popeyesclone.model.PromotionDetailResponse;
import com.example.popeyesclone.network.ApiService;
import com.example.popeyesclone.network.RetrofitClient;

import java.net.URLEncoder;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PromotionDetailFragment extends Fragment {

    private ImageView imageView;
    private TextView nameTextView;
    private TextView descriptionTextView;
    private LinearLayout productsSection;
    private ProgressBar progressBar;
    private PromotionProductAdapter productAdapter;
    private Call<PromotionDetailResponse> detailCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_promotion_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        setupActions(view);
        setupProductList(view);

        String slug = getArguments() != null ? getArguments().getString("promotion_slug") : null;
        if (slug == null || slug.trim().isEmpty()) {
            showToast("Không tìm thấy khuyến mãi");
            Navigation.findNavController(view).popBackStack();
            return;
        }
        loadPromotionDetail(slug);
    }

    private void bindViews(@NonNull View view) {
        imageView = view.findViewById(R.id.promotion_detail_image);
        nameTextView = view.findViewById(R.id.promotion_detail_name);
        descriptionTextView = view.findViewById(R.id.promotion_detail_description);
        productsSection = view.findViewById(R.id.promotion_products_section);
        progressBar = view.findViewById(R.id.promotion_detail_progress);
        imageView.post(() -> {
            ViewGroup.LayoutParams params = imageView.getLayoutParams();
            params.height = imageView.getWidth() * 9 / 16;
            imageView.setLayoutParams(params);
        });
    }

    private void setupActions(@NonNull View view) {
        view.findViewById(R.id.promotion_detail_back).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack()
        );
        view.findViewById(R.id.promotion_detail_home).setOnClickListener(v -> {
            NavController navController = Navigation.findNavController(v);
            if (!navController.popBackStack(R.id.homeFragment, false)) {
                navController.navigate(R.id.homeFragment);
            }
        });
    }

    private void setupProductList(@NonNull View view) {
        productAdapter = new PromotionProductAdapter(this::openProductDetail);
        RecyclerView recyclerView = view.findViewById(R.id.promotion_product_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.setAdapter(productAdapter);
    }

    private void loadPromotionDetail(String slug) {
        progressBar.setVisibility(View.VISIBLE);
        String encodedSlug = encodeSlug(slug);
        ApiService apiService = RetrofitClient.getApiService();
        detailCall = apiService.getPromotionDetail(encodedSlug);
        detailCall.enqueue(new Callback<PromotionDetailResponse>() {
            @Override
            public void onResponse(@NonNull Call<PromotionDetailResponse> call,
                                   @NonNull Response<PromotionDetailResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (!response.isSuccessful() || response.body() == null || response.body().getData() == null) {
                    showToast("Không tải được chi tiết khuyến mãi");
                    return;
                }
                bindPromotion(response.body().getData());
            }

            @Override
            public void onFailure(@NonNull Call<PromotionDetailResponse> call, @NonNull Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                progressBar.setVisibility(View.GONE);
                showToast("Lỗi tải chi tiết khuyến mãi: " + t.getMessage());
            }
        });
    }

    private String encodeSlug(String slug) {
        try {
            return URLEncoder.encode(slug, "UTF-8");
        } catch (Exception e) {
            return slug;
        }
    }

    private void bindPromotion(Promotion promotion) {
        nameTextView.setText(promotion.getName());
        descriptionTextView.setText(promotion.getDescription());
        Glide.with(imageView)
                .load(RetrofitClient.getImageUrl(promotion.getImage()))
                .placeholder(R.color.banner_placeholder)
                .error(R.color.banner_placeholder)
                .centerCrop()
                .into(imageView);

        if (promotion.getProducts().isEmpty()) {
            productsSection.setVisibility(View.GONE);
        } else {
            productsSection.setVisibility(View.VISIBLE);
            productAdapter.submitList(promotion.getProducts());
        }
    }

    private void openProductDetail(Product product) {
        Bundle bundle = new Bundle();
        bundle.putString("product_id", product.getId());
        Navigation.findNavController(requireView())
                .navigate(R.id.action_promotionDetailFragment_to_productDetailFragment, bundle);
    }

    private void showToast(String message) {
        if (isAdded()) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        if (detailCall != null) {
            detailCall.cancel();
        }
        super.onDestroyView();
    }
}
