package com.gamezone.store.activities.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.R;
import com.gamezone.store.adapters.OrderAdapter;
import com.gamezone.store.models.Order;
import com.gamezone.store.services.FirebaseService;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de gestión de pedidos (admin).
 * Muestra todos los pedidos y permite cambiar su estado.
 */
public class ManageOrdersActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private LinearLayout layoutEmpty;
    private ProgressBar progressBar;

    private OrderAdapter adapter;
    private FirebaseService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_orders);

        firebaseService = FirebaseService.getInstance();
        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadOrders();
    }

    private void initViews() {
        rvOrders    = findViewById(R.id.rvOrders);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupRecyclerView() {
        adapter = new OrderAdapter(this, new ArrayList<>(), order -> showOrderOptions(order));
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadOrders() {
        progressBar.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);

        firebaseService.getAllOrders(new FirebaseService.Callback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> orders) {
                progressBar.setVisibility(View.GONE);
                if (orders.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    rvOrders.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    rvOrders.setVisibility(View.VISIBLE);
                    adapter.updateOrders(orders);
                }
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                layoutEmpty.setVisibility(View.VISIBLE);
                Toast.makeText(ManageOrdersActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showOrderOptions(Order order) {
        String[] statuses = {
            Order.STATUS_PENDING,
            Order.STATUS_PROCESSING,
            Order.STATUS_SHIPPED,
            Order.STATUS_DELIVERED,
            Order.STATUS_CANCELLED
        };

        new AlertDialog.Builder(this)
            .setTitle("Pedido #" + order.getId().substring(0, 8))
            .setItems(statuses, (dialog, which) -> {
                String newStatus = statuses[which];
                updateOrderStatus(order, newStatus);
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    private void updateOrderStatus(Order order, String newStatus) {
        firebaseService.updateOrderStatus(order.getId(), newStatus,
            new FirebaseService.VoidCallback() {
                @Override
                public void onSuccess() {
                    Toast.makeText(ManageOrdersActivity.this,
                        "Estado actualizado a: " + newStatus, Toast.LENGTH_SHORT).show();
                    loadOrders();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(ManageOrdersActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
    }
}
