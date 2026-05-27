package com.gamezone.store.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.gamezone.store.GameZoneApp;
import com.gamezone.store.R;
import com.gamezone.store.models.CartItem;
import com.gamezone.store.models.Product;
import com.gamezone.store.services.ExchangeRateService;
import com.gamezone.store.services.FirebaseService;

/**
 * Pantalla de detalle de un producto.
 * Muestra información completa y permite agregar al carrito.
 */
public class ProductDetailActivity extends AppCompatActivity {

    private ImageView imgProduct;
    private ImageButton btnBack, btnFavorite;
    private TextView tvCategory, tvStock, tvProductName, tvPrice, tvPriceCOP,
                     tvDescription, tvQuantity;
    private Button btnDecrease, btnIncrease, btnAddToCart, btnBuyNow;

    private Product product;
    private int quantity = 1;
    private double exchangeRate = 4000.0;
    private FirebaseService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        firebaseService = FirebaseService.getInstance();
        initViews();
        setupClickListeners();
        loadExchangeRate();

        String productId = getIntent().getStringExtra("productId");
        if (productId != null) {
            loadProduct(productId);
        } else {
            Toast.makeText(this, "Error: Producto no encontrado", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        imgProduct     = findViewById(R.id.imgProduct);
        btnBack        = findViewById(R.id.btnBack);
        btnFavorite    = findViewById(R.id.btnFavorite);
        tvCategory     = findViewById(R.id.tvCategory);
        tvStock        = findViewById(R.id.tvStock);
        tvProductName  = findViewById(R.id.tvProductName);
        tvPrice        = findViewById(R.id.tvPrice);
        tvPriceCOP     = findViewById(R.id.tvPriceCOP);
        tvDescription  = findViewById(R.id.tvDescription);
        tvQuantity     = findViewById(R.id.tvQuantity);
        btnDecrease    = findViewById(R.id.btnDecrease);
        btnIncrease    = findViewById(R.id.btnIncrease);
        btnAddToCart   = findViewById(R.id.btnAddToCart);
        btnBuyNow      = findViewById(R.id.btnBuyNow);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnDecrease.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQuantity.setText(String.valueOf(quantity));
            }
        });

        btnIncrease.setOnClickListener(v -> {
            if (product != null && quantity < product.getStock()) {
                quantity++;
                tvQuantity.setText(String.valueOf(quantity));
            } else {
                Toast.makeText(this, "Stock máximo alcanzado", Toast.LENGTH_SHORT).show();
            }
        });

        btnAddToCart.setOnClickListener(v -> addToCart());
        btnBuyNow.setOnClickListener(v -> buyNow());
    }

    private void loadExchangeRate() {
        ExchangeRateService.getInstance().getUsdToCopRate(new ExchangeRateService.RateCallback() {
            @Override
            public void onSuccess(double rate) {
                exchangeRate = rate;
                if (product != null) updatePrices();
            }

            @Override
            public void onError(String message) {
                // Usar tasa por defecto
            }
        });
    }

    private void loadProduct(String productId) {
        // Cargar todos los productos y buscar el específico
        firebaseService.getProducts(new FirebaseService.Callback<java.util.List<Product>>() {
            @Override
            public void onSuccess(java.util.List<Product> products) {
                for (Product p : products) {
                    if (p.getId().equals(productId)) {
                        product = p;
                        displayProduct();
                        return;
                    }
                }
                Toast.makeText(ProductDetailActivity.this,
                    "Producto no encontrado", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(ProductDetailActivity.this, message, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void displayProduct() {
        Glide.with(this)
            .load(product.getImageUrl())
            .placeholder(R.drawable.bg_image_placeholder)
            .into(imgProduct);

        tvCategory.setText(product.getCategory());
        tvProductName.setText(product.getName());
        tvDescription.setText(product.getDescription());

        // Stock
        if (product.getStock() > 0 && product.isAvailable()) {
            tvStock.setText(getString(R.string.in_stock) + " (" + product.getStock() + ")");
            tvStock.setTextColor(getColor(R.color.success));
            btnAddToCart.setEnabled(true);
            btnBuyNow.setEnabled(true);
        } else {
            tvStock.setText(R.string.out_of_stock);
            tvStock.setTextColor(getColor(R.color.error));
            btnAddToCart.setEnabled(false);
            btnBuyNow.setEnabled(false);
            btnAddToCart.setAlpha(0.5f);
            btnBuyNow.setAlpha(0.5f);
        }

        updatePrices();
        updateFavoriteButton();
    }

    private void updatePrices() {
        tvPrice.setText(product.getFormattedPrice());
        tvPriceCOP.setText(product.getFormattedPriceCOP(exchangeRate));
    }

    private void updateFavoriteButton() {
        boolean isFav = GameZoneApp.getInstance().isFavorite(product.getId());
        btnFavorite.setColorFilter(getColor(isFav ? R.color.error : R.color.text_muted));

        btnFavorite.setOnClickListener(v -> {
            boolean nowFav = GameZoneApp.getInstance().toggleFavorite(product.getId());
            btnFavorite.setColorFilter(getColor(nowFav ? R.color.error : R.color.text_muted));
            Toast.makeText(this,
                nowFav ? R.string.added_to_favorites : R.string.removed_from_favorites,
                Toast.LENGTH_SHORT).show();
        });
    }

    private void addToCart() {
        CartItem item = new CartItem(
            firebaseService.getCurrentUser().getUid(),
            product, quantity);

        firebaseService.addToCart(item, new FirebaseService.VoidCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(ProductDetailActivity.this,
                    R.string.product_added_cart, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(ProductDetailActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void buyNow() {
        // Agregar al carrito y luego ir al checkout
        CartItem item = new CartItem(
            firebaseService.getCurrentUser().getUid(),
            product, quantity);

        firebaseService.addToCart(item, new FirebaseService.VoidCallback() {
            @Override
            public void onSuccess() {
                Intent intent = new Intent(ProductDetailActivity.this, CheckoutActivity.class);
                startActivity(intent);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(ProductDetailActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
