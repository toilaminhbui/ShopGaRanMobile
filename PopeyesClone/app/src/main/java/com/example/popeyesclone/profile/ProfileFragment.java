package com.example.popeyesclone.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.popeyesclone.core.network.ApiService;
import com.example.popeyesclone.core.network.RetrofitClient;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.example.popeyesclone.core.session.UserSession;
import com.example.popeyesclone.R;
public class ProfileFragment extends Fragment {

    private EditText nameEditText;
    private EditText phoneEditText;
    private EditText emailEditText;
    private RadioGroup genderRadioGroup;
    private RadioButton maleRadioButton;
    private RadioButton femaleRadioButton;
    private Spinner daySpinner;
    private Spinner monthSpinner;
    private Spinner yearSpinner;
    private TextView saveButton;
    private View backButton;

    private List<String> daysList;
    private List<String> monthsList;
    private List<String> yearsList;

    private ApiService apiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        apiService = RetrofitClient.getApiService();

        // Bind views
        backButton = view.findViewById(R.id.profile_back_button);
        nameEditText = view.findViewById(R.id.profile_name_edit_text);
        phoneEditText = view.findViewById(R.id.profile_phone_edit_text);
        emailEditText = view.findViewById(R.id.profile_email_edit_text);
        genderRadioGroup = view.findViewById(R.id.profile_gender_radio_group);
        maleRadioButton = view.findViewById(R.id.profile_gender_male);
        femaleRadioButton = view.findViewById(R.id.profile_gender_female);
        daySpinner = view.findViewById(R.id.profile_birthday_day);
        monthSpinner = view.findViewById(R.id.profile_birthday_month);
        yearSpinner = view.findViewById(R.id.profile_birthday_year);
        saveButton = view.findViewById(R.id.profile_save_button);

        // Set up Spinners
        setupSpinners();

        // Populate fields from Session
        loadUserData();

        // Back action
        backButton.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        // Save action
        saveButton.setOnClickListener(v -> saveProfileChanges());
    }

    private void setupSpinners() {
        // Days: 1 to 31
        daysList = new ArrayList<>();
        for (int i = 1; i <= 31; i++) {
            daysList.add(String.valueOf(i));
        }
        ArrayAdapter<String> dayAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, daysList);
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        daySpinner.setAdapter(dayAdapter);

        // Months: 1 to 12
        monthsList = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            monthsList.add(String.valueOf(i));
        }
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, monthsList);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        monthSpinner.setAdapter(monthAdapter);

        // Years: Current down to 1900
        yearsList = new ArrayList<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = currentYear; i >= 1900; i--) {
            yearsList.add(String.valueOf(i));
        }
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, yearsList);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        yearSpinner.setAdapter(yearAdapter);
    }

    private void loadUserData() {
        UserSession session = UserSession.getInstance();

        nameEditText.setText(session.getFullName(requireContext()));
        phoneEditText.setText(session.getPhone(requireContext()));
        emailEditText.setText(session.getEmail(requireContext()));

        // Gender pre-fill
        String gender = session.getGender(requireContext());
        if ("Female".equalsIgnoreCase(gender)) {
            femaleRadioButton.setChecked(true);
        } else {
            maleRadioButton.setChecked(true); // Default
        }

        // Birthday pre-fill
        String birthdayStr = session.getBirthday(requireContext());
        if (birthdayStr != null && !birthdayStr.trim().isEmpty()) {
            try {
                // Try parsing ISO formats with/without milliseconds in UTC
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date date = null;
                try {
                    date = sdf.parse(birthdayStr);
                } catch (Exception e) {
                    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
                    sdf2.setTimeZone(TimeZone.getTimeZone("UTC"));
                    date = sdf2.parse(birthdayStr);
                }

                if (date != null) {
                    Calendar cal = Calendar.getInstance(TimeZone.getDefault()); // Local timezone
                    cal.setTime(date);

                    int day = cal.get(Calendar.DAY_OF_MONTH);
                    int month = cal.get(Calendar.MONTH) + 1; // 0-indexed
                    int year = cal.get(Calendar.YEAR);

                    // Preselect in Spinners
                    int dayIndex = daysList.indexOf(String.valueOf(day));
                    if (dayIndex >= 0) daySpinner.setSelection(dayIndex);

                    int monthIndex = monthsList.indexOf(String.valueOf(month));
                    if (monthIndex >= 0) monthSpinner.setSelection(monthIndex);

                    int yearIndex = yearsList.indexOf(String.valueOf(year));
                    if (yearIndex >= 0) yearSpinner.setSelection(yearIndex);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            // Default select e.g., 1st Jan 2000
            int defaultYearIndex = yearsList.indexOf("2000");
            if (defaultYearIndex >= 0) {
                yearSpinner.setSelection(defaultYearIndex);
            }
        }
    }

    private void saveProfileChanges() {
        String fullName = nameEditText.getText().toString().trim();
        if (fullName.isEmpty()) {
            Toast.makeText(requireContext(), "Vui lòng nhập họ và tên", Toast.LENGTH_SHORT).show();
            return;
        }

        String gender = femaleRadioButton.isChecked() ? "Female" : "Male";
        String day = daySpinner.getSelectedItem().toString();
        String month = monthSpinner.getSelectedItem().toString();
        String year = yearSpinner.getSelectedItem().toString();

        // Disable UI controls to prevent duplicate submit
        setUIEnabled(false);
        saveButton.setText("Đang lưu...");

        // Build request body parts
        RequestBody nameBody = RequestBody.create(MediaType.parse("multipart/form-data"), fullName);
        RequestBody genderBody = RequestBody.create(MediaType.parse("multipart/form-data"), gender);
        RequestBody dayBody = RequestBody.create(MediaType.parse("multipart/form-data"), day);
        RequestBody monthBody = RequestBody.create(MediaType.parse("multipart/form-data"), month);
        RequestBody yearBody = RequestBody.create(MediaType.parse("multipart/form-data"), year);

        apiService.updateProfile(nameBody, genderBody, dayBody, monthBody, yearBody).enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(@NonNull Call<ProfileResponse> call, @NonNull Response<ProfileResponse> response) {
                if (!isAdded()) return;

                setUIEnabled(true);
                saveButton.setText("Lưu thay đổi");

                if (response.isSuccessful() && response.body() != null) {
                    ProfileResponse profileRes = response.body();
                    User updatedUser = profileRes.getData();
                    if (updatedUser != null) {
                        // Update local UserSession
                        UserSession session = UserSession.getInstance();
                        String accessToken = session.getAccessToken(requireContext());
                        String refreshToken = session.getRefreshToken(requireContext());
                        session.saveLogin(requireContext(), updatedUser, accessToken, refreshToken);

                        Toast.makeText(requireContext(), "Cập nhật thông tin thành công", Toast.LENGTH_SHORT).show();

                        // Navigate back
                        Navigation.findNavController(requireView()).navigateUp();
                    } else {
                        Toast.makeText(requireContext(), "Không thể nhận diện dữ liệu phản hồi", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(requireContext(), "Lỗi: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ProfileResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;

                setUIEnabled(true);
                saveButton.setText("Lưu thay đổi");
                Toast.makeText(requireContext(), "Lỗi mạng: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setUIEnabled(boolean enabled) {
        nameEditText.setEnabled(enabled);
        maleRadioButton.setEnabled(enabled);
        femaleRadioButton.setEnabled(enabled);
        daySpinner.setEnabled(enabled);
        monthSpinner.setEnabled(enabled);
        yearSpinner.setEnabled(enabled);
        saveButton.setEnabled(enabled);
        backButton.setEnabled(enabled);
    }
}
