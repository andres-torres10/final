package com.gamezone.store.models;

/**
 * Modelo de producto de la tienda.
 * Representa un producto almacenado en la coleccion "productos" de Firestore.
 */
public class Product {

    private String id;
    private String name;
    private double price;        // Precio en USD
    private String description;
    private String category;
    private String imageUrl;
    private int stock;
    private boolean available;
    private boolean featured;
    private long createdAt;

    // Constructor vacio requerido por Firestore
    public Product() {}

    public Product(String name, double price, String description,
                   String category, String imageUrl, int stock) {
        this.name = name;
        this.price = price;
        this.description = description;
        this.category = category;
        this.imageUrl = imageUrl;
        this.stock = stock;
        this.available = true;
        this.featured = false;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters y setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    /**
     * Retorna el precio convertido a pesos colombianos.
     * @param exchangeRate tasa de cambio USD/COP actual
     */
    public double getPriceCOP(double exchangeRate) {
        return price * exchangeRate;
    }

    /**
     * Formatea el precio en USD para mostrar en la UI.
     */
    public String getFormattedPrice() {
        return String.format("$%.2f USD", price);
    }

    /**
     * Formatea el precio en COP para mostrar en la UI.
     */
    public String getFormattedPriceCOP(double exchangeRate) {
        double cop = getPriceCOP(exchangeRate);
        return String.format("$%,.0f COP", cop);
    }
}
