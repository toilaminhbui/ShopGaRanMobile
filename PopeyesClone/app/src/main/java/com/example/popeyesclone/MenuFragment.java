package com.example.popeyesclone;

import android.os.Bundle;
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

import com.example.popeyesclone.adapter.CategoryTabAdapter;
import com.example.popeyesclone.adapter.MenuProductAdapter;
import com.example.popeyesclone.model.Category;
import com.example.popeyesclone.model.CategoryResponse;
import com.example.popeyesclone.model.Product;
import com.example.popeyesclone.model.ProductResponse;
import com.example.popeyesclone.network.ApiService;
import com.example.popeyesclone.network.RetrofitClient;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MenuFragment extends Fragment {

    private ApiService apiService;
    private CategoryTabAdapter categoryTabAdapter;
    private LinearLayout sectionsContainer;
    private ProgressBar progressBar;
    private final List<Category> categories = new ArrayList<>();
    private final Map<String, List<Product>> productsByCategorySlug = new LinkedHashMap<>();
    private final Map<String, List<Product>> fullProductsByCategorySlug = new LinkedHashMap<>();
    private final Set<String> fullyLoadedCategories = new HashSet<>();
    private final List<Call<ProductResponse>> productCalls = new ArrayList<>();
    private Call<CategoryResponse> categoryCall;
    private int pendingProductCalls;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        apiService = RetrofitClient.getApiService();
        sectionsContainer = view.findViewById(R.id.menu_sections_container);
        progressBar = view.findViewById(R.id.menu_progress);
        setupCategoryTabs(view);
        loadCategories();
    }

    private void setupCategoryTabs(@NonNull View view) {
        categoryTabAdapter = new CategoryTabAdapter((category, position) -> renderSections(category));
        RecyclerView categoryRecyclerView = view.findViewById(R.id.category_recycler_view);
        categoryRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        categoryRecyclerView.setNestedScrollingEnabled(false);
        categoryRecyclerView.setAdapter(categoryTabAdapter);
    }

    private void loadCategories() {
        progressBar.setVisibility(View.VISIBLE);
        categoryCall = apiService.getCategories();
        categoryCall.enqueue(new Callback<CategoryResponse>() {
            @Override
            public void onResponse(@NonNull Call<CategoryResponse> call,
                                   @NonNull Response<CategoryResponse> response) {
                if (!response.isSuccessful() || response.body() == null || response.body().getData() == null) {
                    progressBar.setVisibility(View.GONE);
                    showToast("Không tải được danh mục");
                    return;
                }
                categories.clear();
                categories.addAll(response.body().getData());
                categoryTabAdapter.submitList(categories);
                loadProductsForCategories();
            }

            @Override
            public void onFailure(@NonNull Call<CategoryResponse> call, @NonNull Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                progressBar.setVisibility(View.GONE);
                showToast("Lỗi tải danh mục: " + t.getMessage());
            }
        });
    }

    private void loadProductsForCategories() {
        productsByCategorySlug.clear();
        productCalls.clear();
        pendingProductCalls = categories.size();

        if (categories.isEmpty()) {
            progressBar.setVisibility(View.GONE);
            renderSections(Category.allCategory());
            return;
        }

        for (Category category : categories) {
            Call<ProductResponse> call = apiService.getProducts(category.getSlug(), 4);
            productCalls.add(call);
            call.enqueue(new Callback<ProductResponse>() {
                @Override
                public void onResponse(@NonNull Call<ProductResponse> call,
                                       @NonNull Response<ProductResponse> response) {
                    List<Product> products = new ArrayList<>();
                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        products.addAll(response.body().getData());
                    }
                    productsByCategorySlug.put(category.getSlug(), products);
                    markProductCallFinished();
                }

                @Override
                public void onFailure(@NonNull Call<ProductResponse> call, @NonNull Throwable t) {
                    if (call.isCanceled()) {
                        return;
                    }
                    productsByCategorySlug.put(category.getSlug(), new ArrayList<>());
                    markProductCallFinished();
                }
            });
        }
    }

    private void markProductCallFinished() {
        if (!isAdded()) {
            return;
        }
        pendingProductCalls--;
        if (pendingProductCalls <= 0) {
            progressBar.setVisibility(View.GONE);
            renderSections(Category.allCategory());
        }
    }

    private void renderSections(Category selectedCategory) {
        if (sectionsContainer == null) {
            return;
        }
        sectionsContainer.removeAllViews();
        if ("all".equals(selectedCategory.getSlug())) {
            for (Category category : categories) {
                addSection(category, productsByCategorySlug.get(category.getSlug()), true);
            }
        } else {
            String slug = selectedCategory.getSlug();
            if (fullyLoadedCategories.contains(slug)) {
                addSection(selectedCategory, fullProductsByCategorySlug.get(slug), false);
            } else {
                loadFullProductsForCategory(selectedCategory);
            }
        }
    }

    private void loadFullProductsForCategory(Category category) {
        progressBar.setVisibility(View.VISIBLE);
        apiService.getProductsOfCategory(category.getSlug()).enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(@NonNull Call<ProductResponse> call, @NonNull Response<ProductResponse> response) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<Product> products = response.body().getData();
                    fullProductsByCategorySlug.put(category.getSlug(), products);
                    fullyLoadedCategories.add(category.getSlug());
                    renderSections(category);
                } else {
                    showToast("Không tải được sản phẩm của danh mục " + category.getName());
                    renderSingleSectionFallback(category);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ProductResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                showToast("Lỗi tải dữ liệu: " + t.getMessage());
                renderSingleSectionFallback(category);
            }
        });
    }

    private void renderSingleSectionFallback(Category category) {
        if (sectionsContainer != null) {
            sectionsContainer.removeAllViews();
            addSection(category, productsByCategorySlug.get(category.getSlug()), true);
        }
    }

    private void addSection(Category category, List<Product> products, boolean isPreview) {
        if (products == null || products.isEmpty()) {
            return;
        }

        View header = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_section_header, sectionsContainer, false);
        TextView titleTextView = header.findViewById(R.id.section_title);
        TextView viewAllTextView = header.findViewById(R.id.section_view_all);
        titleTextView.setText(category.getName());

        if (isPreview) {
            viewAllTextView.setVisibility(View.VISIBLE);
            viewAllTextView.setOnClickListener(v -> {
                int pos = categoryTabAdapter.setSelectedCategory(category.getSlug());
                if (pos != -1) {
                    RecyclerView categoryRecyclerView = requireView().findViewById(R.id.category_recycler_view);
                    if (categoryRecyclerView != null) {
                        categoryRecyclerView.smoothScrollToPosition(pos);
                    }
                    renderSections(category);
                }
            });
        } else {
            viewAllTextView.setVisibility(View.GONE);
        }
        sectionsContainer.addView(header);

        RecyclerView recyclerView = new RecyclerView(requireContext());
        recyclerView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.setAdapter(new MenuProductAdapter(products, this::openProductDetail));
        sectionsContainer.addView(recyclerView);
    }

    private void openProductDetail(Product product) {
        Bundle bundle = new Bundle();
        bundle.putString("product_id", product.getId());
        Navigation.findNavController(requireView()).navigate(R.id.action_menuFragment_to_productDetailFragment, bundle);
    }

    private void showToast(String message) {
        if (isAdded()) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        if (categoryCall != null) {
            categoryCall.cancel();
        }
        for (Call<ProductResponse> call : productCalls) {
            call.cancel();
        }
        super.onDestroyView();
    }
}
