package com.gamezone.store.services;

import com.gamezone.store.models.CartItem;
import com.gamezone.store.models.Order;
import com.gamezone.store.models.Payment;
import com.gamezone.store.models.Product;
import com.gamezone.store.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio centralizado para todas las operaciones con Firebase.
 * Maneja autenticacion (FirebaseAuth) y base de datos (Firestore).
 */
public class FirebaseService {

    // Nombres de colecciones en Firestore
    public static final String COL_USERS    = "usuarios";
    public static final String COL_PRODUCTS = "productos";
    public static final String COL_CART     = "carrito";
    public static final String COL_ORDERS   = "pedidos";
    public static final String COL_PAYMENTS = "pagos";

    private static FirebaseService instance;
    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    // Interfaces de callback genericas
    public interface Callback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    public interface VoidCallback {
        void onSuccess();
        void onError(String message);
    }

    private FirebaseService() {
        auth = FirebaseAuth.getInstance();
        db   = FirebaseFirestore.getInstance();
    }

    public static FirebaseService getInstance() {
        if (instance == null) {
            instance = new FirebaseService();
        }
        return instance;
    }

    // ─────────────────────────────────────────────
    // AUTENTICACION
    // ─────────────────────────────────────────────

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    public void logout() {
        auth.signOut();
    }

