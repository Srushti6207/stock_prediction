package com.stockprediction.dto;

public class CompanyInfo {
    public CompanyInfo() {}
    public CompanyInfo(String symbol, String name, String sector, String industry, String description) {
        this.symbol = symbol; this.name = name; this.sector = sector; this.industry = industry; this.description = description;
    }
    private String symbol;
    private String name;
    private String sector;
    private String industry;
    private String description;
    public String getSymbol() { return symbol; }
    public void setSymbol(String s) { symbol = s; }
    public String getName() { return name; }
    public void setName(String s) { name = s; }
    public String getSector() { return sector; }
    public void setSector(String s) { sector = s; }
    public String getIndustry() { return industry; }
    public void setIndustry(String s) { industry = s; }
    public String getDescription() { return description; }
    public void setDescription(String s) { description = s; }
}
