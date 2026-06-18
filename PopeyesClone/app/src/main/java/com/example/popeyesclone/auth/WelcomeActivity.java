package com.example.popeyesclone.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.Window;

import androidx.appcompat.app.AppCompatActivity;

import com.example.popeyesclone.MainActivity;
import com.example.popeyesclone.core.session.UserSession;
import com.example.popeyesclone.R;
public class WelcomeActivity extends AppCompatActivity {

    public static final String EXTRA_AUTH_TAB = "auth_tab";
    public static final int TAB_LOGIN = 0;
    public static final int TAB_REGISTER = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        UserSession.getInstance().init(this);
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.setStatusBarColor(getResources().getColor(R.color.popeyes_orange));

        if (UserSession.getInstance().isLoggedIn(this)) {
            openMain();
            return;
        }

        setContentView(R.layout.activity_welcome);
        findViewById(R.id.welcome_login_button).setOnClickListener(v -> openAuth(TAB_LOGIN));
        findViewById(R.id.welcome_register_button).setOnClickListener(v -> openAuth(TAB_REGISTER));
        findViewById(R.id.welcome_skip_button).setOnClickListener(v -> openMain());
    }

    private void openAuth(int tab) {
        Intent intent = new Intent(this, AuthActivity.class);
        intent.putExtra(EXTRA_AUTH_TAB, tab);
        startActivity(intent);
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
