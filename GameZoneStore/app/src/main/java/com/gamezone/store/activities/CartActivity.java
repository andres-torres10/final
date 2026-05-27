package com.gamezone.store.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.R;
import com.gamezone.store.adapters.CartAdapter;
import com.gamezone.store.models.CartItem;
import com.gamezone.store.services.FirebaseService;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla del carrito de compras.
 * Muestra items, permite modificar cantidades y proceder al checkout.
 */
public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCartItems;
    private LinearLayout layoutEmpty, layoutSummary;
    private TextView tvItemCount, tvSubtotal, tvTax, tvShipping, tvTotal;
    private Button btnCheckout, btnContinueShopping;

    private CartAdapter adapter;
    private List<CartItem> cartItems = new ArrayList<>();
    private FirebaseService firebaseService;

    private static final double TAX_RATE = 0.19; // IVA 19%
    private static final double SHIPPING_COST = 0.0; // Envío gratis

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        firebaseService = FirebaseService.getInstance();
        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadCartItems();
    }

    private void initViews() {
        rvCartItems         = findViewById(R.id.rvCartItems);
        layoutEmpty         = findViewById(R.id.layoutEmpty);
        layoutSummary       = findViewById(R.id.layoutSummary);
        tvItemCount         = findViewById(R.id.tvItemCount);
        tvSubtotal          = findViewById(R.id.tvSubtotal);
        tvTax               = findViewById(R.id.tvTax);
        tvShipping          = findViewById(R.id.tvShipping);
        tvTotal             = findViewById(R.id.tvTotal);
        btnCheckout         = findViewById(R.id.btnCheckout);
        btnContinueShopping = findViewById(R.id.btnContinueShopping);
    }

    private void setupRecyclerView() {
        adapter = new CartAdapter(this, cartItems, new CartAdapter.OnCartItemListener() {
            @Override
            public void onQuantityChanged(CartItem item, int newQuantity) {
                updateItemQuantity(item, newQuantity);
            }

            @Override
            public void onRemoveItem(CartItem item) {
                removeItem(item);
            }
        });
        rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        rvCartItems.setAdapter(adapter);
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnCheckout.setOnClickListener(v -> {
            Intent intent = new Intent(this, CheckoutActivity.class);
            startActivity(intent);
        });

        btnContinueShopping.setOnClickListener(v -> finish());
    }

    private void loadCartItems() {
        firebaseService.getCartItems(new FirebaseService.Callback<List<CartItem>>() {
            @Override
            public void onSuccess(List<CartItem> items) {
                cartItems = items;
                adapter.updateItems(items);
                updateUI();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(CartActivity.this, message, Toast.LENGTH_SHORT).show();
                updateUI();
            }
        });
    }

    private void updateItemQuantity(CartItem item, int newQuantity) {
        firebaseService.updateCartItemQuantity(item.getId(), newQuantity,
            new FirebaseService.VoidCallback() {
                @Override
                public void onSuccess() {
                    item.setQuantity(newQuantity);
                    adapter.notifyDataSetChanged();
                    updateSummary();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(CartActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void removeItem(CartItem item) {
        firebaseService.removeFromCart(item.getId(), new FirebaseService.VoidCallback() {
            @Override
            public void onSuccess() {
                cartItems.remove(item);
                adapter.updateItems(cartItems);
                updateUI();
                Toast.makeText(CartActivity.this,
                    R.string.product_removed_cart, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(CartActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI() {
        if (cartItems.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvCartItems.setVisibility(View.GONE);
            layoutSummary.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            rvCartItems.setVisibility(View.VISIBLE);
            layoutSummary.setVisibility(View.VISIBLE);
            updateSummary();
        }
    }

    private void updateSummary() {
        double subtotal = 0;
        for (CartItem item : cartItems) {
            subtotal += item.getSubtotal();
        }

        double tax = subtotal * TAX_RATE;
        double total = subtotal + tax + SHIPPING_COST;

        tvItemCount.setText(cartItems.size() + " " + getString(R.string.items_in_cart));
        tvSubtotal.setText(String.format("$%.2f USD", subtotal));
        tvTax.setText(String.format("$%.2f USD", tax));
        tvShipping.setText(SHIPPING_COST == 0 ? getString(R.string.free_shipping) :
                          String.format("$%.2f USD", SHIPPING_COST));
        tvTotal.setText(String.format("$%.2f USD", total));
    }
}
