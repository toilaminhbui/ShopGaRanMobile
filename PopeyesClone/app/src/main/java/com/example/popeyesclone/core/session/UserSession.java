package com.example.popeyesclone.core.session;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.popeyesclone.profile.User;

public class UserSession {

    private static final String PREF_NAME = "popeyes_user_session";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_AVATAR = "avatar";
    private static final String KEY_ROLE = "role";
    private static final String KEY_GENDER = "gender";
    private static final String KEY_BIRTHDAY = "birthday";

    private static UserSession instance;
    private SharedPreferences preferences;
    private Context appContext;

    private UserSession() {
    }

    public static synchronized UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    public void init(Context context) {
        if (preferences == null) {
            appContext = context.getApplicationContext();
            preferences = appContext
                    .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
    }

    public boolean isLoggedIn(Context context) {
        init(context);
        return getAccessToken(context) != null && !getAccessToken(context).trim().isEmpty();
    }

    public void saveLogin(Context context, User user, String accessToken, String refreshToken) {
        init(context);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_ACCESS_TOKEN, accessToken);
        editor.putString(KEY_REFRESH_TOKEN, refreshToken);
        if (user != null) {
            editor.putString(KEY_USER_ID, user.getId());
            editor.putString(KEY_FULL_NAME, user.getFullName());
            editor.putString(KEY_PHONE, user.getPhone());
            editor.putString(KEY_EMAIL, user.getEmail());
            editor.putString(KEY_AVATAR, user.getAvatar());
            editor.putString(KEY_ROLE, user.getRole());
            editor.putString(KEY_GENDER, user.getGender());
            editor.putString(KEY_BIRTHDAY, user.getBirthday());
        }
        editor.apply();
    }

    public String getAccessToken(Context context) {
        init(context);
        return preferences.getString(KEY_ACCESS_TOKEN, null);
    }

    public String getAccessToken() {
        if (preferences == null && appContext != null) {
            init(appContext);
        }
        return preferences == null ? null : preferences.getString(KEY_ACCESS_TOKEN, null);
    }

    public String getPhone(Context context) {
        init(context);
        return preferences.getString(KEY_PHONE, "");
    }

    public String getEmail(Context context) {
        init(context);
        return preferences.getString(KEY_EMAIL, "");
    }

    public String getRefreshToken(Context context) {
        init(context);
        return preferences.getString(KEY_REFRESH_TOKEN, null);
    }

    public String getRefreshToken() {
        if (preferences == null && appContext != null) {
            init(appContext);
        }
        return preferences == null ? null : preferences.getString(KEY_REFRESH_TOKEN, null);
    }

    public Context getAppContext() {
        return appContext;
    }

    public String getFullName(Context context) {
        init(context);
        return preferences.getString(KEY_FULL_NAME, "");
    }

    public String getGender(Context context) {
        init(context);
        return preferences.getString(KEY_GENDER, "");
    }

    public String getBirthday(Context context) {
        init(context);
        return preferences.getString(KEY_BIRTHDAY, "");
    }

    public void clear(Context context) {
        init(context);
        preferences.edit().clear().apply();
    }
}
