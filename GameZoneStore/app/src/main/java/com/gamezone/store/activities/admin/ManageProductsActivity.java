package com.gamezone.store.activities.admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.R;
import com.gamezone.store.models.Product;
import com.gamezone.store.services.FirebaseService;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de gestión de productos (admin).
 * Permite ver, agregar, editar y eliminar productos.
 */
public class ManageProductsActivity extends AppCompatActivity {

    private RecyclerView rvProducts;
    private ProgressBar progressBar;
    private FloatingActionButton fabAddProduct;
    private TextInputEditText etSearch;

    private com.gamezone.store.adapters.ProductAdminAdapter adapter;
    private List<Product> allProducts = new ArrayList<>();
    private FirebaseService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_products);

        firebaseService = FirebaseService.getInstance();
        initViews();
        setupRecyclerView();
        setupClickListeners();
        setupSearch();
        loadProducts();
    }

    private void initViews() {
        rvProducts     = findViewById(R.id.rvProducts);
        progressBar    = findViewById(R.id.progressBar);
        fabAddProduct  = findViewById(R.id.fabAddProduct);
        etSearch       = findViewById(R.id.etSearch);
    }

    private void setupRecyclerView() {
        adapter = new com.gamezone.store.adapters.ProductAdminAdapter(this, allProducts,
            new com.gamezone.store.adapters.ProductAdminAdapter.OnProductAdminListener() {
                @Override
                public void onEdit(Product product) {
                    Intent intent = new Intent(ManageProductsActivity.this,
                        AddEditProductActivity.class);
                    intent.putExtra("productId", product.getId());
                    startActivity(intent);
                }

                @Override
                public void onDelete(Product product) {
                    showDeleteDialog(product);
                }
            });
        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        rvProducts.setAdapter(adapter);
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        fabAddProduct.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditProductActivity.class);
            startActivity(intent);
        });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadProducts() {
        progressBar.setVisibility(View.VISIBLE);

        firebaseService.getAllProducts(new FirebaseService.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> products) {
                progressBar.setVisibility(View.GONE);
                allProducts = products;
                adapter.updateProducts(products);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ManageProductsActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterProducts(String query) {
        if (query.isEmpty()) {
            adapter.updateProducts(allProducts);
            return;
        }

        List<Product> filtered = new ArrayList<>();
        String lowerQuery = query.toLowerCase();

        for (Product p : allProducts) {
            if (p.getName().toLowerCase().contains(lowerQuery) ||
                p.getCategory().toLowerCase().contains(lowerQuery)) {
                filtered.add(p);
            }
        }

        adapter.updateProducts(filtered);
    }

    private void showDeleteDialog(Product product) {
        new AlertDialog.Builder(this)
            .setTitle("Eliminar producto")
            .setMessage("¿Estás seguro de eliminar " + product.getName() + "?")
            .setPositiveButton("Eliminar", (dialog, which) -> deleteProduct(product))
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private void deleteProduct(Product product) {
        firebaseService.deleteProduct(product.getId(), new FirebaseService.VoidCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(ManageProductsActivity.this,
                    "Producto eliminado", Toast.LENGTH_SHORT).show();
                loadProducts();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(ManageProductsActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }
}
