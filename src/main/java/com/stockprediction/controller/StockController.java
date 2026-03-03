package com.stockprediction.controller;

import com.stockprediction.dto.CompanyInfo;
import com.stockprediction.dto.ForecastResponse;
import com.stockprediction.dto.MarketStatus;
import com.stockprediction.dto.PredictedVsActualPoint;
import com.stockprediction.dto.PredictionRequest;
import com.stockprediction.dto.PredictionResponse;
import com.stockprediction.dto.StockPoint;
import com.stockprediction.dto.StockQuote;
import com.stockprediction.dto.SymbolSearchResult;
import com.stockprediction.service.MarketStatusService;
import com.stockprediction.service.PredictionService;
import com.stockprediction.service.StockDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class StockController {

    private final StockDataService stockDataService;
    private final PredictionService predictionService;
    private final MarketStatusService marketStatusService;

    public StockController(StockDataService stockDataService, PredictionService predictionService, MarketStatusService marketStatusService) {
        this.stockDataService = stockDataService;
        this.predictionService = predictionService;
        this.marketStatusService = marketStatusService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "stock-prediction"));
    }

    @GetMapping("/stocks/search")
    public ResponseEntity<List<SymbolSearchResult>> search(@RequestParam("q") String q) {
        return ResponseEntity.ok(stockDataService.search(q));
    }

    @GetMapping("/stocks/{symbol}/quote")
    public ResponseEntity<StockQuote> getQuote(@PathVariable String symbol) {
        return ResponseEntity.ok(stockDataService.getQuote(symbol));
    }

    @GetMapping("/stocks/{symbol}/history")
    public ResponseEntity<List<StockPoint>> getHistory(
            @PathVariable String symbol,
            @RequestParam(defaultValue = "1M") String range) {
        return ResponseEntity.ok(stockDataService.getHistory(symbol, range));
    }

    @GetMapping("/stocks/{symbol}/company")
    public ResponseEntity<CompanyInfo> getCompany(@PathVariable String symbol) {
        return ResponseEntity.ok(stockDataService.getCompany(symbol));
    }

    @GetMapping("/stocks/{symbol}/predicted-vs-actual")
    public ResponseEntity<List<PredictedVsActualPoint>> getPredictedVsActual(
            @PathVariable String symbol,
            @RequestParam(defaultValue = "14") int days) {
        return ResponseEntity.ok(stockDataService.getPredictedVsActual(symbol, days));
    }

    @GetMapping("/market/status")
    public ResponseEntity<MarketStatus> getMarketStatus() {
        return ResponseEntity.ok(marketStatusService.getStatus());
    }

    @GetMapping("/stocks/sample")
    public ResponseEntity<List<StockPoint>> getSampleData(
            @RequestParam(defaultValue = "AAPL") String symbol,
            @RequestParam(defaultValue = "30") int days) {
        List<StockPoint> data = stockDataService.getSampleHistory(symbol, days);
        return ResponseEntity.ok(data);
    }

    @PostMapping("/predict")
    public ResponseEntity<PredictionResponse> predict(@RequestBody PredictionRequest request) {
        PredictionResponse response = predictionService.predict(
                request.getSymbol(),
                request.getPrices(),
                request.getHorizonDays()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forecast")
    public ResponseEntity<ForecastResponse> forecast(@RequestBody PredictionRequest request) {
        ForecastResponse response = predictionService.forecast7Day(
                request.getSymbol(),
                request.getPrices()
        );
        return ResponseEntity.ok(response);
    }
}
