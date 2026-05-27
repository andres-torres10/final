package com.gamezone.store.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.R;
import com.gamezone.store.activities.ProductDetailActivity;
import com.gamezone.store.adapters.ProductAdapter;
import com.gamezone.store.models.Product;
import com.gamezone.store.services.ExchangeRateService;
import com.gamezone.store.services.FirebaseService;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment principal - Inicio.
 * Muestra tasa de cambio, categorias, productos destacados y todos los productos.
 */
public class HomeFragment extends Fragment {

    private TextView tvExchangeRate, tvLastUpdate;
    private LinearLayout layoutCategories;
    private RecyclerView rvFeaturedProducts, rvProducts;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty;
    private TextInputEditText etSearch;

    private ProductAdapter featuredAdapter, productsAdapter;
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
        setupRecyclerViews();
        setupCategories();
        loadExchangeRate();
        loadProducts();
    }

    private void initViews(View view) {
        tvExchangeRate       = view.findViewById(R.id.tvExchangeRate);
        tvLastUpdate         = view.findViewById(R.id.tvLastUpdate);
        layoutCategories     = view.findViewById(R.id.layoutCategories);
        rvFeaturedProducts   = view.findViewById(R.id.rvFeaturedProducts);
        rvProducts           = view.findViewById(R.id.rvProducts);
        progressBar          = view.findViewById(R.id.progressBar);
        layoutEmpty          = view.findViewById(R.id.layoutEmpty);
        etSearch             = view.findViewById(R.id.etSearch);

        etSearch.setOnClickListener(v -> {
            // Abrir SearchActivity
            startActivity(new Intent(requireContext(), com.gamezone.store.activities.SearchActivity.class));
        });
    }

    private void setupRecyclerViews() {
        // Featured products (horizontal)
        featuredAdapter = new ProductAdapter(requireContext(), new ArrayList<>(), exchangeRate, product -> {
            Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
            intent.putExtra("productId", product.getId());
            startActivity(intent);
        });
        rvFeaturedProducts.setLayoutManager(
            new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvFeaturedProducts.setAdapter(featuredAdapter);

        // All products (grid)
        productsAdapter = new ProductAdapter(requireContext(), new ArrayList<>(), exchangeRate, product -> {
            Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
            intent.putExtra("productId", product.getId());
            startActivity(intent);
        });
        rvProducts.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        rvProducts.setAdapter(productsAdapter);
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
                tvExchangeRate.setText(ExchangeRateService.formatRate(rate));
                tvLastUpdate.setText("Actualizado");
                // Actualizar adapters con nueva tasa
                featuredAdapter.updateExchangeRate(rate);
                productsAdapter.updateExchangeRate(rate);
            }

            @Override
            public void onError(String message) {
                tvExchangeRate.setText("1 USD = $4,000 COP (aprox)");
                tvLastUpdate.setText("Sin conexión");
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
                    // Productos destacados (primeros 5)
                    List<Product> featured = products.size() > 5 ?
                        products.subList(0, 5) : products;
                    featuredAdapter.updateProducts(featured);

                    // Todos los productos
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
            productsAdapter.updateProducts(allProducts);
        } else {
            List<Product> filtered = new ArrayList<>();
            for (Product p : allProducts) {
                if (category.equals(p.getCategory())) {
                    filtered.add(p);
                }
            }
            productsAdapter.updateProducts(filtered);
        }
    }
}
