package com.example.popeyesclone;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popeyesclone.adapter.CartItemAdapter;
import com.example.popeyesclone.model.CartItem;
import com.example.popeyesclone.model.CartResponse;
import com.example.popeyesclone.model.CouponRequest;
import com.example.popeyesclone.model.CouponResponse;
import com.example.popeyesclone.model.OrderRequest;
import com.example.popeyesclone.model.OrderResponse;
import com.example.popeyesclone.network.ApiService;
import com.example.popeyesclone.network.RetrofitClient;

import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartFragment extends Fragment implements CartManager.CartCountListener {

    private static final long SHIPPING_FEE = 30000;

    private final NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));

    private EditText nameEditText;
    private EditText phoneEditText;
    private EditText emailEditText;
    private EditText couponEditText;
    private EditText noteEditText;
    private TextView nameErrorText;
    private TextView phoneErrorText;
    private TextView couponSuccessText;
    private TextView summaryText;
    private TextView finalTotalText;
    private TextView paymentMethodText;
    private TextView deliveryAddressText;
    private TextView placeOrderButton;
    private LinearLayout contentLayout;
    private View formScrollView;
    private View emptyCartView;
    private LinearLayout footerLayout;
    private CartItemAdapter cartItemAdapter;
    private ApiService apiService;
    private Call<CartResponse> cartCall;
    private Call<CouponResponse> couponCall;
    private long couponDiscount;
    private boolean payByQrCode;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        apiService = RetrofitClient.getApiService();
        bindViews(view);
        setupRecyclerView(view);
        setupActions(view);
        prefillUserInfo();
        CartManager.getInstance().addListener(this);
        loadCart();
    }

    private void bindViews(@NonNull View view) {
        nameEditText = view.findViewById(R.id.checkout_name_edit_text);
        phoneEditText = view.findViewById(R.id.checkout_phone_edit_text);
        emailEditText = view.findViewById(R.id.checkout_email_edit_text);
        couponEditText = view.findViewById(R.id.coupon_code_edit_text);
        noteEditText = view.findViewById(R.id.order_note_edit_text);
        nameErrorText = view.findViewById(R.id.checkout_name_error);
        phoneErrorText = view.findViewById(R.id.checkout_phone_error);
        couponSuccessText = view.findViewById(R.id.coupon_success_text);
        summaryText = view.findViewById(R.id.checkout_summary_text);
        finalTotalText = view.findViewById(R.id.final_total_text);
        paymentMethodText = view.findViewById(R.id.payment_method_text);
        deliveryAddressText = view.findViewById(R.id.cart_delivery_address_text);
        placeOrderButton = view.findViewById(R.id.place_order_button);
        contentLayout = view.findViewById(R.id.cart_content);
        formScrollView = view.findViewById(R.id.cart_form_scroll);
        emptyCartView = view.findViewById(R.id.empty_cart_view);
        footerLayout = view.findViewById(R.id.checkout_footer);
    }

    private void setupRecyclerView(@NonNull View view) {
        cartItemAdapter = new CartItemAdapter(new CartItemAdapter.CartItemListener() {
            @Override
            public void onQuantityChanged(CartItem item, int quantity) {
                CartManager.getInstance().updateQuantity(item, quantity);
                refreshCartUi();

                if (UserSession.getInstance().isLoggedIn(requireContext()) && item.getCartId() != null) {
                    apiService.updateCartQuantity(new com.example.popeyesclone.model.CartUpdateRequest(item.getCartId(), quantity))
                            .enqueue(new retrofit2.Callback<java.util.Map<String, String>>() {
                                @Override
                                public void onResponse(@NonNull retrofit2.Call<java.util.Map<String, String>> call,
                                                       @NonNull retrofit2.Response<java.util.Map<String, String>> response) {
                                    if (!response.isSuccessful()) {
                                        // Silent rollback or log
                                    }
                                }

                                @Override
                                public void onFailure(@NonNull retrofit2.Call<java.util.Map<String, String>> call, @NonNull Throwable t) {
                                }
                            });
                }
            }

            @Override
            public void onDelete(CartItem item) {
                CartManager.getInstance().removeItem(item);
                refreshCartUi();

                if (UserSession.getInstance().isLoggedIn(requireContext()) && item.getCartId() != null) {
                    apiService.deleteCartItem(item.getCartId())
                            .enqueue(new retrofit2.Callback<java.util.Map<String, String>>() {
                                @Override
                                public void onResponse(@NonNull retrofit2.Call<java.util.Map<String, String>> call,
                                                       @NonNull retrofit2.Response<java.util.Map<String, String>> response) {
                                }

                                @Override
                                public void onFailure(@NonNull retrofit2.Call<java.util.Map<String, String>> call, @NonNull Throwable t) {
                                }
                            });
                }
            }
        });

        RecyclerView cartRecyclerView = view.findViewById(R.id.cart_item_recycler_view);
        cartRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        cartRecyclerView.setNestedScrollingEnabled(false);
        cartRecyclerView.setAdapter(cartItemAdapter);
    }

    private void setupActions(@NonNull View view) {
        view.findViewById(R.id.cart_back_button).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack()
        );
        deliveryAddressText.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_global_addressFragment)
        );
        view.findViewById(R.id.empty_cart_choose_button).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack(R.id.menuFragment, false)
        );
        view.findViewById(R.id.apply_coupon_button).setOnClickListener(v -> applyCoupon());
        view.findViewById(R.id.payment_method_button).setOnClickListener(v -> togglePaymentMethod());
        placeOrderButton.setOnClickListener(v -> placeOrder());
    }

    @Override
    public void onResume() {
        super.onResume();
        updateDeliveryAddress();
    }

    private void updateDeliveryAddress() {
        if (deliveryAddressText == null || !isAdded()) {
            return;
        }
        deliveryAddressText.setText("⌖  " + DeliveryAddressManager.getInstance().getAddress(requireContext()) + "  ✎");
    }

    private void prefillUserInfo() {
        UserSession session = UserSession.getInstance();
        if (!session.isLoggedIn(requireContext())) {
            return;
        }
        nameEditText.setText(session.getFullName(requireContext()));
        phoneEditText.setText(session.getPhone(requireContext()));
        emailEditText.setText(session.getEmail(requireContext()));
    }

    private void loadCart() {
        if (!UserSession.getInstance().isLoggedIn(requireContext())) {
            refreshCartUi();
            return;
        }

        if (CartManager.getInstance().isServerCartLoaded()) {
            refreshCartUi();
            return;
        }

        cartCall = apiService.getCart();
        cartCall.enqueue(new Callback<CartResponse>() {
            @Override
            public void onResponse(@NonNull Call<CartResponse> call,
                                   @NonNull Response<CartResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CartManager.getInstance().mergeWithServerCart(response.body().getData());
                }
                refreshCartUi();
            }

            @Override
            public void onFailure(@NonNull Call<CartResponse> call, @NonNull Throwable t) {
                if (!call.isCanceled()) {
                    showToast("Không tải được giỏ hàng");
                }
                refreshCartUi();
            }
        });
    }

    private void applyCoupon() {
        String code = couponEditText.getText().toString().trim();
        if (code.isEmpty()) {
            showToast("Vui lòng nhập mã ưu đãi");
            return;
        }

        long subtotal = CartManager.getInstance().getSubtotal();
        couponCall = apiService.checkCoupon(new CouponRequest(code, subtotal));
        couponCall.enqueue(new Callback<CouponResponse>() {
            @Override
            public void onResponse(@NonNull Call<CouponResponse> call,
                                   @NonNull Response<CouponResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    couponDiscount = response.body().getDiscount();
                    couponSuccessText.setText(response.body().getMessage() == null
                            ? "Đã áp dụng mã ưu đãi"
                            : response.body().getMessage());
                    couponSuccessText.setVisibility(View.VISIBLE);
                    refreshTotals();
                    return;
                }
                showToast(getErrorMessage(response, "Mã ưu đãi không hợp lệ"));
            }

            @Override
            public void onFailure(@NonNull Call<CouponResponse> call, @NonNull Throwable t) {
                if (!call.isCanceled()) {
                    showToast("Không kiểm tra được mã ưu đãi");
                }
            }
        });
    }

    private void togglePaymentMethod() {
        com.google.android.material.bottomsheet.BottomSheetDialog dialog = 
                new com.google.android.material.bottomsheet.BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_payment_method, null);
        dialog.setContentView(view);

        LinearLayout cashContainer = view.findViewById(R.id.dialog_pay_cash_container);
        LinearLayout qrContainer = view.findViewById(R.id.dialog_pay_qr_container);
        android.widget.RadioButton cashRadio = view.findViewById(R.id.dialog_pay_cash_radio);
        android.widget.RadioButton qrRadio = view.findViewById(R.id.dialog_pay_qr_radio);
        View confirmBtn = view.findViewById(R.id.dialog_pay_confirm_button);

        final boolean[] tempPayByQr = {payByQrCode};
        cashRadio.setChecked(!tempPayByQr[0]);
        qrRadio.setChecked(tempPayByQr[0]);

        cashContainer.setOnClickListener(v -> {
            tempPayByQr[0] = false;
            cashRadio.setChecked(true);
            qrRadio.setChecked(false);
        });

        qrContainer.setOnClickListener(v -> {
            tempPayByQr[0] = true;
            cashRadio.setChecked(false);
            qrRadio.setChecked(true);
        });

        confirmBtn.setOnClickListener(v -> {
            payByQrCode = tempPayByQr[0];
            paymentMethodText.setText(payByQrCode ? "▦  QR Code      ˅" : "💵  Tiền mặt      ˅");
            dialog.dismiss();
        });

        dialog.show();
    }

    private void placeOrder() {
        boolean valid = true;
        String fullName = nameEditText.getText().toString().trim();
        String phoneNumber = phoneEditText.getText().toString().trim();
        if (fullName.isEmpty()) {
            nameErrorText.setVisibility(View.VISIBLE);
            valid = false;
        } else {
            nameErrorText.setVisibility(View.GONE);
        }
        if (phoneNumber.isEmpty()) {
            phoneErrorText.setVisibility(View.VISIBLE);
            valid = false;
        } else {
            phoneErrorText.setVisibility(View.GONE);
        }
        List<CartItem> cartItems = CartManager.getInstance().getItems();
        if (cartItems.isEmpty()) {
            showToast("Giỏ hàng đang trống");
            valid = false;
        }
        String currentAddress = DeliveryAddressManager.getInstance().getAddress(requireContext());
        if ("Nhập địa chỉ của bạn".equals(currentAddress) || currentAddress.trim().isEmpty()) {
            showToast("Vui lòng nhập địa chỉ nhận hàng");
            valid = false;
        }
        if (!valid) {
            return;
        }

        placeOrderButton.setEnabled(false);
        placeOrderButton.setText("ĐANG XỬ LÝ...");

        List<OrderRequest.OrderItem> orderItems = new java.util.ArrayList<>();
        for (CartItem item : cartItems) {
            int productId = 0;
            try {
                productId = Integer.parseInt(item.getId());
            } catch (Exception ignored) {}
            
            java.util.Map<String, String> selectedOptionsMap = parseOptionsToMap(item.getSelectedOptions());
            
            orderItems.add(new OrderRequest.OrderItem(
                    productId,
                    item.getTitle(),
                    item.getImage(),
                    item.getUnitPrice(),
                    item.getQuantity(),
                    selectedOptionsMap
            ));
        }

        long subtotal = CartManager.getInstance().getSubtotal();
        long shippingFee = subtotal > 0 ? SHIPPING_FEE : 0;
        long finalTotal = Math.max(0, subtotal - couponDiscount + shippingFee);
        String note = noteEditText.getText().toString().trim();
        String paymentMethod = payByQrCode ? "qrcode" : "cod";
        String couponCode = couponEditText.getText().toString().trim();

        OrderRequest request = new OrderRequest(
                fullName,
                phoneNumber,
                currentAddress,
                note,
                paymentMethod,
                subtotal,
                shippingFee,
                couponDiscount,
                couponDiscount > 0 ? couponCode : null,
                finalTotal,
                orderItems
        );

        apiService.createOrder(request).enqueue(new Callback<OrderResponse>() {
            @Override
            public void onResponse(@NonNull Call<OrderResponse> call, @NonNull Response<OrderResponse> response) {
                if (isAdded()) {
                    placeOrderButton.setEnabled(true);
                    placeOrderButton.setBackgroundResource(R.drawable.bg_add_to_cart_button);
                    placeOrderButton.setText("ĐẶT MÓN");
                    if (response.isSuccessful() && response.body() != null) {
                        String orderId = response.body().getOrderId();
                        CartManager.getInstance().clear();
                        
                        if (payByQrCode) {
                            Bundle bundle = new Bundle();
                            bundle.putString("order_id", orderId);
                            Navigation.findNavController(requireView()).navigate(R.id.paymentFragment, bundle);
                        } else {
                            showToast("Đặt hàng thành công!");
                            Navigation.findNavController(requireView()).popBackStack(R.id.homeFragment, false);
                        }
                    } else {
                        showToast(getErrorMessage(response, "Đặt hàng không thành công"));
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<OrderResponse> call, @NonNull Throwable t) {
                if (isAdded()) {
                    placeOrderButton.setEnabled(true);
                    placeOrderButton.setBackgroundResource(R.drawable.bg_add_to_cart_button);
                    placeOrderButton.setText("ĐẶT MÓN");
                    showToast("Lỗi kết nối: " + t.getMessage());
                }
            }
        });
    }

    private java.util.Map<String, String> parseOptionsToMap(String selectedOptions) {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        if (selectedOptions == null || selectedOptions.trim().isEmpty()) {
            return map;
        }
        String[] lines = selectedOptions.split("\n");
        for (String line : lines) {
            int index = line.indexOf(": ");
            if (index > 0) {
                String key = line.substring(0, index).trim();
                String value = line.substring(index + 2).trim();
                map.put(key, value);
            }
        }
        return map;
    }

    private void refreshCartUi() {
        List<CartItem> items = CartManager.getInstance().getItems();
        cartItemAdapter.submitList(items);
        boolean isEmpty = items.isEmpty();
        contentLayout.setVisibility(View.VISIBLE);
        formScrollView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        emptyCartView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        footerLayout.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        refreshTotals();
    }

    private void refreshTotals() {
        long subtotal = CartManager.getInstance().getSubtotal();
        long shippingFee = subtotal > 0 ? SHIPPING_FEE : 0;
        long finalTotal = Math.max(0, subtotal - couponDiscount + shippingFee);
        summaryText.setText(
                "Tổng tạm tính                                      " + formatPrice(subtotal)
                        + "\nKhuyến mãi vouchers                        -" + formatPrice(couponDiscount)
                        + "\nPhí giao hàng                                  " + formatPrice(shippingFee)
        );
        finalTotalText.setText(formatPrice(finalTotal));
        boolean enabled = subtotal > 0;
        placeOrderButton.setEnabled(enabled);
        placeOrderButton.setBackgroundResource(enabled ? R.drawable.bg_add_to_cart_button : R.drawable.bg_disabled_pill);
    }

    private String formatPrice(long price) {
        return currencyFormat.format(price) + "đ";
    }

    private String getErrorMessage(Response<?> response, String fallback) {
        try {
            if (response.errorBody() != null) {
                JSONObject jsonObject = new JSONObject(response.errorBody().string());
                return jsonObject.optString("message", fallback);
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }

    private void showToast(String message) {
        if (isAdded()) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onCartCountChanged(int itemCount) {
        refreshTotals();
    }

    @Override
    public void onDestroyView() {
        CartManager.getInstance().removeListener(this);
        if (cartCall != null) {
            cartCall.cancel();
        }
        if (couponCall != null) {
            couponCall.cancel();
        }
        super.onDestroyView();
    }
}
