package com.stockprediction.dto;

public class ForecastDay {
    private int day;
    private String date;
    private double predictedPrice;
    private double confidenceLow;
    private double confidenceHigh;

    public ForecastDay() {}

    public ForecastDay(int day, String date, double predictedPrice, double confidenceLow, double confidenceHigh) {
        this.day = day;
        this.date = date;
        this.predictedPrice = predictedPrice;
        this.confidenceLow = confidenceLow;
        this.confidenceHigh = confidenceHigh;
    }

    public int getDay() { return day; }
    public void setDay(int day) { this.day = day; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public double getPredictedPrice() { return predictedPrice; }
    public void setPredictedPrice(double predictedPrice) { this.predictedPrice = predictedPrice; }
    public double getConfidenceLow() { return confidenceLow; }
    public void setConfidenceLow(double confidenceLow) { this.confidenceLow = confidenceLow; }
    public double getConfidenceHigh() { return confidenceHigh; }
    public void setConfidenceHigh(double confidenceHigh) { this.confidenceHigh = confidenceHigh; }
}
