package com.gamezone.store.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.GameZoneApp;
import com.gamezone.store.R;
import com.gamezone.store.activities.ProductDetailActivity;
import com.gamezone.store.adapters.ProductAdapter;
import com.gamezone.store.models.Product;
import com.gamezone.store.services.ExchangeRateService;
import com.gamezone.store.services.FirebaseService;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment de productos favoritos del usuario.
 */
public class FavoritesFragment extends Fragment {

    private RecyclerView rvFavorites;
    private LinearLayout layoutEmpty;
    private ProductAdapter adapter;
    private double exchangeRate = 4000.0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);
        setupRecyclerView();
        loadExchangeRate();
        loadFavorites();

        // Ocultar toolbar (ya está en MainActivity)
        view.findViewById(R.id.btnBack).setVisibility(View.GONE);
    }

    private void initViews(View view) {
        rvFavorites = view.findViewById(R.id.rvFavorites);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(requireContext(), new ArrayList<>(), exchangeRate, product -> {
            Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
            intent.putExtra("productId", product.getId());
            startActivity(intent);
        });
        rvFavorites.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        rvFavorites.setAdapter(adapter);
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

        // Cargar todos los productos y filtrar favoritos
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
    public void onResume() {
        super.onResume();
        loadFavorites(); // Recargar al volver
    }
}
