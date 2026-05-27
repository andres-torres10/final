package com.gamezone.store.models;

/**
 * Modelo de item en el carrito de compras.
 * Almacenado en la coleccion "carrito" de Firestore.
 */
public class CartItem {

    private String id;
    private String userId;
    private String productId;
    private String productName;
    private String productImage;
    private String category;
    private double price;
    private int quantity;
    private long addedAt;

    // Constructor vacio requerido por Firestore
    public CartItem() {}

    public CartItem(String userId, Product product, int quantity) {
        this.userId = userId;
        this.productId = product.getId();
        this.productName = product.getName();
        this.productImage = product.getImageUrl();
        this.category = product.getCategory();
        this.price = product.getPrice();
        this.quantity = quantity;
        this.addedAt = System.currentTimeMillis();
    }

    // Getters y setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getProductImage() { return productImage; }
    public void setProductImage(String productImage) { this.productImage = productImage; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public long getAddedAt() { return addedAt; }
    public void setAddedAt(long addedAt) { this.addedAt = addedAt; }

    /** Retorna el subtotal de este item (precio x cantidad) */
    public double getSubtotal() {
        return price * quantity;
    }

    public String getFormattedPrice() {
        return String.format("$%.2f USD", price);
    }

    public String getFormattedSubtotal() {
        return String.format("$%.2f USD", getSubtotal());
    }
}
