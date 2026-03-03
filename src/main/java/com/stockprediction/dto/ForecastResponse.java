package com.stockprediction.dto;

import java.util.List;

public class ForecastResponse {
    private String symbol;
    private List<ForecastDay> forecast;
    private String modelUsed;

    public ForecastResponse() {}

    public ForecastResponse(String symbol, List<ForecastDay> forecast, String modelUsed) {
        this.symbol = symbol;
        this.forecast = forecast;
        this.modelUsed = modelUsed;
    }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public List<ForecastDay> getForecast() { return forecast; }
    public void setForecast(List<ForecastDay> forecast) { this.forecast = forecast; }
    public String getModelUsed() { return modelUsed; }
    public void setModelUsed(String modelUsed) { this.modelUsed = modelUsed; }
}
