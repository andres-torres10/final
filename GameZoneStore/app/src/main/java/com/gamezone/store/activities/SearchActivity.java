package com.gamezone.store.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.R;
import com.gamezone.store.adapters.ProductAdapter;
import com.gamezone.store.models.Product;
import com.gamezone.store.services.ExchangeRateService;
import com.gamezone.store.services.FirebaseService;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de búsqueda de productos.
 */
public class SearchActivity extends AppCompatActivity {

    private TextInputEditText etSearch;
    private LinearLayout layoutCategories;
    private TextView tvResultCount;
    private RecyclerView rvResults;
    private LinearLayout layoutEmpty;

    private ProductAdapter adapter;
    private List<Product> allProducts = new ArrayList<>();
    private List<Product> filteredProducts = new ArrayList<>();
    private double exchangeRate = 4000.0;

    private String[] categories = {"Todos", "Mouse", "Teclados", "Audífonos", "Sillas Gamer",
                                   "Controles", "Gift Cards", "Accesorios", "Componentes PC"};
    private String selectedCategory = "Todos";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        initViews();
        setupRecyclerView();
        setupCategories();
        setupSearch();
        loadExchangeRate();
        loadProducts();
    }

    private void initViews() {
        etSearch         = findViewById(R.id.etSearch);
        layoutCategories = findViewById(R.id.layoutCategories);
        tvResultCount    = findViewById(R.id.tvResultCount);
        rvResults        = findViewById(R.id.rvResults);
        layoutEmpty      = findViewById(R.id.layoutEmpty);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        etSearch.requestFocus();
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(this, new ArrayList<>(), exchangeRate, product -> {
            Intent intent = new Intent(this, ProductDetailActivity.class);
            intent.putExtra("productId", product.getId());
            startActivity(intent);
        });
        rvResults.setLayoutManager(new GridLayoutManager(this, 2));
        rvResults.setAdapter(adapter);
    }

    private void setupCategories() {
        layoutCategories.removeAllViews();
        for (String category : categories) {
            Chip chip = new Chip(this);
            chip.setText(category);
            chip.setCheckable(true);
            chip.setChecked(category.equals(selectedCategory));
            chip.setChipBackgroundColorResource(R.color.card_dark);
            chip.setTextColor(getColor(R.color.text_primary));
            chip.setOnClickListener(v -> {
                selectedCategory = category;
                performSearch();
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

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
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
        FirebaseService.getInstance().getProducts(new FirebaseService.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> products) {
                allProducts = products;
                performSearch();
            }

            @Override
            public void onError(String message) {
                layoutEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private void performSearch() {
        String query = etSearch.getText() != null ?
            etSearch.getText().toString().trim().toLowerCase() : "";

        filteredProducts.clear();

        for (Product p : allProducts) {
            boolean matchesCategory = selectedCategory.equals("Todos") ||
                                     selectedCategory.equals(p.getCategory());
            boolean matchesQuery = query.isEmpty() ||
                                  p.getName().toLowerCase().contains(query) ||
                                  p.getDescription().toLowerCase().contains(query) ||
                                  p.getCategory().toLowerCase().contains(query);

            if (matchesCategory && matchesQuery) {
                filteredProducts.add(p);
            }
        }

        updateResults();
    }

    private void updateResults() {
        if (filteredProducts.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvResults.setVisibility(View.GONE);
            tvResultCount.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            rvResults.setVisibility(View.VISIBLE);
            tvResultCount.setVisibility(View.VISIBLE);
            tvResultCount.setText(filteredProducts.size() + " resultados");
            adapter.updateProducts(filteredProducts);
        }
    }
}
