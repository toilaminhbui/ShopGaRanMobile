package com.example.popeyesclone.payment;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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

import com.bumptech.glide.Glide;
import com.example.popeyesclone.order.OrderDetailResponse;
import com.example.popeyesclone.core.network.ApiService;
import com.example.popeyesclone.core.network.RetrofitClient;

import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.example.popeyesclone.R;
public class PaymentFragment extends Fragment {

    private static final String BANK_ACC = "VQRQAFHGS9881";
    private static final String BANK_NAME = "MBBank";
    private static final long POLL_INTERVAL_MS = 3000;

    private final NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
    private final Handler pollHandler = new Handler(Looper.getMainLooper());
    private Call<OrderDetailResponse> orderDetailCall;
    private Call<OrderDetailResponse> pollCall;
    private String orderId;

    private ImageView qrImageView;
    private TextView amountTextView;
    private TextView noteTextView;
    private View activeLayout;
    private View successLayout;
    private ProgressBar loadingProgress;
    private boolean isPaid = false;

    private final Runnable pollRunnable = new Runnable() {
        @Override
        public void run() {
            checkPaymentStatus();
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_payment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            orderId = getArguments().getString("order_id");
        }

        if (orderId == null || orderId.trim().isEmpty()) {
            Toast.makeText(requireContext(), "Không tìm thấy mã đơn hàng", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(view).popBackStack();
            return;
        }

        bindViews(view);
        setupActions(view);
        loadOrderDetails();
    }

    private void bindViews(@NonNull View view) {
        qrImageView = view.findViewById(R.id.payment_qr_image);
        amountTextView = view.findViewById(R.id.payment_amount_text);
        noteTextView = view.findViewById(R.id.payment_note_text);
        activeLayout = view.findViewById(R.id.payment_active_layout);
        successLayout = view.findViewById(R.id.payment_success_layout);
        loadingProgress = view.findViewById(R.id.payment_loading_progress);
    }

    private void setupActions(@NonNull View view) {
        view.findViewById(R.id.payment_back_button).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack()
        );

        view.findViewById(R.id.payment_copy_acc_button).setOnClickListener(v ->
                copyToClipboard(BANK_ACC, "Số tài khoản")
        );

        view.findViewById(R.id.payment_copy_note_button).setOnClickListener(v ->
                copyToClipboard(orderId, "Nội dung chuyển khoản")
        );
    }

    private void loadOrderDetails() {
        activeLayout.setVisibility(View.GONE);
        successLayout.setVisibility(View.GONE);
        loadingProgress.setVisibility(View.VISIBLE);

        ApiService apiService = RetrofitClient.getApiService();
        orderDetailCall = apiService.getOrderDetail(orderId);
        orderDetailCall.enqueue(new Callback<OrderDetailResponse>() {
            @Override
            public void onResponse(@NonNull Call<OrderDetailResponse> call,
                                   @NonNull Response<OrderDetailResponse> response) {
                loadingProgress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    displayOrder(response.body());
                } else {
                    Toast.makeText(requireContext(), "Không tải được thông tin đơn hàng", Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(requireView()).popBackStack();
                }
            }

            @Override
            public void onFailure(@NonNull Call<OrderDetailResponse> call, @NonNull Throwable t) {
                if (call.isCanceled()) return;
                loadingProgress.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Navigation.findNavController(requireView()).popBackStack();
            }
        });
    }

    private void displayOrder(OrderDetailResponse order) {
        amountTextView.setText(currencyFormat.format(order.getTotalAsLong()) + " đ");
        noteTextView.setText(order.getId());

        // Generate QR code URL
        String qrUrl = "https://qr.sepay.vn/img?acc=" + BANK_ACC
                + "&bank=" + BANK_NAME
                + "&amount=" + order.getTotalAsLong()
                + "&des=" + order.getId();

        Glide.with(this)
                .load(qrUrl)
                .placeholder(R.drawable.ic_product_placeholder)
                .error(R.drawable.ic_product_placeholder)
                .into(qrImageView);

        activeLayout.setVisibility(View.VISIBLE);

        if ("processing".equals(order.getStatus()) || "completed".equals(order.getStatus())) {
            showSuccessState();
        } else {
            startPolling();
        }
    }

    private void checkPaymentStatus() {
        ApiService apiService = RetrofitClient.getApiService();
        pollCall = apiService.getOrderDetail(orderId);
        pollCall.enqueue(new Callback<OrderDetailResponse>() {
            @Override
            public void onResponse(@NonNull Call<OrderDetailResponse> call,
                                   @NonNull Response<OrderDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String status = response.body().getStatus();
                    if ("processing".equals(status) || "completed".equals(status)) {
                        showSuccessState();
                    } else if (!isPaid) {
                        scheduleNextPoll();
                    }
                } else if (!isPaid) {
                    scheduleNextPoll();
                }
            }

            @Override
            public void onFailure(@NonNull Call<OrderDetailResponse> call, @NonNull Throwable t) {
                if (!call.isCanceled() && !isPaid) {
                    scheduleNextPoll();
                }
            }
        });
    }

    private void startPolling() {
        pollHandler.removeCallbacks(pollRunnable);
        pollHandler.postDelayed(pollRunnable, POLL_INTERVAL_MS);
    }

    private void scheduleNextPoll() {
        pollHandler.removeCallbacks(pollRunnable);
        pollHandler.postDelayed(pollRunnable, POLL_INTERVAL_MS);
    }

    private void showSuccessState() {
        isPaid = true;
        pollHandler.removeCallbacks(pollRunnable);
        if (pollCall != null) {
            pollCall.cancel();
        }

        activeLayout.setVisibility(View.GONE);
        successLayout.setVisibility(View.VISIBLE);

        // Redirect to Home page after 2 seconds
        pollHandler.postDelayed(() -> {
            if (isAdded()) {
                Toast.makeText(requireContext(), "Thanh toán thành công!", Toast.LENGTH_SHORT).show();
                Navigation.findNavController(requireView()).popBackStack(R.id.homeFragment, false);
            }
        }, 2000);
    }

    private void copyToClipboard(String text, String label) {
        ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText(label, text);
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(requireContext(), "Đã sao chép: " + text, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        pollHandler.removeCallbacks(pollRunnable);
        if (orderDetailCall != null) {
            orderDetailCall.cancel();
        }
        if (pollCall != null) {
            pollCall.cancel();
        }
        super.onDestroyView();
    }
}
