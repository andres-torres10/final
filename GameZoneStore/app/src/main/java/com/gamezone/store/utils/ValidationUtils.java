package com.gamezone.store.utils;

import android.util.Patterns;

/**
 * Utilidades para validacion de formularios.
 */
public class ValidationUtils {

    /**
     * Valida que un email tenga formato correcto.
     */
    public static boolean isValidEmail(String email) {
        return email != null && !email.isEmpty() &&
               Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    /**
     * Valida que un telefono tenga formato correcto (minimo 10 digitos).
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) return false;
        String cleaned = phone.replaceAll("[^0-9]", "");
        return cleaned.length() >= 10;
    }

    /**
     * Valida que una contrasena cumpla requisitos minimos.
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /**
     * Valida que un campo no este vacio.
     */
    public static boolean isNotEmpty(String text) {
        return text != null && !text.trim().isEmpty();
    }
}
