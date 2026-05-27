package com.gamezone.store;

import android.app.Application;
import android.content.SharedPreferences;

import com.google.firebase.FirebaseApp;

/**
 * Clase Application principal de GameZone Store.
 * Inicializa Firebase y gestiona el estado global de la app.
 */
public class GameZoneApp extends Application {

    private static final String PREFS_NAME = "GameZonePrefs";
    private static final String KEY_FAVORITES = "favorites";

    private static GameZoneApp instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        // Inicializar Firebase
        FirebaseApp.initializeApp(this);
    }

    public static GameZoneApp getInstance() {
        return instance;
    }

    public SharedPreferences getPrefs() {
        return getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
    }

    /** Verifica si un producto esta en favoritos */
    public boolean isFavorite(String productId) {
        String favorites = getPrefs().getString(KEY_FAVORITES, "");
        return favorites.contains(productId);
    }

    /** Agrega o quita un producto de favoritos */
    public boolean toggleFavorite(String productId) {
        SharedPreferences.Editor editor = getPrefs().edit();
        String favorites = getPrefs().getString(KEY_FAVORITES, "");

        if (favorites.contains(productId)) {
            // Quitar de favoritos
            favorites = favorites.replace(productId + ",", "").replace("," + productId, "").replace(productId, "");
            editor.putString(KEY_FAVORITES, favorites).apply();
            return false;
        } else {
            // Agregar a favoritos
            if (!favorites.isEmpty()) favorites += ",";
            favorites += productId;
            editor.putString(KEY_FAVORITES, favorites).apply();
            return true;
        }
    }

    /** Retorna la lista de IDs de favoritos */
    public java.util.List<String> getFavoriteIds() {
        String favorites = getPrefs().getString(KEY_FAVORITES, "");
        java.util.List<String> list = new java.util.ArrayList<>();
        if (!favorites.isEmpty()) {
            for (String id : favorites.split(",")) {
                if (!id.trim().isEmpty()) list.add(id.trim());
            }
        }
        return list;
    }
}
