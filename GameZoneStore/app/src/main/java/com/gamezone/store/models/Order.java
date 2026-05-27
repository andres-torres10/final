package com.gamezone.store.models;

import java.util.List;

/**
 * Modelo de pedido.
 * Almacenado en la coleccion "pedidos" de Firestore.
 */
public class Order {

    // Estados posibles del pedido
    public static final String STATUS_PENDING    = "Pendiente";
    public static final String STATUS_PROCESSING = "Procesando";
    public static final String STATUS_SHIPPED    = "Enviado";
    public static final String STATUS_DELIVERED  = "Entregado";
    public static final String STATUS_CANCELLED  = "Cancelado";

    private String id;
    private String userId;
    private String userEmail;
    private List<CartItem> items;
    private double subtotal;
    private double tax;
    private double shipping;
    private double total;
    private String status;
    private String address;
    private String city;
    private String zipCode;
    private String paymentId;       // ID de transaccion PayPal
    private String paymentMethod;
    private long createdAt;

    // Constructor vacio requerido por Firestore
    public Order() {}

    public Order(String userId, String userEmail, List<CartItem> items,
                 double subtotal, double tax, double shipping,
                 String address, String city, String zipCode) {
        this.userId = userId;
        this.userEmail = userEmail;
        this.items = items;
        this.subtotal = subtotal;
        this.tax = tax;
        this.shipping = shipping;
        this.total = subtotal + tax + shipping;
        this.address = address;
        this.city = city;
        this.zipCode = zipCode;
        this.status = STATUS_PENDING;
        this.paymentMethod = "PayPal";
        this.createdAt = System.currentTimeMillis();
    }

    // Getters y setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getTax() { return tax; }
    public void setTax(double tax) { this.tax = tax; }

    public double getShipping() { return shipping; }
    public void setShipping(double shipping) { this.shipping = shipping; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getFormattedTotal() {
        return String.format("$%.2f USD", total);
    }

    /** Retorna un resumen de los productos del pedido para mostrar en listas */
    public String getProductsSummary() {
        if (items == null || items.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(items.get(i).getProductName())
              .append(" x").append(items.get(i).getQuantity());
        }
        return sb.toString();
    }
}
