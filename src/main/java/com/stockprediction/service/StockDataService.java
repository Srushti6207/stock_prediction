package com.stockprediction.service;

import com.stockprediction.dto.CompanyInfo;
import com.stockprediction.dto.PredictedVsActualPoint;
import com.stockprediction.dto.StockPoint;
import com.stockprediction.dto.StockQuote;
import com.stockprediction.dto.SymbolSearchResult;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class StockDataService {

    private static final String[][] SYMBOL_DB = {
            {"AAPL", "Apple Inc."},
            {"MSFT", "Microsoft Corporation"},
            {"GOOGL", "Alphabet Inc."},
            {"AMZN", "Amazon.com Inc."},
            {"META", "Meta Platforms Inc."},
            {"NVDA", "NVIDIA Corporation"},
            {"TSLA", "Tesla Inc."},
            {"JPM", "JPMorgan Chase"},
            {"V", "Visa Inc."},
            {"WMT", "Walmart Inc."}
    };

    private final Random random = new Random(42);
    private final PredictionService predictionService;

    public StockDataService(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    public List<SymbolSearchResult> search(String query) {
        if (query == null || query.trim().isEmpty()) return List.of();
        String q = query.trim().toUpperCase();
        List<SymbolSearchResult> out = new ArrayList<>();
        for (String[] row : SYMBOL_DB) {
            if (row[0].contains(q) || row[1].toUpperCase().contains(q.toUpperCase())) {
                out.add(new SymbolSearchResult(row[0], row[1]));
            }
        }
        return out.size() > 10 ? out.subList(0, 10) : out;
    }

    public StockQuote getQuote(String symbol) {
        List<StockPoint> hist = getSampleHistory(symbol, 2);
        if (hist.isEmpty()) return new StockQuote(symbol, 100, 0, 0, LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        StockPoint last = hist.get(hist.size() - 1);
        StockPoint prev = hist.size() > 1 ? hist.get(hist.size() - 2) : last;
        double change = last.getClose() - prev.getClose();
        double changePercent = prev.getClose() != 0 ? (change / prev.getClose()) * 100 : 0;
        return new StockQuote(symbol, last.getClose(), change, changePercent, LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
    }

    public List<StockPoint> getHistory(String symbol, String range) {
        int days;
        switch (range != null ? range.toUpperCase() : "1M") {
            case "1D": days = 8; break;   // intraday-style points
            case "1W": days = 5; break;
            case "1M": days = 22; break;
            case "1Y": days = 252; break;
            default: days = 22; break;
        }
        return getSampleHistory(symbol, days);
    }

    public CompanyInfo getCompany(String symbol) {
        for (String[] row : SYMBOL_DB) {
            if (row[0].equalsIgnoreCase(symbol)) {
                String name = row[1];
                String sector = symbol.equals("AAPL") ? "Technology" : symbol.equals("JPM") ? "Financial Services" : "Technology";
                String industry = "Software & Services";
                return new CompanyInfo(symbol, name, sector, industry, name + " is a publicly traded company. Data is simulated for demo.");
            }
        }
        return new CompanyInfo(symbol, symbol, "N/A", "N/A", "Simulated company data.");
    }

    public List<PredictedVsActualPoint> getPredictedVsActual(String symbol, int days) {
        int need = days + 2;
        List<StockPoint> hist = getSampleHistory(symbol, need);
        if (hist.size() < 3) return List.of();
        List<PredictedVsActualPoint> out = new ArrayList<>();
        for (int i = 0; i < hist.size() - 1 && out.size() < days; i++) {
            List<Double> closes = hist.subList(0, i + 1).stream().map(StockPoint::getClose).collect(Collectors.toList());
            if (closes.size() < 5) continue;
            com.stockprediction.dto.PredictionResponse pred = predictionService.predict(symbol, closes, 1);
            double actual = hist.get(i + 1).getClose();
            out.add(new PredictedVsActualPoint(hist.get(i + 1).getDate(), pred.getPredictedPrice(), actual));
        }
        return out;
    }

    public List<StockPoint> getSampleHistory(String symbol, int days) {
        List<StockPoint> points = new ArrayList<>();
        double basePrice = symbol.hashCode() % 200 + 100;
        if (basePrice < 50) basePrice += 150;
        double price = basePrice;
        LocalDate date = LocalDate.now().minusDays(days);

        for (int i = 0; i < days; i++) {
            double change = (random.nextDouble() - 0.48) * 4;
            price = Math.max(10, price + change);
            double open = price;
            double high = price + random.nextDouble() * 3;
            double low = price - random.nextDouble() * 2;
            double close = price;
            double volume = 1_000_000 + random.nextInt(5_000_000);
            points.add(new StockPoint(date.toString(), open, high, low, close, volume));
            date = date.plusDays(1);
        }
        return points;
    }
}
