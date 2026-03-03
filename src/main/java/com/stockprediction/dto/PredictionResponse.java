package com.stockprediction.dto;

import java.util.List;

public class PredictionResponse {
    private String symbol;
    private double predictedPrice;
    private double confidenceLow;
    private double confidenceHigh;
    private int horizonDays;
    private String modelUsed;

    public PredictionResponse() {}

    public PredictionResponse(String symbol, double predictedPrice, double confidenceLow,
                              double confidenceHigh, int horizonDays, String modelUsed) {
        this.symbol = symbol;
        this.predictedPrice = predictedPrice;
        this.confidenceLow = confidenceLow;
        this.confidenceHigh = confidenceHigh;
        this.horizonDays = horizonDays;
        this.modelUsed = modelUsed;
    }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public double getPredictedPrice() { return predictedPrice; }
    public void setPredictedPrice(double predictedPrice) { this.predictedPrice = predictedPrice; }
    public double getConfidenceLow() { return confidenceLow; }
    public void setConfidenceLow(double confidenceLow) { this.confidenceLow = confidenceLow; }
    public double getConfidenceHigh() { return confidenceHigh; }
    public void setConfidenceHigh(double confidenceHigh) { this.confidenceHigh = confidenceHigh; }
    public int getHorizonDays() { return horizonDays; }
    public void setHorizonDays(int horizonDays) { this.horizonDays = horizonDays; }
    public String getModelUsed() { return modelUsed; }
    public void setModelUsed(String modelUsed) { this.modelUsed = modelUsed; }
}
