package com.gamezone.store.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.GameZoneApp;
import com.gamezone.store.R;
import com.gamezone.store.adapters.ProductAdapter;
import com.gamezone.store.models.Product;
import com.gamezone.store.services.ExchangeRateService;
import com.gamezone.store.services.FirebaseService;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de productos favoritos.
 */
public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView rvFavorites;
    private LinearLayout layoutEmpty;
    private ProductAdapter adapter;
    private double exchangeRate = 4000.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadExchangeRate();
        loadFavorites();
    }

    private void initViews() {
        rvFavorites = findViewById(R.id.rvFavorites);
        layoutEmpty = findViewById(R.id.layoutEmpty);
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(this, new ArrayList<>(), exchangeRate, product -> {
            Intent intent = new Intent(this, ProductDetailActivity.class);
            intent.putExtra("productId", product.getId());
            startActivity(intent);
        });
        rvFavorites.setLayoutManager(new GridLayoutManager(this, 2));
        rvFavorites.setAdapter(adapter);
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadExchangeRate() {
        ExchangeRateService.getInstance().getUsdToCopRate(new ExchangeRateService.RateCallback() {
            @Override
            public void onSuccess(double rate) {
                exchangeRate = rate;
                adapter.updateExchangeRate(rate);
            }

            @Override
            public void onError(String message) {
                // Usar tasa por defecto
            }
        });
    }

    private void loadFavorites() {
        List<String> favoriteIds = GameZoneApp.getInstance().getFavoriteIds();

        if (favoriteIds.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvFavorites.setVisibility(View.GONE);
            return;
        }

        FirebaseService.getInstance().getProducts(new FirebaseService.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> allProducts) {
                List<Product> favorites = new ArrayList<>();
                for (Product p : allProducts) {
                    if (favoriteIds.contains(p.getId())) {
                        favorites.add(p);
                    }
                }

                if (favorites.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    rvFavorites.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    rvFavorites.setVisibility(View.VISIBLE);
                    adapter.updateProducts(favorites);
                }
            }

            @Override
            public void onError(String message) {
                layoutEmpty.setVisibility(View.VISIBLE);
                rvFavorites.setVisibility(View.GONE);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }
}