    /** Registra un nuevo usuario con email y contrasena */
    public void register(String email, String password, User userData, VoidCallback callback) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> {
                FirebaseUser firebaseUser = result.getUser();
                if (firebaseUser == null) {
                    callback.onError("Error al crear usuario");
                    return;
                }
                // Enviar correo de verificacion
                firebaseUser.sendEmailVerification();

                // Guardar datos adicionales en Firestore
                userData.setUid(firebaseUser.getUid());
                db.collection(COL_USERS)
                  .document(firebaseUser.getUid())
                  .set(userData)
                  .addOnSuccessListener(v -> callback.onSuccess())
                  .addOnFailureListener(e -> callback.onError(e.getMessage()));
            })
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Inicia sesion con email y contrasena */
    public void login(String email, String password, VoidCallback callback) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> callback.onSuccess())
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Envia correo de recuperacion de contrasena */
    public void sendPasswordReset(String email, VoidCallback callback) {
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener(v -> callback.onSuccess())
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // ─────────────────────────────────────────────
    // USUARIOS
    // ─────────────────────────────────────────────

    /** Obtiene los datos del usuario actual desde Firestore */
    public void getCurrentUserData(Callback<User> callback) {
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            callback.onError("No hay usuario autenticado");
            return;
        }
        db.collection(COL_USERS)
          .document(firebaseUser.getUid())
          .get()
          .addOnSuccessListener(doc -> {
              if (doc.exists()) {
                  User user = doc.toObject(User.class);
                  callback.onSuccess(user);
              } else {
                  callback.onError("Usuario no encontrado");
              }
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Actualiza los datos del perfil del usuario */
    public void updateUserProfile(User user, VoidCallback callback) {
        db.collection(COL_USERS)
          .document(user.getUid())
          .set(user)
          .addOnSuccessListener(v -> callback.onSuccess())
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Obtiene todos los usuarios (solo admin) */
    public void getAllUsers(Callback<List<User>> callback) {
        db.collection(COL_USERS)
          .orderBy("createdAt", Query.Direction.DESCENDING)
          .get()
          .addOnSuccessListener(snapshot -> {
              List<User> users = new ArrayList<>();
              for (DocumentSnapshot doc : snapshot.getDocuments()) {
                  User user = doc.toObject(User.class);
                  if (user != null) users.add(user);
              }
              callback.onSuccess(users);
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // ─────────────────────────────────────────────
    // PRODUCTOS
    // ─────────────────────────────────────────────

    /** Obtiene todos los productos disponibles */
    public void getProducts(Callback<List<Product>> callback) {
        db.collection(COL_PRODUCTS)
          .whereEqualTo("available", true)
          .orderBy("createdAt", Query.Direction.DESCENDING)
          .get()
          .addOnSuccessListener(snapshot -> {
              List<Product> products = parseProducts(snapshot);
              callback.onSuccess(products);
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Obtiene todos los productos (admin, incluye no disponibles) */
    public void getAllProducts(Callback<List<Product>> callback) {
        db.collection(COL_PRODUCTS)
          .orderBy("createdAt", Query.Direction.DESCENDING)
          .get()
          .addOnSuccessListener(snapshot -> {
              List<Product> products = parseProducts(snapshot);
              callback.onSuccess(products);
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Obtiene productos destacados */
    public void getFeaturedProducts(Callback<List<Product>> callback) {
        db.collection(COL_PRODUCTS)
          .whereEqualTo("featured", true)
          .whereEqualTo("available", true)
          .get()
          .addOnSuccessListener(snapshot -> {
              List<Product> products = parseProducts(snapshot);
              callback.onSuccess(products);
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Obtiene productos por categoria */
    public void getProductsByCategory(String category, Callback<List<Product>> callback) {
        db.collection(COL_PRODUCTS)
          .whereEqualTo("category", category)
          .whereEqualTo("available", true)
          .get()
          .addOnSuccessListener(snapshot -> {
              List<Product> products = parseProducts(snapshot);
              callback.onSuccess(products);
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Agrega un nuevo producto (admin) */
    public void addProduct(Product product, VoidCallback callback) {
        db.collection(COL_PRODUCTS)
          .add(product)
          .addOnSuccessListener(ref -> {
              product.setId(ref.getId());
              ref.update("id", ref.getId())
                 .addOnSuccessListener(v -> callback.onSuccess())
                 .addOnFailureListener(e -> callback.onError(e.getMessage()));
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Actualiza un producto existente (admin) */
    public void updateProduct(Product product, VoidCallback callback) {
        db.collection(COL_PRODUCTS)
          .document(product.getId())
          .set(product)
          .addOnSuccessListener(v -> callback.onSuccess())
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Elimina un producto (admin) */
    public void deleteProduct(String productId, VoidCallback callback) {
        db.collection(COL_PRODUCTS)
          .document(productId)
          .delete()
          .addOnSuccessListener(v -> callback.onSuccess())
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    private List<Product> parseProducts(QuerySnapshot snapshot) {
        List<Product> products = new ArrayList<>();
        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            Product p = doc.toObject(Product.class);
            if (p != null) {
                p.setId(doc.getId());
                products.add(p);
            }
        }
        return products;
    }

    // ─────────────────────────────────────────────
    // CARRITO
    // ─────────────────────────────────────────────

    /** Obtiene los items del carrito del usuario actual */
    public void getCartItems(Callback<List<CartItem>> callback) {
        String uid = getCurrentUserId();
        if (uid == null) { callback.onError("No autenticado"); return; }

        db.collection(COL_CART)
          .whereEqualTo("userId", uid)
          .orderBy("addedAt", Query.Direction.ASCENDING)
          .get()
          .addOnSuccessListener(snapshot -> {
              List<CartItem> items = new ArrayList<>();
              for (DocumentSnapshot doc : snapshot.getDocuments()) {
                  CartItem item = doc.toObject(CartItem.class);
                  if (item != null) {
                      item.setId(doc.getId());
                      items.add(item);
                  }
              }
              callback.onSuccess(items);
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Agrega un producto al carrito o incrementa su cantidad si ya existe */
    public void addToCart(CartItem item, VoidCallback callback) {
        String uid = getCurrentUserId();
        if (uid == null) { callback.onError("No autenticado"); return; }

        // Verificar si el producto ya esta en el carrito
        db.collection(COL_CART)
          .whereEqualTo("userId", uid)
          .whereEqualTo("productId", item.getProductId())
          .get()
          .addOnSuccessListener(snapshot -> {
              if (!snapshot.isEmpty()) {
                  // Incrementar cantidad
                  DocumentSnapshot existing = snapshot.getDocuments().get(0);
                  CartItem existingItem = existing.toObject(CartItem.class);
                  if (existingItem != null) {
                      int newQty = existingItem.getQuantity() + item.getQuantity();
                      existing.getReference().update("quantity", newQty)
                              .addOnSuccessListener(v -> callback.onSuccess())
                              .addOnFailureListener(e -> callback.onError(e.getMessage()));
                  }
              } else {
                  // Agregar nuevo item
                  db.collection(COL_CART)
                    .add(item)
                    .addOnSuccessListener(ref -> callback.onSuccess())
                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
              }
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Actualiza la cantidad de un item del carrito */
    public void updateCartItemQuantity(String itemId, int quantity, VoidCallback callback) {
        db.collection(COL_CART)
          .document(itemId)
          .update("quantity", quantity)
          .addOnSuccessListener(v -> callback.onSuccess())
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Elimina un item del carrito */
    public void removeFromCart(String itemId, VoidCallback callback) {
        db.collection(COL_CART)
          .document(itemId)
          .delete()
          .addOnSuccessListener(v -> callback.onSuccess())
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Vacia el carrito del usuario actual */
    public void clearCart(VoidCallback callback) {
        String uid = getCurrentUserId();
        if (uid == null) { callback.onError("No autenticado"); return; }

        db.collection(COL_CART)
          .whereEqualTo("userId", uid)
          .get()
          .addOnSuccessListener(snapshot -> {
              for (DocumentSnapshot doc : snapshot.getDocuments()) {
                  doc.getReference().delete();
              }
              callback.onSuccess();
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // ─────────────────────────────────────────────
    // PEDIDOS
    // ─────────────────────────────────────────────

    /** Crea un nuevo pedido */
    public void createOrder(Order order, Callback<String> callback) {
        db.collection(COL_ORDERS)
          .add(order)
          .addOnSuccessListener(ref -> {
              order.setId(ref.getId());
              ref.update("id", ref.getId())
                 .addOnSuccessListener(v -> callback.onSuccess(ref.getId()))
                 .addOnFailureListener(e -> callback.onError(e.getMessage()));
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Obtiene los pedidos del usuario actual */
    public void getUserOrders(Callback<List<Order>> callback) {
        String uid = getCurrentUserId();
        if (uid == null) { callback.onError("No autenticado"); return; }

        db.collection(COL_ORDERS)
          .whereEqualTo("userId", uid)
          .orderBy("createdAt", Query.Direction.DESCENDING)
          .get()
          .addOnSuccessListener(snapshot -> {
              List<Order> orders = parseOrders(snapshot);
              callback.onSuccess(orders);
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Obtiene todos los pedidos (admin) */
    public void getAllOrders(Callback<List<Order>> callback) {
        db.collection(COL_ORDERS)
          .orderBy("createdAt", Query.Direction.DESCENDING)
          .get()
          .addOnSuccessListener(snapshot -> {
              List<Order> orders = parseOrders(snapshot);
              callback.onSuccess(orders);
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Actualiza el estado de un pedido (admin) */
    public void updateOrderStatus(String orderId, String status, VoidCallback callback) {
        db.collection(COL_ORDERS)
          .document(orderId)
          .update("status", status)
          .addOnSuccessListener(v -> callback.onSuccess())
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    private List<Order> parseOrders(QuerySnapshot snapshot) {
        List<Order> orders = new ArrayList<>();
        for (DocumentSnapshot doc : snapshot.getDocuments()) {
            Order o = doc.toObject(Order.class);
            if (o != null) {
                o.setId(doc.getId());
                orders.add(o);
            }
        }
        return orders;
    }

    // ─────────────────────────────────────────────
    // PAGOS
    // ─────────────────────────────────────────────

    /** Registra un pago en Firestore */
    public void savePayment(Payment payment, VoidCallback callback) {
        db.collection(COL_PAYMENTS)
          .add(payment)
          .addOnSuccessListener(ref -> {
              payment.setId(ref.getId());
              ref.update("id", ref.getId())
                 .addOnSuccessListener(v -> callback.onSuccess())
                 .addOnFailureListener(e -> callback.onError(e.getMessage()));
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /** Obtiene todos los pagos (admin) */
    public void getAllPayments(Callback<List<Payment>> callback) {
        db.collection(COL_PAYMENTS)
          .orderBy("createdAt", Query.Direction.DESCENDING)
          .get()
          .addOnSuccessListener(snapshot -> {
              List<Payment> payments = new ArrayList<>();
              for (DocumentSnapshot doc : snapshot.getDocuments()) {
                  Payment p = doc.toObject(Payment.class);
                  if (p != null) {
                      p.setId(doc.getId());
                      payments.add(p);
                  }
              }
              callback.onSuccess(payments);
          })
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // ─────────────────────────────────────────────
    // FAVORITOS (guardados en preferencias locales)
    // ─────────────────────────────────────────────

    private String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }
}
