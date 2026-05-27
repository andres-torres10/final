package com.gamezone.store.services;

import java.util.Map;

/**
 * Modelo de respuesta de la API de tasa de cambio.
 * Compatible con la API de exchangerate-api.com
 */
public class ExchangeRateResponse {

    private String result;
    private String base_code;
    private Map<String, Double> conversion_rates;

    public ExchangeRateResponse() {}

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public String getBase_code() { return base_code; }
    public void setBase_code(String base_code) { this.base_code = base_code; }

    public Map<String, Double> getConversion_rates() { return conversion_rates; }
    public void setConversion_rates(Map<String, Double> conversion_rates) {
        this.conversion_rates = conversion_rates;
    }

    /**
     * Retorna la tasa de cambio USD a COP.
     * @return tasa de cambio o 4000.0 como valor por defecto si falla
     */
    public double getUsdToCop() {
        if (conversion_rates != null && conversion_rates.containsKey("COP")) {
            Double rate = conversion_rates.get("COP");
            return rate != null ? rate : 4000.0;
        }
        return 4000.0;
    }
}
