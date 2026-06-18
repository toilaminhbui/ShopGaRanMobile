package com.example.popeyesclone;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popeyesclone.adapter.PromotionAdapter;
import com.example.popeyesclone.model.Promotion;
import com.example.popeyesclone.model.PromotionResponse;
import com.example.popeyesclone.network.ApiService;
import com.example.popeyesclone.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PromotionFragment extends Fragment {

    private PromotionAdapter promotionAdapter;
    private ProgressBar progressBar;
    private Call<PromotionResponse> promotionCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_promotion, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        progressBar = view.findViewById(R.id.promotion_progress);
        setupRecyclerView(view);
        loadPromotions();
    }

    private void setupRecyclerView(@NonNull View view) {
        promotionAdapter = new PromotionAdapter(this::openPromotionDetail);
        RecyclerView recyclerView = view.findViewById(R.id.promotion_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(promotionAdapter);
    }

    private void loadPromotions() {
        progressBar.setVisibility(View.VISIBLE);
        ApiService apiService = RetrofitClient.getApiService();
        promotionCall = apiService.getPromotions();
        promotionCall.enqueue(new Callback<PromotionResponse>() {
            @Override
            public void onResponse(@NonNull Call<PromotionResponse> call,
                                   @NonNull Response<PromotionResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (!response.isSuccessful() || response.body() == null || response.body().getData() == null) {
                    showToast("Không tải được khuyến mãi");
                    return;
                }
                promotionAdapter.submitList(response.body().getData());
            }

            @Override
            public void onFailure(@NonNull Call<PromotionResponse> call, @NonNull Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                progressBar.setVisibility(View.GONE);
                showToast("Lỗi tải khuyến mãi: " + t.getMessage());
            }
        });
    }

    private void openPromotionDetail(Promotion promotion) {
        Bundle bundle = new Bundle();
        bundle.putString("promotion_slug", promotion.getSlug());
        Navigation.findNavController(requireView())
                .navigate(R.id.action_promotionFragment_to_promotionDetailFragment, bundle);
    }

    private void showToast(String message) {
        if (isAdded()) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        if (promotionCall != null) {
            promotionCall.cancel();
        }
        super.onDestroyView();
    }
}
