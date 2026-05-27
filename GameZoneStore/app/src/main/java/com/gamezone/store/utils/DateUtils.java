package com.gamezone.store.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Utilidades para formateo de fechas.
 */
public class DateUtils {

    private static final SimpleDateFormat DATE_FORMAT =
        new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    private static final SimpleDateFormat DATETIME_FORMAT =
        new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    /**
     * Formatea un timestamp a fecha legible (dd/MM/yyyy).
     */
    public static String formatDate(long timestamp) {
        return DATE_FORMAT.format(new Date(timestamp));
    }

    /**
     * Formatea un timestamp a fecha y hora legible (dd/MM/yyyy HH:mm).
     */
    public static String formatDateTime(long timestamp) {
        return DATETIME_FORMAT.format(new Date(timestamp));
    }

    /**
     * Retorna una fecha relativa (ej: "Hace 2 horas").
     */
    public static String getRelativeTime(long timestamp) {
        long now = System.currentTimeMillis();
        long diff = now - timestamp;

        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours   = minutes / 60;
        long days    = hours / 24;

        if (days > 0) {
            return days == 1 ? "Hace 1 día" : "Hace " + days + " días";
        } else if (hours > 0) {
            return hours == 1 ? "Hace 1 hora" : "Hace " + hours + " horas";
        } else if (minutes > 0) {
            return minutes == 1 ? "Hace 1 minuto" : "Hace " + minutes + " minutos";
        } else {
            return "Hace un momento";
        }
    }
}
