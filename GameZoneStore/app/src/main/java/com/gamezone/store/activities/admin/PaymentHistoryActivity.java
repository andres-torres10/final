package com.gamezone.store.activities.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.R;
import com.gamezone.store.adapters.PaymentAdapter;
import com.gamezone.store.models.Payment;
import com.gamezone.store.services.FirebaseService;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de historial de pagos (admin).
 */
public class PaymentHistoryActivity extends AppCompatActivity {

    private RecyclerView rvPayments;
    private ProgressBar progressBar;
    private PaymentAdapter adapter;
    private FirebaseService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_history);

        firebaseService = FirebaseService.getInstance();
        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadPayments();
    }

    private void initViews() {
        rvPayments  = findViewById(R.id.rvPayments);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupRecyclerView() {
        adapter = new PaymentAdapter(this, new ArrayList<>());
        rvPayments.setLayoutManager(new LinearLayoutManager(this));
        rvPayments.setAdapter(adapter);
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadPayments() {
        progressBar.setVisibility(View.VISIBLE);

        firebaseService.getAllPayments(new FirebaseService.Callback<List<Payment>>() {
            @Override
            public void onSuccess(List<Payment> payments) {
                progressBar.setVisibility(View.GONE);
                adapter.updatePayments(payments);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(PaymentHistoryActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
