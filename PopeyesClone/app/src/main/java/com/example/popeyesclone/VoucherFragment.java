package com.example.popeyesclone;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popeyesclone.adapter.VoucherAdapter;
import com.example.popeyesclone.model.Coupon;
import com.example.popeyesclone.model.CouponListResponse;
import com.example.popeyesclone.network.ApiService;
import com.example.popeyesclone.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VoucherFragment extends Fragment {

    private View backButton;
    private TextView titleText;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private View emptyView;

    private VoucherAdapter adapter;
    private final List<Coupon> couponList = new ArrayList<>();
    private ApiService apiService;
    private Call<CouponListResponse> couponsCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_voucher, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        apiService = RetrofitClient.getApiService();

        // Bind views
        backButton = view.findViewById(R.id.voucher_back_button);
        titleText = view.findViewById(R.id.voucher_title_text);
        recyclerView = view.findViewById(R.id.voucher_recycler_view);
        progressBar = view.findViewById(R.id.voucher_progress);
        emptyView = view.findViewById(R.id.voucher_empty_view);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new VoucherAdapter(couponList);
        recyclerView.setAdapter(adapter);

        // Actions
        backButton.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        // Load Coupon data
        loadCoupons();
    }

    private void loadCoupons() {
        progressBar.setVisibility(View.VISIBLE);
        emptyView.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
        titleText.setText("Tất cả ưu đãi (0)");

        couponsCall = apiService.getCoupons();
        couponsCall.enqueue(new Callback<CouponListResponse>() {
            @Override
            public void onResponse(@NonNull Call<CouponListResponse> call, @NonNull Response<CouponListResponse> response) {
                if (!isAdded()) return;

                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    CouponListResponse listResponse = response.body();
                    List<Coupon> fetchedCoupons = listResponse.getData();

                    couponList.clear();
                    if (fetchedCoupons != null && !fetchedCoupons.isEmpty()) {
                        couponList.addAll(fetchedCoupons);
                        adapter.notifyDataSetChanged();

                        titleText.setText("Tất cả ưu đãi (" + couponList.size() + ")");
                        recyclerView.setVisibility(View.VISIBLE);
                    } else {
                        emptyView.setVisibility(View.VISIBLE);
                    }
                } else {
                    emptyView.setVisibility(View.VISIBLE);
                    Toast.makeText(requireContext(), "Lỗi tải voucher: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<CouponListResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;

                progressBar.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
                Toast.makeText(requireContext(), "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (couponsCall != null) {
            couponsCall.cancel();
        }
    }
}
