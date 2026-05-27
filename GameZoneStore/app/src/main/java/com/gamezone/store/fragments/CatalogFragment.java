package com.gamezone.store.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.R;
import com.gamezone.store.activities.ProductDetailActivity;
import com.gamezone.store.adapters.ProductAdapter;
import com.gamezone.store.models.Product;
import com.gamezone.store.services.ExchangeRateService;
import com.gamezone.store.services.FirebaseService;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment del catálogo completo de productos.
 * Permite filtrar por categorías.
 */
public class CatalogFragment extends Fragment {

    private LinearLayout layoutCategories;
    private RecyclerView rvProducts;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty;

    private ProductAdapter adapter;
    private List<Product> allProducts = new ArrayList<>();
    private double exchangeRate = 4000.0;

    private String[] categories = {"Todos", "Mouse", "Teclados", "Audífonos", "Sillas Gamer",
                                   "Controles", "Gift Cards", "Accesorios", "Componentes PC"};
    private String selectedCategory = "Todos";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);
        setupRecyclerView();
        setupCategories();
        loadExchangeRate();
        loadProducts();
    }

    private void initViews(View view) {
        layoutCategories = view.findViewById(R.id.layoutCategories);
        rvProducts       = view.findViewById(R.id.rvProducts);
        progressBar      = view.findViewById(R.id.progressBar);
        layoutEmpty      = view.findViewById(R.id.layoutEmpty);

        // Ocultar elementos que no se usan en catalog
        view.findViewById(R.id.layoutExchangeRate).setVisibility(View.GONE);
        view.findViewById(R.id.tilSearch).setVisibility(View.GONE);
        view.findViewById(R.id.rvFeaturedProducts).setVisibility(View.GONE);
        view.findViewById(R.id.tvSeeAll).setVisibility(View.GONE);
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(requireContext(), new ArrayList<>(), exchangeRate, product -> {
            Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
            intent.putExtra("productId", product.getId());
            startActivity(intent);
        });
        rvProducts.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        rvProducts.setAdapter(adapter);
    }

    private void setupCategories() {
        layoutCategories.removeAllViews();
        for (String category : categories) {
            Chip chip = new Chip(requireContext());
            chip.setText(category);
            chip.setCheckable(true);
            chip.setChecked(category.equals(selectedCategory));
            chip.setChipBackgroundColorResource(R.color.card_dark);
            chip.setTextColor(getResources().getColor(R.color.text_primary, null));
            chip.setOnClickListener(v -> {
                selectedCategory = category;
                filterByCategory(category);
                updateCategoryChips();
            });
            layoutCategories.addView(chip);
        }
    }

    private void updateCategoryChips() {
        for (int i = 0; i < layoutCategories.getChildCount(); i++) {
            Chip chip = (Chip) layoutCategories.getChildAt(i);
            chip.setChecked(chip.getText().toString().equals(selectedCategory));
        }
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

    private void loadProducts() {
        progressBar.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);

        FirebaseService.getInstance().getProducts(new FirebaseService.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> products) {
                progressBar.setVisibility(View.GONE);
                allProducts = products;

                if (products.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                } else {
                    filterByCategory(selectedCategory);
                }
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                layoutEmpty.setVisibility(View.VISIBLE);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterByCategory(String category) {
        if (category.equals("Todos")) {
            adapter.updateProducts(allProducts);
        } else {
            List<Product> filtered = new ArrayList<>();
            for (Product p : allProducts) {
                if (category.equals(p.getCategory())) {
                    filtered.add(p);
                }
            }
            adapter.updateProducts(filtered);
        }
    }
}
