package com.example.popeyesclone;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.popeyesclone.adapter.StoreAdapter;
import com.example.popeyesclone.model.Store;
import com.example.popeyesclone.model.StoreListResponse;
import com.example.popeyesclone.network.ApiService;
import com.example.popeyesclone.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StoreFragment extends Fragment {

    private View backButton;
    private EditText searchEditText;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView emptyView;

    private StoreAdapter adapter;
    private final List<Store> fullStoreList = new ArrayList<>();
    private final List<Store> filteredStoreList = new ArrayList<>();
    private ApiService apiService;
    private Call<StoreListResponse> storesCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_store, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        apiService = RetrofitClient.getApiService();

        // Bind views
        backButton = view.findViewById(R.id.store_back_button);
        searchEditText = view.findViewById(R.id.store_search_edit_text);
        recyclerView = view.findViewById(R.id.store_recycler_view);
        progressBar = view.findViewById(R.id.store_progress);
        emptyView = view.findViewById(R.id.store_empty_view);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new StoreAdapter(filteredStoreList);
        recyclerView.setAdapter(adapter);

        // Back action
        backButton.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        // Setup search filter text watcher
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                filterStores(s.toString());
            }
        });

        // Load stores
        loadStores();
    }

    private void loadStores() {
        progressBar.setVisibility(View.VISIBLE);
        emptyView.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);

        storesCall = apiService.getStores();
        storesCall.enqueue(new Callback<StoreListResponse>() {
            @Override
            public void onResponse(@NonNull Call<StoreListResponse> call, @NonNull Response<StoreListResponse> response) {
                if (!isAdded()) return;

                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    StoreListResponse listResponse = response.body();
                    List<Store> fetchedStores = listResponse.getData();

                    fullStoreList.clear();
                    filteredStoreList.clear();

                    if (fetchedStores != null && !fetchedStores.isEmpty()) {
                        fullStoreList.addAll(fetchedStores);
                        filteredStoreList.addAll(fetchedStores);
                        adapter.notifyDataSetChanged();
                        
                        recyclerView.setVisibility(View.VISIBLE);
                    } else {
                        emptyView.setVisibility(View.VISIBLE);
                    }
                } else {
                    emptyView.setVisibility(View.VISIBLE);
                    Toast.makeText(requireContext(), "Lỗi tải cửa hàng: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<StoreListResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;

                progressBar.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
                Toast.makeText(requireContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterStores(String query) {
        String cleanQuery = query.trim().toLowerCase();
        filteredStoreList.clear();

        if (cleanQuery.isEmpty()) {
            filteredStoreList.addAll(fullStoreList);
        } else {
            for (Store store : fullStoreList) {
                String name = store.getName() != null ? store.getName().toLowerCase() : "";
                String address = store.getAddress() != null ? store.getAddress().toLowerCase() : "";

                // Support searching for both brandings "Popeyes" and "Crispc"
                boolean nameMatches = name.contains(cleanQuery) || 
                                     (cleanQuery.contains("popeyes") && (name.contains("crispc") || name.contains("popeyes")));
                
                boolean addressMatches = address.contains(cleanQuery);

                if (nameMatches || addressMatches) {
                    filteredStoreList.add(store);
                }
            }
        }

        adapter.notifyDataSetChanged();

        if (filteredStoreList.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
        } else {
            emptyView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (storesCall != null) {
            storesCall.cancel();
        }
    }
}
