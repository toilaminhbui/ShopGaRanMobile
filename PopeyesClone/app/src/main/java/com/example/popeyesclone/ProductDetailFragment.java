package com.example.popeyesclone;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.popeyesclone.adapter.OptionGroupAdapter;
import com.example.popeyesclone.model.CartItem;
import com.example.popeyesclone.model.CartResponse;
import com.example.popeyesclone.model.ProductDetail;
import com.example.popeyesclone.model.ProductDetailResponse;
import com.example.popeyesclone.network.ApiService;
import com.example.popeyesclone.network.RetrofitClient;

import java.util.ArrayList;
import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailFragment extends Fragment {

    private final NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));

    private ImageView productImageView;
    private TextView productNameTextView;
    private TextView productPriceTextView;
    private TextView productDescriptionTextView;
    private TextView quantityTextView;
    private TextView totalPriceTextView;
    private ProgressBar progressBar;
    private OptionGroupAdapter optionGroupAdapter;
    private Call<ProductDetailResponse> productDetailCall;
    private Call<CartResponse> addCartCall;
    private ProductDetail productDetail;
    private int quantity = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_product_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        setupOptions(view);
        setupActions(view);

        String productId = getArguments() != null ? getArguments().getString("product_id") : null;
        if (productId == null || productId.trim().isEmpty()) {
            Toast.makeText(requireContext(), "Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(view).popBackStack();
            return;
        }
        loadProductDetail(productId);
    }

    private void bindViews(@NonNull View view) {
        productImageView = view.findViewById(R.id.product_detail_image);
        productNameTextView = view.findViewById(R.id.product_detail_name);
        productPriceTextView = view.findViewById(R.id.product_detail_price);
        productDescriptionTextView = view.findViewById(R.id.product_detail_description);
        quantityTextView = view.findViewById(R.id.quantity_text);
        totalPriceTextView = view.findViewById(R.id.total_price_text);
        progressBar = view.findViewById(R.id.product_detail_progress);
        productImageView.post(() -> {
            ViewGroup.LayoutParams params = productImageView.getLayoutParams();
            params.height = productImageView.getWidth() * 3 / 4;
            productImageView.setLayoutParams(params);
        });
    }

    private void setupOptions(@NonNull View view) {
        optionGroupAdapter = new OptionGroupAdapter(this::updateTotalPrice);
        RecyclerView optionRecyclerView = view.findViewById(R.id.option_group_recycler_view);
        optionRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        optionRecyclerView.setNestedScrollingEnabled(false);
        optionRecyclerView.setAdapter(optionGroupAdapter);
    }

    private void setupActions(@NonNull View view) {
        view.findViewById(R.id.close_button).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack()
        );
        view.findViewById(R.id.decrease_quantity_button).setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                quantityTextView.setText(String.valueOf(quantity));
                updateTotalPrice();
            }
        });
        view.findViewById(R.id.increase_quantity_button).setOnClickListener(v -> {
            quantity++;
            quantityTextView.setText(String.valueOf(quantity));
            updateTotalPrice();
        });
        view.findViewById(R.id.add_to_cart_button).setOnClickListener(v -> {
            addCurrentProductToCart();
            Navigation.findNavController(v).popBackStack();
        });
    }

    private void loadProductDetail(String productId) {
        progressBar.setVisibility(View.VISIBLE);
        ApiService apiService = RetrofitClient.getApiService();
        productDetailCall = apiService.getProductDetail(productId);
        productDetailCall.enqueue(new Callback<ProductDetailResponse>() {
            @Override
            public void onResponse(@NonNull Call<ProductDetailResponse> call,
                                   @NonNull Response<ProductDetailResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (!response.isSuccessful() || response.body() == null || response.body().getData() == null) {
                    showToast("Không tải được chi tiết sản phẩm");
                    return;
                }
                bindProduct(response.body().getData());
            }

            @Override
            public void onFailure(@NonNull Call<ProductDetailResponse> call, @NonNull Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                progressBar.setVisibility(View.GONE);
                showToast("Lỗi tải chi tiết sản phẩm: " + t.getMessage());
            }
        });
    }

    private void bindProduct(ProductDetail detail) {
        productDetail = detail;
        productNameTextView.setText(detail.getName());
        productPriceTextView.setText(formatPrice(detail.getPrice()));
        productDescriptionTextView.setText(detail.getDescription());

        Glide.with(productImageView)
                .load(RetrofitClient.getImageUrl(detail.getImage()))
                .placeholder(R.drawable.ic_product_placeholder)
                .error(R.drawable.ic_product_placeholder)
                .centerCrop()
                .into(productImageView);

        optionGroupAdapter.submitList(detail.getOptionGroups() == null
                ? new ArrayList<>()
                : detail.getOptionGroups());
        updateTotalPrice();
    }

    private void updateTotalPrice() {
        if (productDetail == null || totalPriceTextView == null) {
            return;
        }
        double optionTotal = optionGroupAdapter.getSelectedAdjustmentTotal();
        long total = Math.round((productDetail.getPrice() + optionTotal) * quantity);
        totalPriceTextView.setText(formatPrice(total));
    }

    private void addCurrentProductToCart() {
        if (productDetail == null) {
            return;
        }
        long unitPrice = Math.round(productDetail.getPrice() + optionGroupAdapter.getSelectedAdjustmentTotal());
        java.util.Map<String, String> optionsMap = optionGroupAdapter.getSelectedOptionsMap();
        com.google.gson.JsonElement optionsJson = new com.google.gson.Gson().toJsonTree(optionsMap);
        
        String cartId = productDetail.getId();
        if (optionsMap != null && !optionsMap.isEmpty()) {
            cartId = productDetail.getId() + "-" + new com.google.gson.Gson().toJson(optionsMap);
        }

        CartItem cartItem = new CartItem(
                productDetail.getId(),
                productDetail.getName(),
                productDetail.getImage(),
                unitPrice,
                cartId,
                optionsJson,
                quantity,
                unitPrice
        );
        CartManager.getInstance().addCartItem(cartItem);

        if (UserSession.getInstance().isLoggedIn(requireContext())) {
            addCartCall = RetrofitClient.getApiService().addToCart(cartItem);
            addCartCall.enqueue(new Callback<CartResponse>() {
                @Override
                public void onResponse(@NonNull Call<CartResponse> call,
                                       @NonNull Response<CartResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        CartManager.getInstance().replaceWithServerCart(response.body().getData());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<CartResponse> call, @NonNull Throwable t) {
                }
            });
        }
    }

    private String formatPrice(long price) {
        return currencyFormat.format(price) + " đ";
    }

    private void showToast(String message) {
        if (isAdded()) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        if (productDetailCall != null) {
            productDetailCall.cancel();
        }
        if (addCartCall != null) {
            addCartCall.cancel();
        }
        super.onDestroyView();
    }
}
