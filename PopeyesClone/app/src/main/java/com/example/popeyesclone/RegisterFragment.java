package com.example.popeyesclone;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.popeyesclone.model.RegisterRequest;
import com.example.popeyesclone.model.RegisterResponse;
import com.example.popeyesclone.network.RetrofitClient;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterFragment extends Fragment {

    private EditText phoneEditText;
    private EditText fullNameEditText;
    private EditText emailEditText;
    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private Call<RegisterResponse> registerCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_register, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        phoneEditText = view.findViewById(R.id.register_phone_edit_text);
        fullNameEditText = view.findViewById(R.id.register_full_name_edit_text);
        emailEditText = view.findViewById(R.id.register_email_edit_text);
        passwordEditText = view.findViewById(R.id.register_password_edit_text);
        confirmPasswordEditText = view.findViewById(R.id.register_confirm_password_edit_text);
        view.findViewById(R.id.register_submit_button).setOnClickListener(v -> submitRegister());
    }

    private void submitRegister() {
        String phone = phoneEditText.getText().toString().trim();
        String fullName = fullNameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        if (phone.isEmpty() || fullName.isEmpty()
                || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showToast("Vui lòng nhập đầy đủ thông tin");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Email không hợp lệ");
            return;
        }
        if (!password.equals(confirmPassword)) {
            showToast("Mật khẩu nhập lại không khớp");
            return;
        }

        RegisterRequest request = new RegisterRequest(fullName, email, phone, password, "Other", null);
        registerCall = RetrofitClient.getApiService().register(request);
        registerCall.enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(@NonNull Call<RegisterResponse> call,
                                   @NonNull Response<RegisterResponse> response) {
                if (response.code() == 201 && response.body() != null) {
                    showToast("Đăng ký thành công");
                    if (getActivity() instanceof AuthActivity) {
                        ((AuthActivity) getActivity()).showLoginTab();
                    }
                    return;
                }
                showToast(getErrorMessage(response, "Đăng ký thất bại"));
            }

            @Override
            public void onFailure(@NonNull Call<RegisterResponse> call, @NonNull Throwable t) {
                if (!call.isCanceled()) {
                    showToast("Lỗi đăng ký: " + t.getMessage());
                }
            }
        });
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
    public void onDestroyView() {
        if (registerCall != null) {
            registerCall.cancel();
        }
        super.onDestroyView();
    }
}
