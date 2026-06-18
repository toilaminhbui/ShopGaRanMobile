package com.example.popeyesclone.more;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.popeyesclone.auth.WelcomeActivity;
import com.example.popeyesclone.cart.CartManager;
import com.example.popeyesclone.core.session.UserSession;
import com.example.popeyesclone.R;
public class MoreFragment extends Fragment {

    private TextView authTextView;
    private View authItemView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_more, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authTextView = view.findViewById(R.id.more_auth_text);
        authItemView = view.findViewById(R.id.more_item_auth);

        setupAuthButton();
        setupPlaceholderItems(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh auth state in case they log in and return
        setupAuthButton();
    }

    private void setupAuthButton() {
        UserSession session = UserSession.getInstance();
        boolean isLoggedIn = session.isLoggedIn(requireContext());

        if (isLoggedIn) {
            authTextView.setText("ĐĂNG XUẤT");
            authItemView.setOnClickListener(v -> showLogoutConfirmationDialog());
        } else {
            authTextView.setText("ĐĂNG NHẬP");
            authItemView.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), WelcomeActivity.class);
                startActivity(intent);
            });
        }
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất khỏi tài khoản?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    // Clear user session & local cart
                    UserSession.getInstance().clear(requireContext());
                    CartManager.getInstance().clear();
                    
                    Toast.makeText(requireContext(), "Đăng xuất thành công", Toast.LENGTH_SHORT).show();

                    // Restart flow at WelcomeActivity
                    Intent intent = new Intent(requireContext(), WelcomeActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void setupPlaceholderItems(View view) {
        // Account Info
        view.findViewById(R.id.more_item_account).setOnClickListener(v -> {
            UserSession session = UserSession.getInstance();
            if (session.isLoggedIn(requireContext())) {
                Navigation.findNavController(v).navigate(R.id.profileFragment);
            } else {
                Toast.makeText(requireContext(), "Vui lòng đăng nhập để xem thông tin tài khoản", Toast.LENGTH_SHORT).show();
            }
        });

        // Other development placeholders
        View.OnClickListener devPlaceholder = v -> 
                Toast.makeText(requireContext(), "Tính năng đang được phát triển", Toast.LENGTH_SHORT).show();

        view.findViewById(R.id.more_item_voucher).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.voucherFragment)
        );
        view.findViewById(R.id.more_item_about).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.aboutFragment)
        );
        view.findViewById(R.id.more_item_stores).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.storeFragment)
        );
        view.findViewById(R.id.more_item_support).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.supportFragment)
        );
        view.findViewById(R.id.more_item_policies).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.policiesFragment)
        );
    }
}
