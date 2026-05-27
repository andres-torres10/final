package com.gamezone.store.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.gamezone.store.R;
import com.gamezone.store.fragments.CatalogFragment;
import com.gamezone.store.fragments.FavoritesFragment;
import com.gamezone.store.fragments.HomeFragment;
import com.gamezone.store.fragments.ProfileFragment;
import com.gamezone.store.services.FirebaseService;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Actividad principal con navegacion inferior.
 * Contiene los fragments: Home, Catalogo, Carrito, Favoritos, Perfil.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    private TextView             tvCartBadge;
    private ImageButton          btnSearch, btnCart;

    private int cartItemCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Verificar autenticacion
        if (!FirebaseService.getInstance().isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        initViews();
        setupBottomNavigation();
        setupToolbarButtons();

        // Cargar fragment inicial
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }
    }

    private void initViews() {
        bottomNavigation = findViewById(R.id.bottomNavigation);
        tvCartBadge      = findViewById(R.id.tvCartBadge);
        btnSearch        = findViewById(R.id.btnSearch);
        btnCart          = findViewById(R.id.btnCart);
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (id == R.id.nav_catalog) {
                fragment = new CatalogFragment();
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(this, CartActivity.class));
                return false;
            } else if (id == R.id.nav_favorites) {
                fragment = new FavoritesFragment();
            } else if (id == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    private void setupToolbarButtons() {
        btnSearch.setOnClickListener(v ->
            startActivity(new Intent(this, SearchActivity.class)));

        btnCart.setOnClickListener(v ->
            startActivity(new Intent(this, CartActivity.class)));
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
            .beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit();
    }

    /** Actualiza el badge del carrito en el toolbar */
    public void updateCartBadge(int count) {
        cartItemCount = count;
        if (count > 0) {
            tvCartBadge.setVisibility(View.VISIBLE);
            tvCartBadge.setText(count > 99 ? "99+" : String.valueOf(count));
        } else {
            tvCartBadge.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCartCount();
    }

    private void loadCartCount() {
        FirebaseService.getInstance().getCartItems(new FirebaseService.Callback<java.util.List<com.gamezone.store.models.CartItem>>() {
            @Override
            public void onSuccess(java.util.List<com.gamezone.store.models.CartItem> items) {
                updateCartBadge(items.size());
            }

            @Override
            public void onError(String message) {
                // Ignorar error silenciosamente
            }
        });
    }
}
