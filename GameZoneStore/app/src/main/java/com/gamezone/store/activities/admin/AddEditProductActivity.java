package com.gamezone.store.activities.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.gamezone.store.R;
import com.gamezone.store.models.Product;
import com.gamezone.store.services.FirebaseService;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

/**
 * Pantalla para agregar o editar un producto (admin).
 */
public class AddEditProductActivity extends AppCompatActivity {

    private static final String[] CATEGORIES = {
        "Mouse", "Teclados", "Audífonos", "Sillas Gamer",
        "Controles", "Gift Cards", "Accesorios", "Componentes PC"
    };

    private TextView tvTitle;
    private ImageView imgProductPreview;
    private TextInputLayout tilName, tilPrice, tilDescription, tilStock, tilImageUrl;
    private TextInputEditText etName, etPrice, etDescription, etStock, etImageUrl;
    private AutoCompleteTextView spinnerCategory;
    private SwitchMaterial switchAvailable;
    private Button btnSave;
    private ProgressBar progressBar;

    private FirebaseService firebaseService;
    private Product editingProduct = null; // null = modo agregar
    private String productId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        firebaseService = FirebaseService.getInstance();
        productId = getIntent().getStringExtra("productId");

        initViews();
        setupCategorySpinner();
        setupClickListeners();
        setupImagePreview();

        if (productId != null) {
            // Modo edición
            tvTitle.setText(getString(R.string.edit_product));
            loadProduct(productId);
        } else {
            // Modo agregar
            tvTitle.setText(getString(R.string.add_product));
        }
    }

    private void initViews() {
        tvTitle          = findViewById(R.id.tvTitle);
        imgProductPreview = findViewById(R.id.imgProductPreview);
        tilName          = findViewById(R.id.tilName);
        tilPrice         = findViewById(R.id.tilPrice);
        tilDescription   = findViewById(R.id.tilDescription);
        tilStock         = findViewById(R.id.tilStock);
        tilImageUrl      = findViewById(R.id.tilImageUrl);
        etName           = findViewById(R.id.etName);
        etPrice          = findViewById(R.id.etPrice);
        etDescription    = findViewById(R.id.etDescription);
        etStock          = findViewById(R.id.etStock);
        etImageUrl       = findViewById(R.id.etImageUrl);
        spinnerCategory  = findViewById(R.id.spinnerCategory);
        switchAvailable  = findViewById(R.id.switchAvailable);
        btnSave          = findViewById(R.id.btnSave);
        progressBar      = findViewById(R.id.progressBar);
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, android.R.layout.simple_dropdown_item_1line, CATEGORIES);
        spinnerCategory.setAdapter(adapter);
        spinnerCategory.setText(CATEGORIES[0], false);
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveProduct());
    }

    private void setupImagePreview() {
        // Actualizar preview cuando cambia la URL
        etImageUrl.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String url = getText(etImageUrl);
                if (!url.isEmpty()) {
                    Glide.with(this)
                        .load(url)
                        .placeholder(R.drawable.bg_image_placeholder)
                        .into(imgProductPreview);
                }
            }
        });
    }

    private void loadProduct(String id) {
        setLoading(true);
        firebaseService.getAllProducts(new FirebaseService.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> products) {
                setLoading(false);
                for (Product p : products) {
                    if (p.getId().equals(id)) {
                        editingProduct = p;
                        populateFields(p);
                        return;
                    }
                }
                Toast.makeText(AddEditProductActivity.this,
                    "Producto no encontrado", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(AddEditProductActivity.this, message, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void populateFields(Product product) {
        etName.setText(product.getName());
        etPrice.setText(String.valueOf(product.getPrice()));
        etDescription.setText(product.getDescription());
        etStock.setText(String.valueOf(product.getStock()));
        etImageUrl.setText(product.getImageUrl());
        spinnerCategory.setText(product.getCategory(), false);
        switchAvailable.setChecked(product.isAvailable());

        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(this)
                .load(product.getImageUrl())
                .placeholder(R.drawable.bg_image_placeholder)
                .into(imgProductPreview);
        }
    }

    private void saveProduct() {
        // Limpiar errores
        tilName.setError(null);
        tilPrice.setError(null);
        tilDescription.setError(null);
        tilStock.setError(null);

        String name        = getText(etName);
        String priceStr    = getText(etPrice);
        String description = getText(etDescription);
        String stockStr    = getText(etStock);
        String imageUrl    = getText(etImageUrl);
        String category    = spinnerCategory.getText().toString().trim();
        boolean available  = switchAvailable.isChecked();

        // Validaciones
        if (name.isEmpty()) {
            tilName.setError(getString(R.string.error_empty_field));
            return;
        }
        if (priceStr.isEmpty()) {
            tilPrice.setError(getString(R.string.error_empty_field));
            return;
        }
        if (description.isEmpty()) {
            tilDescription.setError(getString(R.string.error_empty_field));
            return;
        }
        if (stockStr.isEmpty()) {
            tilStock.setError(getString(R.string.error_empty_field));
            return;
        }

        double price;
        int stock;
        try {
            price = Double.parseDouble(priceStr);
            stock = Integer.parseInt(stockStr);
        } catch (NumberFormatException e) {
            tilPrice.setError("Valor numérico inválido");
            return;
        }

        setLoading(true);

        if (editingProduct == null) {
            // Crear nuevo producto
            Product newProduct = new Product(name, price, description, category, imageUrl, stock);
            newProduct.setAvailable(available);

            firebaseService.addProduct(newProduct, new FirebaseService.VoidCallback() {
                @Override
                public void onSuccess() {
                    setLoading(false);
                    Toast.makeText(AddEditProductActivity.this,
                        "Producto agregado exitosamente", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String message) {
                    setLoading(false);
                    Toast.makeText(AddEditProductActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Actualizar producto existente
            editingProduct.setName(name);
            editingProduct.setPrice(price);
            editingProduct.setDescription(description);
            editingProduct.setCategory(category);
            editingProduct.setImageUrl(imageUrl);
            editingProduct.setStock(stock);
            editingProduct.setAvailable(available);

            firebaseService.updateProduct(editingProduct, new FirebaseService.VoidCallback() {
                @Override
                public void onSuccess() {
                    setLoading(false);
                    Toast.makeText(AddEditProductActivity.this,
                        "Producto actualizado exitosamente", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String message) {
                    setLoading(false);
                    Toast.makeText(AddEditProductActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void setLoading(boolean loading) {
        btnSave.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setAlpha(loading ? 0.6f : 1f);
    }
}
