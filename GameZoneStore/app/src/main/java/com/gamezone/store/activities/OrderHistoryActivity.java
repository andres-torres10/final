package com.gamezone.store.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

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
 * Pantalla de historial de pedidos del usuario.
 */
public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private LinearLayout layoutEmpty;
    private ProgressBar progressBar;

    private OrderAdapter adapter;
    private FirebaseService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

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
        adapter = new OrderAdapter(this, new ArrayList<>(), order -> {
            Toast.makeText(this, "Ver factura: " + order.getId(), Toast.LENGTH_SHORT).show();
            // Aquí podrías abrir un dialog o activity con los detalles
        });
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadOrders() {
        progressBar.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);

        firebaseService.getUserOrders(new FirebaseService.Callback<List<Order>>() {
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
                Toast.makeText(OrderHistoryActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
