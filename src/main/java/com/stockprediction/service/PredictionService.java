package com.stockprediction.service;

import com.stockprediction.dto.ForecastDay;
import com.stockprediction.dto.ForecastResponse;
import com.stockprediction.dto.PredictionResponse;
import org.apache.commons.math3.stat.regression.SimpleRegression;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class PredictionService {

    private static final String MODEL_NAME = "linear_regression";

    public PredictionResponse predict(String symbol, List<Double> prices, int horizonDays) {
        if (prices == null || prices.isEmpty() || prices.size() < 5) {
            double last = (prices != null && !prices.isEmpty()) ? prices.get(prices.size() - 1) : 100.0;
            return new PredictionResponse(symbol, last, last * 0.98, last * 1.02, horizonDays, "fallback");
        }

        SimpleRegression regression = new SimpleRegression();
        for (int i = 0; i < prices.size(); i++) {
            regression.addData(i, prices.get(i));
        }

        int nextX = prices.size() + horizonDays - 1;
        double predicted = regression.predict(nextX);
        predicted = Math.max(0.01, predicted);

        double slope = regression.getSlope();
        double intercept = regression.getIntercept();
        double mse = 0;
        int n = prices.size();
        for (int i = 0; i < n; i++) {
            double fit = intercept + slope * i;
            mse += (prices.get(i) - fit) * (prices.get(i) - fit);
        }
        mse = n > 1 ? mse / (n - 2) : 0;
        double std = Math.sqrt(Math.max(0, mse));
        double margin = std * 1.96;

        return new PredictionResponse(
                symbol,
                Math.round(predicted * 100) / 100.0,
                Math.round((predicted - margin) * 100) / 100.0,
                Math.round((predicted + margin) * 100) / 100.0,
                horizonDays,
                MODEL_NAME
        );
    }

    public ForecastResponse forecast7Day(String symbol, List<Double> prices) {
        List<ForecastDay> forecast = new ArrayList<>();
        if (prices == null || prices.size() < 5) {
            double last = (prices != null && !prices.isEmpty()) ? prices.get(prices.size() - 1) : 100.0;
            LocalDate d = LocalDate.now();
            for (int i = 1; i <= 7; i++) {
                forecast.add(new ForecastDay(i, d.plusDays(i).toString(), last, last * 0.98, last * 1.02));
            }
            return new ForecastResponse(symbol, forecast, "fallback");
        }
        SimpleRegression regression = new SimpleRegression();
        for (int i = 0; i < prices.size(); i++) {
            regression.addData(i, prices.get(i));
        }
        int n = prices.size();
        double slope = regression.getSlope();
        double intercept = regression.getIntercept();
        double mse = 0;
        for (int i = 0; i < n; i++) {
            double fit = intercept + slope * i;
            mse += (prices.get(i) - fit) * (prices.get(i) - fit);
        }
        mse = n > 1 ? mse / (n - 2) : 0;
        double std = Math.sqrt(Math.max(0, mse));
        double margin = std * 1.96;
        LocalDate start = LocalDate.now().plusDays(1);
        for (int day = 1; day <= 7; day++) {
            int x = n + day - 1;
            double pred = Math.max(0.01, regression.predict(x));
            forecast.add(new ForecastDay(day, start.plusDays(day - 1).toString(),
                    Math.round(pred * 100) / 100.0,
                    Math.round((pred - margin) * 100) / 100.0,
                    Math.round((pred + margin) * 100) / 100.0));
        }
        return new ForecastResponse(symbol, forecast, MODEL_NAME);
    }
}
