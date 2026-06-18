package com.example.popeyesclone;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popeyesclone.adapter.OrderDetailItemsAdapter;
import com.example.popeyesclone.adapter.OrderHistoryAdapter;
import com.example.popeyesclone.model.OrderDetailResponse;
import com.example.popeyesclone.model.OrderHistoryResponse;
import com.example.popeyesclone.network.ApiService;
import com.example.popeyesclone.network.RetrofitClient;

import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderFragment extends Fragment {

    private final NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
    private ApiService apiService;
    private OrderHistoryAdapter adapter;
    private Call<OrderHistoryResponse> historyCall;
    private Call<OrderDetailResponse> detailCall;

    private View searchContainer;
    private EditText phoneSearchInput;
    private TextView searchButton;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private View emptyView;
    private TextView emptyText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        apiService = RetrofitClient.getApiService();

        bindViews(view);
        setupRecyclerView();
        setupActions();
        loadInitialData();
    }

    private void bindViews(View view) {
        searchContainer = view.findViewById(R.id.order_search_container);
        phoneSearchInput = view.findViewById(R.id.order_search_phone_input);
        searchButton = view.findViewById(R.id.order_search_button);
        recyclerView = view.findViewById(R.id.order_history_recycler);
        progressBar = view.findViewById(R.id.order_history_progress);
        emptyView = view.findViewById(R.id.order_empty_view);
        emptyText = view.findViewById(R.id.order_empty_text);
    }

    private void setupRecyclerView() {
        adapter = new OrderHistoryAdapter(this::fetchAndShowOrderDetail);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupActions() {
        searchButton.setOnClickListener(v -> {
            String phone = phoneSearchInput.getText().toString().trim();
            if (phone.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show();
                return;
            }
            loadOrderHistory(phone);
        });

        View backBtn = getView() != null ? getView().findViewById(R.id.order_back_button) : null;
        if (backBtn != null) {
            backBtn.setOnClickListener(v ->
                    Navigation.findNavController(v).popBackStack()
            );
        }

        View menuBtn = getView() != null ? getView().findViewById(R.id.order_menu_button) : null;
        if (menuBtn != null) {
            menuBtn.setOnClickListener(v ->
                    Navigation.findNavController(v).navigate(R.id.menuFragment)
            );
        }
    }

    private void loadInitialData() {
        UserSession session = UserSession.getInstance();
        boolean isLoggedIn = session.isLoggedIn(requireContext());
        String phone = session.getPhone(requireContext());

        if (isLoggedIn && phone != null && !phone.trim().isEmpty()) {
            searchContainer.setVisibility(View.GONE);
            loadOrderHistory(phone);
        } else {
            searchContainer.setVisibility(View.VISIBLE);
            if (phone != null && !phone.trim().isEmpty()) {
                phoneSearchInput.setText(phone);
            }
            showEmptyState("Nhập số điện thoại để tra cứu lịch sử đơn hàng.");
        }
    }

    private void loadOrderHistory(String phone) {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);

        if (historyCall != null) {
            historyCall.cancel();
        }

        historyCall = apiService.getOrderHistory(phone);
        historyCall.enqueue(new Callback<OrderHistoryResponse>() {
            @Override
            public void onResponse(@NonNull Call<OrderHistoryResponse> call,
                                   @NonNull Response<OrderHistoryResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    if (response.body().getData().isEmpty()) {
                        showEmptyState("Không tìm thấy đơn hàng nào gắn với SĐT: " + phone);
                    } else {
                        recyclerView.setVisibility(View.VISIBLE);
                        adapter.submitList(response.body().getData());
                    }
                } else {
                    showEmptyState("Không tìm thấy dữ liệu đơn hàng.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<OrderHistoryResponse> call, @NonNull Throwable t) {
                if (call.isCanceled()) return;
                progressBar.setVisibility(View.GONE);
                showEmptyState("Lỗi kết nối mạng. Vui lòng thử lại.");
                Toast.makeText(requireContext(), "Lỗi tải đơn hàng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchAndShowOrderDetail(OrderDetailResponse order) {
        ProgressBar progressIndicator = new ProgressBar(requireContext());
        progressIndicator.setPadding(30, 30, 30, 30);
        AlertDialog progressDialog = new AlertDialog.Builder(requireContext())
                .setView(progressIndicator)
                .setMessage("Đang tải chi tiết đơn hàng...")
                .setCancelable(false)
                .create();
        progressDialog.show();

        if (detailCall != null) {
            detailCall.cancel();
        }

        detailCall = apiService.getOrderDetail(order.getId());
        detailCall.enqueue(new Callback<OrderDetailResponse>() {
            @Override
            public void onResponse(@NonNull Call<OrderDetailResponse> call,
                                   @NonNull Response<OrderDetailResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    showOrderDetailDialog(response.body());
                } else {
                    Toast.makeText(requireContext(), "Không thể tải chi tiết đơn hàng", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<OrderDetailResponse> call, @NonNull Throwable t) {
                if (call.isCanceled()) return;
                progressDialog.dismiss();
                Toast.makeText(requireContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showOrderDetailDialog(OrderDetailResponse order) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_order_detail, null);

        TextView dialogId = view.findViewById(R.id.dialog_order_id);
        TextView dialogStatus = view.findViewById(R.id.dialog_order_status);
        TextView clientName = view.findViewById(R.id.dialog_client_name);
        TextView clientPhone = view.findViewById(R.id.dialog_client_phone);
        TextView clientAddress = view.findViewById(R.id.dialog_client_address);
        TextView clientNote = view.findViewById(R.id.dialog_client_note);

        TextView subtotalText = view.findViewById(R.id.dialog_price_subtotal);
        TextView discountText = view.findViewById(R.id.dialog_price_discount);
        TextView shippingText = view.findViewById(R.id.dialog_price_shipping);
        TextView totalText = view.findViewById(R.id.dialog_price_total);
        TextView closeButton = view.findViewById(R.id.dialog_close_button);

        RecyclerView itemsRecycler = view.findViewById(R.id.dialog_items_recycler);

        // Bind data
        dialogId.setText("Mã đơn: " + order.getId());

        // Status styling
        String status = order.getStatus();
        String statusText;
        int statusColor;
        if ("pending".equalsIgnoreCase(status)) {
            statusText = "Đang xử lý";
            statusColor = Color.parseColor("#F97316");
        } else if ("processing".equalsIgnoreCase(status)) {
            statusText = "Đang chuẩn bị";
            statusColor = Color.parseColor("#3B82F6");
        } else if ("completed".equalsIgnoreCase(status)) {
            statusText = "Đã giao";
            statusColor = Color.parseColor("#10B981");
        } else if ("cancelled".equalsIgnoreCase(status)) {
            statusText = "Đã hủy";
            statusColor = Color.parseColor("#6B7280");
        } else {
            statusText = status;
            statusColor = Color.parseColor("#9CA3AF");
        }
        dialogStatus.setText(statusText);
        dialogStatus.setBackgroundTintList(ColorStateList.valueOf(statusColor));

        clientName.setText("Người nhận: " + (order.getFullName() != null ? order.getFullName() : ""));
        clientPhone.setText("Điện thoại: " + (order.getPhoneNumber() != null ? order.getPhoneNumber() : ""));
        clientAddress.setText("Địa chỉ: " + (order.getAddress() != null ? order.getAddress() : ""));
        clientNote.setText("Ghi chú: " + (order.getNote() != null && !order.getNote().isEmpty() ? order.getNote() : "Không có"));

        // Pricing details
        double subtotal = 0;
        double discount = 0;
        double shipping = 0;
        try {
            if (order.getSubtotal() != null) subtotal = Double.parseDouble(order.getSubtotal());
            if (order.getDiscountAmount() != null) discount = Double.parseDouble(order.getDiscountAmount());
            if (order.getShippingFee() != null) shipping = Double.parseDouble(order.getShippingFee());
        } catch (Exception ignored) {}

        subtotalText.setText(currencyFormat.format(Math.round(subtotal)) + " đ");
        discountText.setText("-" + currencyFormat.format(Math.round(discount)) + " đ");
        shippingText.setText(currencyFormat.format(Math.round(shipping)) + " đ");
        totalText.setText(currencyFormat.format(order.getTotalAsLong()) + " đ");

        // Items recycler setup
        OrderDetailItemsAdapter itemsAdapter = new OrderDetailItemsAdapter();
        itemsRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        itemsRecycler.setAdapter(itemsAdapter);
        itemsAdapter.submitList(order.getItems());

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(view)
                .create();

        closeButton.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showEmptyState(String text) {
        emptyView.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        progressBar.setVisibility(View.GONE);
        emptyText.setText(text);
    }

    @Override
    public void onDestroyView() {
        if (historyCall != null) {
            historyCall.cancel();
        }
        if (detailCall != null) {
            detailCall.cancel();
        }
        super.onDestroyView();
    }
}
