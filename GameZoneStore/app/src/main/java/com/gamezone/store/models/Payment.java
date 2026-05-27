package com.gamezone.store.models;

/**
 * Modelo de pago.
 * Almacenado en la coleccion "pagos" de Firestore.
 */
public class Payment {

    private String id;
    private String orderId;
    private String userId;
    private String userEmail;
    private double amount;
    private String currency;
    private String method;       // "PayPal"
    private String paypalPaymentId;
    private String status;       // "completed", "failed", "pending"
    private long createdAt;

    // Constructor vacio requerido por Firestore
    public Payment() {}

    public Payment(String orderId, String userId, String userEmail,
                   double amount, String paypalPaymentId) {
        this.orderId = orderId;
        this.userId = userId;
        this.userEmail = userEmail;
        this.amount = amount;
        this.currency = "USD";
        this.method = "PayPal";
        this.paypalPaymentId = paypalPaymentId;
        this.status = "completed";
        this.createdAt = System.currentTimeMillis();
    }

    // Getters y setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String getPaypalPaymentId() { return paypalPaymentId; }
    public void setPaypalPaymentId(String paypalPaymentId) { this.paypalPaymentId = paypalPaymentId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getFormattedAmount() {
        return String.format("$%.2f %s", amount, currency);
    }
}
