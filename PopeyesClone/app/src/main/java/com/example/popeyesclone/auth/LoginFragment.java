package com.example.popeyesclone.auth;

import android.content.Intent;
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

import com.example.popeyesclone.core.network.RetrofitClient;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.example.popeyesclone.MainActivity;
import com.example.popeyesclone.core.session.UserSession;
import com.example.popeyesclone.R;
public class LoginFragment extends Fragment {

    private EditText emailEditText;
    private EditText passwordEditText;
    private Call<LoginResponse> loginCall;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        emailEditText = view.findViewById(R.id.login_email_edit_text);
        passwordEditText = view.findViewById(R.id.login_password_edit_text);
        view.findViewById(R.id.login_submit_button).setOnClickListener(v -> submitLogin());
    }

    private void submitLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        if (email.isEmpty() || password.isEmpty()) {
            showToast("Vui lòng nhập email và mật khẩu");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Email không hợp lệ");
            return;
        }

        loginCall = RetrofitClient.getApiService().login(new LoginRequest(email, password));
        loginCall.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(@NonNull Call<LoginResponse> call,
                                   @NonNull Response<LoginResponse> response) {
                if (!response.isSuccessful() || response.body() == null || response.body().getData() == null) {
                    showToast(getErrorMessage(response, "Đăng nhập thất bại"));
                    return;
                }
                LoginResponse.Data data = response.body().getData();
                String accessToken = data.getTokens() != null ? data.getTokens().getAccessToken() : null;
                String refreshToken = data.getTokens() != null ? data.getTokens().getRefreshToken() : null;
                UserSession.getInstance().saveLogin(requireContext(), data.getUser(), accessToken, refreshToken);
                Intent intent = new Intent(requireContext(), MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }

            @Override
            public void onFailure(@NonNull Call<LoginResponse> call, @NonNull Throwable t) {
                if (!call.isCanceled()) {
                    showToast("Lỗi đăng nhập: " + t.getMessage());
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
        if (loginCall != null) {
            loginCall.cancel();
        }
        super.onDestroyView();
    }
}
