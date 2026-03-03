package com.stockprediction.dto;

import java.util.List;

public class PredictionRequest {
    private String symbol;
    private List<Double> prices;
    private int horizonDays = 1;

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public List<Double> getPrices() { return prices; }
    public void setPrices(List<Double> prices) { this.prices = prices; }
    public int getHorizonDays() { return horizonDays; }
    public void setHorizonDays(int horizonDays) { this.horizonDays = horizonDays; }
}
