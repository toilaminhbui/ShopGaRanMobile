package com.example.popeyesclone;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popeyesclone.adapter.AddressSuggestionAdapter;
import com.example.popeyesclone.model.AddressSuggestion;
import com.example.popeyesclone.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddressFragment extends Fragment {

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private AddressSuggestionAdapter adapter;
    private EditText searchEditText;
    private ProgressBar progressBar;
    private Call<List<AddressSuggestion>> searchCall;

    private final Runnable searchRunnable = new Runnable() {
        @Override
        public void run() {
            searchAddress(searchEditText.getText().toString().trim());
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_address, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        searchEditText = view.findViewById(R.id.address_search_edit_text);
        progressBar = view.findViewById(R.id.address_progress);

        adapter = new AddressSuggestionAdapter(suggestion -> {
            DeliveryAddressManager.getInstance().saveAddress(requireContext(), suggestion.getDisplayName());
            Navigation.findNavController(requireView()).popBackStack();
        });

        RecyclerView recyclerView = view.findViewById(R.id.address_suggestion_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        searchEditText.setText(DeliveryAddressManager.getInstance().getAddress(requireContext()));
        searchEditText.setSelection(searchEditText.getText().length());
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchHandler.removeCallbacks(searchRunnable);
                searchHandler.postDelayed(searchRunnable, 600);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        view.findViewById(R.id.address_back_button).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack()
        );
        view.findViewById(R.id.use_current_location_button).setOnClickListener(v -> {
            DeliveryAddressManager.getInstance().saveAddress(requireContext(), "Vị trí hiện tại của tôi");
            Navigation.findNavController(v).popBackStack();
        });
    }

    private void searchAddress(String query) {
        if (query.length() < 3 || "Nhập địa chỉ của bạn".equals(query)) {
            adapter.submitList(null);
            return;
        }
        if (searchCall != null) {
            searchCall.cancel();
        }
        progressBar.setVisibility(View.VISIBLE);
        searchCall = RetrofitClient.getApiService().searchAddress(query, "json", 1, 8);
        searchCall.enqueue(new Callback<List<AddressSuggestion>>() {
            @Override
            public void onResponse(@NonNull Call<List<AddressSuggestion>> call,
                                   @NonNull Response<List<AddressSuggestion>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    adapter.submitList(response.body());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<AddressSuggestion>> call, @NonNull Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), "Không tải được gợi ý địa chỉ", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        searchHandler.removeCallbacks(searchRunnable);
        if (searchCall != null) {
            searchCall.cancel();
        }
        super.onDestroyView();
    }
}
