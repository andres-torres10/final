package com.gamezone.store.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.R;
import com.gamezone.store.adapters.CartAdapter;
import com.gamezone.store.models.CartItem;
import com.gamezone.store.models.Order;
import com.gamezone.store.models.Payment;
import com.gamezone.store.services.FirebaseService;
import com.google.android.material.textfield.TextInputEditText;
import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PayPalService;
import com.paypal.android.sdk.payments.PaymentActivity;
import com.paypal.android.sdk.payments.PaymentConfirmation;

import org.json.JSONException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de checkout con integración de PayPal.
 * IMPORTANTE: Reemplaza PAYPAL_CLIENT_ID con tu Client ID del sandbox.
 */
public class CheckoutActivity extends AppCompatActivity {

    // Client ID de PayPal Sandbox
    private static final String PAYPAL_CLIENT_ID = "AQUMX6F1hvwuq4dk4JJzw5qSsRkwmQmwtSyNfs8pR0MajY3PLRCLdvkP5XMspyUowlwWfEaCq2j9g65g";

    private static final int PAYPAL_REQUEST_CODE = 7171;
    private static final double TAX_RATE = 0.19;
    private static final double SHIPPING_COST = 0.0;

    private RecyclerView rvOrderItems;
    private TextView tvSubtotal, tvTax, tvShipping, tvTotal;
    private TextInputEditText etAddress, etCity, etZip;
    private Button btnPayWithPayPal;

    private List<CartItem> cartItems = new ArrayList<>();
    private FirebaseService firebaseService;
    private double subtotal, tax, total;

    private PayPalConfiguration paypalConfig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        firebaseService = FirebaseService.getInstance();
        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadCartItems();
        initPayPal();
    }

    private void initViews() {
        rvOrderItems      = findViewById(R.id.rvOrderItems);
        tvSubtotal        = findViewById(R.id.tvSubtotal);
        tvTax             = findViewById(R.id.tvTax);
        tvShipping        = findViewById(R.id.tvShipping);
        tvTotal           = findViewById(R.id.tvTotal);
        etAddress         = findViewById(R.id.etAddress);
        etCity            = findViewById(R.id.etCity);
        etZip             = findViewById(R.id.etZip);
        btnPayWithPayPal  = findViewById(R.id.btnPayWithPayPal);
    }

    private void setupRecyclerView() {
        CartAdapter adapter = new CartAdapter(this, cartItems, new CartAdapter.OnCartItemListener() {
            @Override
            public void onQuantityChanged(CartItem item, int newQuantity) {
                // No permitir cambios en checkout
            }

            @Override
            public void onRemoveItem(CartItem item) {
                // No permitir eliminar en checkout
            }
        });
        rvOrderItems.setLayoutManager(new LinearLayoutManager(this));
        rvOrderItems.setAdapter(adapter);
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnPayWithPayPal.setOnClickListener(v -> processPayment());
    }

    private void loadCartItems() {
        firebaseService.getCartItems(new FirebaseService.Callback<List<CartItem>>() {
            @Override
            public void onSuccess(List<CartItem> items) {
                if (items.isEmpty()) {
                    Toast.makeText(CheckoutActivity.this,
                        "El carrito está vacío", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                cartItems = items;
                calculateTotals();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(CheckoutActivity.this, message, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void calculateTotals() {
        subtotal = 0;
        for (CartItem item : cartItems) {
            subtotal += item.getSubtotal();
        }
        tax = subtotal * TAX_RATE;
        total = subtotal + tax + SHIPPING_COST;

        tvSubtotal.setText(String.format("$%.2f USD", subtotal));
        tvTax.setText(String.format("$%.2f USD", tax));
        tvShipping.setText(SHIPPING_COST == 0 ? getString(R.string.free_shipping) :
                          String.format("$%.2f USD", SHIPPING_COST));
        tvTotal.setText(String.format("$%.2f USD", total));
    }

    private void initPayPal() {
        paypalConfig = new PayPalConfiguration()
            .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX) // Cambiar a PRODUCTION en producción
            .clientId(PAYPAL_CLIENT_ID);

        Intent intent = new Intent(this, PayPalService.class);
        intent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, paypalConfig);
        startService(intent);
    }

    private void processPayment() {
        // Validar dirección
        String address = getText(etAddress);
        String city = getText(etCity);
        String zip = getText(etZip);

        if (address.isEmpty() || city.isEmpty() || zip.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos de dirección", Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear pago de PayPal
        PayPalPayment payment = new PayPalPayment(
            new BigDecimal(String.valueOf(total)),
            "USD",
            "GameZone Store - Pedido",
            PayPalPayment.PAYMENT_INTENT_SALE);

        Intent intent = new Intent(this, PaymentActivity.class);
        intent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, paypalConfig);
        intent.putExtra(PaymentActivity.EXTRA_PAYMENT, payment);
        startActivityForResult(intent, PAYPAL_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PAYPAL_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                PaymentConfirmation confirmation = data.getParcelableExtra(
                    PaymentActivity.EXTRA_RESULT_CONFIRMATION);

                if (confirmation != null) {
                    try {
                        String paymentId = confirmation.toJSONObject()
                            .getJSONObject("response")
                            .getString("id");

                        createOrder(paymentId);
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error al procesar pago", Toast.LENGTH_SHORT).show();
                    }
                }
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Toast.makeText(this, "Pago cancelado", Toast.LENGTH_SHORT).show();
            } else if (resultCode == PaymentActivity.RESULT_EXTRAS_INVALID) {
                Toast.makeText(this, "Configuración de pago inválida", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void createOrder(String paymentId) {
        String address = getText(etAddress);
        String city = getText(etCity);
        String zip = getText(etZip);

        Order order = new Order(
            firebaseService.getCurrentUser().getUid(),
            firebaseService.getCurrentUser().getEmail(),
            cartItems, subtotal, tax, SHIPPING_COST,
            address, city, zip);
        order.setPaymentId(paymentId);

        firebaseService.createOrder(order, new FirebaseService.Callback<String>() {
            @Override
            public void onSuccess(String orderId) {
                // Guardar pago
                Payment payment = new Payment(orderId,
                    firebaseService.getCurrentUser().getUid(),
                    firebaseService.getCurrentUser().getEmail(),
                    total, paymentId);

                firebaseService.savePayment(payment, new FirebaseService.VoidCallback() {
                    @Override
                    public void onSuccess() {
                        // Vaciar carrito
                        firebaseService.clearCart(new FirebaseService.VoidCallback() {
                            @Override
                            public void onSuccess() {
                                // Ir a confirmación
                                Intent intent = new Intent(CheckoutActivity.this,
                                    OrderConfirmationActivity.class);
                                intent.putExtra("orderId", orderId);
                                intent.putExtra("total", total);
                                startActivity(intent);
                                finish();
                            }

                            @Override
                            public void onError(String message) {
                                // Ignorar error al vaciar carrito
                                Intent intent = new Intent(CheckoutActivity.this,
                                    OrderConfirmationActivity.class);
                                intent.putExtra("orderId", orderId);
                                intent.putExtra("total", total);
                                startActivity(intent);
                                finish();
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(CheckoutActivity.this,
                            "Pedido creado pero error al guardar pago", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String message) {
                Toast.makeText(CheckoutActivity.this,
                    "Error al crear pedido: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    @Override
    protected void onDestroy() {
        stopService(new Intent(this, PayPalService.class));
        super.onDestroy();
    }
}
