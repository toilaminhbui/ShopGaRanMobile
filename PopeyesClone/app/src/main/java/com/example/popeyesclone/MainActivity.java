package com.example.popeyesclone;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import androidx.annotation.NonNull;
import com.example.popeyesclone.core.network.RetrofitClient;

import com.example.popeyesclone.cart.CartManager;
import com.example.popeyesclone.cart.CartResponse;
import com.example.popeyesclone.core.session.UserSession;
public class MainActivity extends AppCompatActivity implements CartManager.CartCountListener {

    private MaterialCardView floatingCartButton;
    private TextView cartBadgeText;
    private NavController navController;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        UserSession.getInstance().init(this);
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        getWindow().setStatusBarColor(Color.WHITE);
        new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);
        setContentView(R.layout.activity_main);

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        floatingCartButton = findViewById(R.id.floating_cart_button);
        cartBadgeText = findViewById(R.id.cart_badge_text);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            NavigationUI.setupWithNavController(bottomNavigationView, navController);
            setupFloatingCartButton();
        }

        CartManager.getInstance().addListener(this);
        onCartCountChanged(CartManager.getInstance().getItemCount());
        loadCartFromServerIfLoggedIn();
    }

    private void setupFloatingCartButton() {
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int destinationId = destination.getId();
            boolean shouldShowCart = destinationId == R.id.homeFragment
                    || destinationId == R.id.menuFragment
                    || destinationId == R.id.promotionFragment
                    || destinationId == R.id.promotionDetailFragment;
            floatingCartButton.setVisibility(shouldShowCart ? View.VISIBLE : View.GONE);

            boolean shouldShowBottomNavigation = destinationId != R.id.cartFragment;
            bottomNavigationView.setVisibility(shouldShowBottomNavigation ? View.VISIBLE : View.GONE);
        });

        floatingCartButton.setOnClickListener(v -> {
            if (navController.getCurrentDestination() == null
                    || navController.getCurrentDestination().getId() != R.id.cartFragment) {
                navController.navigate(R.id.action_global_cartFragment);
            }
        });
    }

    @Override
    public void onCartCountChanged(int itemCount) {
        cartBadgeText.setText(String.valueOf(itemCount));
    }

    private void loadCartFromServerIfLoggedIn() {
        if (UserSession.getInstance().isLoggedIn(this)) {
            RetrofitClient.getApiService().getCart().enqueue(new retrofit2.Callback<com.example.popeyesclone.cart.CartResponse>() {
                @Override
                public void onResponse(@NonNull retrofit2.Call<com.example.popeyesclone.cart.CartResponse> call,
                                       @NonNull retrofit2.Response<com.example.popeyesclone.cart.CartResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                        CartManager.getInstance().replaceWithServerCart(response.body().getData());
                    }
                }

                @Override
                public void onFailure(@NonNull retrofit2.Call<com.example.popeyesclone.cart.CartResponse> call, @NonNull Throwable t) {
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        CartManager.getInstance().removeListener(this);
        super.onDestroy();
    }
}
