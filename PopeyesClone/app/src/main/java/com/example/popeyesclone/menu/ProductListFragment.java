package com.example.popeyesclone.menu;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.popeyesclone.R;
public class ProductListFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_product_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String categoryName = getArguments() != null
                ? getArguments().getString("category_name", "Sản phẩm")
                : "Sản phẩm";
        TextView titleTextView = view.findViewById(R.id.product_list_title);
        titleTextView.setText(categoryName);
        view.findViewById(R.id.product_list_close).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack()
        );
    }
}
