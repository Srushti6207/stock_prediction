package com.stockprediction.dto;

public class StockQuote {
    private String symbol;
    private double price;
    private double change;
    private double changePercent;
    private String updatedAt;
    public StockQuote() {}
    public StockQuote(String s, double p, double c, double cp, String u) {
        symbol = s; price = p; change = c; changePercent = cp; updatedAt = u;
    }
    public String getSymbol() { return symbol; }
    public void setSymbol(String s) { symbol = s; }
    public double getPrice() { return price; }
    public void setPrice(double p) { price = p; }
    public double getChange() { return change; }
    public void setChange(double c) { change = c; }
    public double getChangePercent() { return changePercent; }
    public void setChangePercent(double c) { changePercent = c; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String s) { updatedAt = s; }
}
