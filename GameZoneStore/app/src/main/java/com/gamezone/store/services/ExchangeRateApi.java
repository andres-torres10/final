package com.gamezone.store.services;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

/**
 * Interfaz Retrofit para la API de tasa de cambio.
 * Usa exchangerate-api.com (plan gratuito disponible).
 * URL base: https://v6.exchangerate-api.com/v6/{API_KEY}/
 */
public interface ExchangeRateApi {

    /**
     * Obtiene las tasas de cambio con base en USD.
     * Endpoint: /latest/USD
     */
    @GET("latest/USD")
    Call<ExchangeRateResponse> getLatestRates();

    /**
     * Obtiene la tasa de cambio de USD a una moneda especifica.
     * Endpoint: /pair/USD/{targetCurrency}
     */
    @GET("pair/USD/{currency}")
    Call<ExchangeRateResponse> getPairRate(@Path("currency") String currency);
}
