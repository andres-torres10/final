package com.gamezone.store.services;

import android.util.Log;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Servicio para obtener la tasa de cambio USD/COP en tiempo real.
 * Usa la API gratuita de exchangerate-api.com
 *
 * IMPORTANTE: Reemplaza YOUR_API_KEY con tu clave de exchangerate-api.com
 * Registro gratuito en: https://www.exchangerate-api.com/
 */
public class ExchangeRateService {

    private static final String TAG = "ExchangeRateService";

    // API key de exchangerate-api.com
    private static final String API_KEY = "6c380f0ecfb9385ecf8ec668";
    private static final String BASE_URL = "https://v6.exchangerate-api.com/v6/" + API_KEY + "/";

    // Tasa de respaldo si la API falla
    private static final double FALLBACK_RATE = 4050.0;

    private static ExchangeRateService instance;
    private final ExchangeRateApi api;

    // Cache de la tasa para no hacer llamadas repetidas
    private double cachedRate = FALLBACK_RATE;
    private long lastFetchTime = 0;
    private static final long CACHE_DURATION_MS = 30 * 60 * 1000; // 30 minutos

    public interface RateCallback {
        void onSuccess(double rate);
        void onError(String message);
    }

    private ExchangeRateService() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        api = retrofit.create(ExchangeRateApi.class);
    }

    public static ExchangeRateService getInstance() {
        if (instance == null) {
            instance = new ExchangeRateService();
        }
        return instance;
    }

    /**
     * Obtiene la tasa de cambio USD a COP.
     * Usa cache de 30 minutos para evitar llamadas excesivas.
     */
    public void getUsdToCopRate(RateCallback callback) {
        long now = System.currentTimeMillis();

        // Retornar cache si es reciente
        if (lastFetchTime > 0 && (now - lastFetchTime) < CACHE_DURATION_MS) {
            callback.onSuccess(cachedRate);
            return;
        }

        api.getLatestRates().enqueue(new Callback<ExchangeRateResponse>() {
            @Override
            public void onResponse(Call<ExchangeRateResponse> call,
                                   Response<ExchangeRateResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    double rate = response.body().getUsdToCop();
                    cachedRate = rate;
                    lastFetchTime = System.currentTimeMillis();
                    Log.d(TAG, "Tasa USD/COP obtenida: " + rate);
                    callback.onSuccess(rate);
                } else {
                    Log.w(TAG, "Respuesta invalida de la API, usando tasa de respaldo");
                    callback.onSuccess(FALLBACK_RATE);
                }
            }

            @Override
            public void onFailure(Call<ExchangeRateResponse> call, Throwable t) {
                Log.e(TAG, "Error al obtener tasa de cambio: " + t.getMessage());
                // Retornar tasa de respaldo en caso de error
                callback.onSuccess(FALLBACK_RATE);
            }
        });
    }

    /** Retorna la tasa en cache (puede ser la de respaldo si no se ha cargado) */
    public double getCachedRate() {
        return cachedRate;
    }

    /** Formatea la tasa para mostrar en la UI */
    public static String formatRate(double rate) {
        return String.format("1 USD = $%,.2f COP", rate);
    }
}
