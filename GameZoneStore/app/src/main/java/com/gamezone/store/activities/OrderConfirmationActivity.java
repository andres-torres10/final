package com.gamezone.store.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.gamezone.store.R;
import com.gamezone.store.utils.DateUtils;

/**
 * Pantalla de confirmación de pedido exitoso.
 */
public class OrderConfirmationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_confirmation);

        String orderId = getIntent().getStringExtra("orderId");
        double total = getIntent().getDoubleExtra("total", 0);

        TextView tvOrderId = findViewById(R.id.tvOrderId);
        TextView tvOrderDate = findViewById(R.id.tvOrderDate);
        TextView tvOrderTotal = findViewById(R.id.tvOrderTotal);
        TextView tvOrderStatus = findViewById(R.id.tvOrderStatus);
        Button btnViewInvoice = findViewById(R.id.btnViewInvoice);
        Button btnContinueShopping = findViewById(R.id.btnContinueShopping);

        tvOrderId.setText("#" + (orderId != null ? orderId.substring(0, 8) : ""));
        tvOrderDate.setText(DateUtils.formatDate(System.currentTimeMillis()));
        tvOrderTotal.setText(String.format("$%.2f USD", total));
        tvOrderStatus.setText(R.string.status_pending);

        btnViewInvoice.setOnClickListener(v -> {
            Intent intent = new Intent(this, OrderHistoryActivity.class);
            startActivity(intent);
            finish();
        });

        btnContinueShopping.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        // Evitar volver al checkout
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}
