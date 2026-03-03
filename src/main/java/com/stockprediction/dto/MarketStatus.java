package com.stockprediction.dto;

public class MarketStatus {
    private boolean open;
    private String status;
    private String nextOpen;
    private String nextClose;
    private String message;

    public MarketStatus() {}
    public MarketStatus(boolean open, String status, String nextOpen, String nextClose, String message) {
        this.open = open;
        this.status = status;
        this.nextOpen = nextOpen;
        this.nextClose = nextClose;
        this.message = message;
    }
    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNextOpen() { return nextOpen; }
    public void setNextOpen(String nextOpen) { this.nextOpen = nextOpen; }
    public String getNextClose() { return nextClose; }
    public void setNextClose(String nextClose) { this.nextClose = nextClose; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
