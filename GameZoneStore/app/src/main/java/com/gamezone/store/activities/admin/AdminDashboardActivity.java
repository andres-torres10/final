package com.gamezone.store.activities.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.gamezone.store.R;
import com.gamezone.store.activities.LoginActivity;
import com.gamezone.store.models.Order;
import com.gamezone.store.models.Payment;
import com.gamezone.store.models.Product;
import com.gamezone.store.models.User;
import com.gamezone.store.services.FirebaseService;

import java.util.List;

/**
 * Dashboard del administrador.
 * Muestra estadísticas y accesos rápidos a gestión.
 */
public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvTotalSales, tvTotalOrders, tvTotalUsers, tvTotalProducts;
    private Button btnManageProducts, btnManageOrders, btnManageUsers, btnPaymentHistory, btnLogout;

    private FirebaseService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        firebaseService = FirebaseService.getInstance();

        // Verificar que el usuario sea admin
        firebaseService.getCurrentUserData(new FirebaseService.Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!user.isAdmin()) {
                    Toast.makeText(AdminDashboardActivity.this,
                        "Acceso denegado", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onError(String message) {
                finish();
            }
        });

        initViews();
        setupClickListeners();
        loadStatistics();
    }

    private void initViews() {
        tvTotalSales    = findViewById(R.id.tvTotalSales);
        tvTotalOrders   = findViewById(R.id.tvTotalOrders);
        tvTotalUsers    = findViewById(R.id.tvTotalUsers);
        tvTotalProducts = findViewById(R.id.tvTotalProducts);
        btnManageProducts = findViewById(R.id.btnManageProducts);
        btnManageOrders   = findViewById(R.id.btnManageOrders);
        btnManageUsers    = findViewById(R.id.btnManageUsers);
        btnPaymentHistory = findViewById(R.id.btnPaymentHistory);
        btnLogout         = findViewById(R.id.btnLogout);
    }

    private void setupClickListeners() {
        btnManageProducts.setOnClickListener(v ->
            startActivity(new Intent(this, ManageProductsActivity.class)));

        btnManageOrders.setOnClickListener(v ->
            startActivity(new Intent(this, ManageOrdersActivity.class)));

        btnManageUsers.setOnClickListener(v ->
            startActivity(new Intent(this, ManageUsersActivity.class)));

        btnPaymentHistory.setOnClickListener(v ->
            startActivity(new Intent(this, PaymentHistoryActivity.class)));

        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void loadStatistics() {
        // Cargar ventas totales
        firebaseService.getAllPayments(new FirebaseService.Callback<List<Payment>>() {
            @Override
            public void onSuccess(List<Payment> payments) {
                double total = 0;
                for (Payment p : payments) {
                    total += p.getAmount();
                }
                tvTotalSales.setText(String.format("$%.2f", total));
            }

            @Override
            public void onError(String message) {
                tvTotalSales.setText("$0");
            }
        });

        // Cargar total de pedidos
        firebaseService.getAllOrders(new FirebaseService.Callback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> orders) {
                tvTotalOrders.setText(String.valueOf(orders.size()));
            }

            @Override
            public void onError(String message) {
                tvTotalOrders.setText("0");
            }
        });

        // Cargar total de usuarios
        firebaseService.getAllUsers(new FirebaseService.Callback<List<User>>() {
            @Override
            public void onSuccess(List<User> users) {
                tvTotalUsers.setText(String.valueOf(users.size()));
            }

            @Override
            public void onError(String message) {
                tvTotalUsers.setText("0");
            }
        });

        // Cargar total de productos
        firebaseService.getAllProducts(new FirebaseService.Callback<List<Product>>() {
            @Override
            public void onSuccess(List<Product> products) {
                int active = 0;
                for (Product p : products) {
                    if (p.isAvailable()) active++;
                }
                tvTotalProducts.setText(String.valueOf(active));
            }

            @Override
            public void onError(String message) {
                tvTotalProducts.setText("0");
            }
        });
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Cerrar sesión")
            .setMessage("¿Estás seguro de que quieres cerrar sesión?")
            .setPositiveButton("Sí", (dialog, which) -> {
                firebaseService.logout();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }
}
