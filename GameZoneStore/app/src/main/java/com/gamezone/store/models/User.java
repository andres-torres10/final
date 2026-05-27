package com.gamezone.store.models;

/**
 * Modelo de usuario de la aplicacion.
 * Representa un usuario registrado en Firebase Authentication y Firestore.
 */
public class User {

    private String uid;
    private String fullName;
    private String email;
    private String phone;
    private String role;         // "user" o "admin"
    private String photoUrl;
    private long createdAt;
    private boolean active;

    // Constructor vacio requerido por Firestore
    public User() {}

    public User(String uid, String fullName, String email, String phone) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = "user";
        this.active = true;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters y setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isAdmin() { return "admin".equals(role); }
}
