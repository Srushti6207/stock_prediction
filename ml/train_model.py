"""
Optional: Train a simple ML model for stock price prediction.
The Spring Boot app uses in-Java linear regression; this script
demonstrates training in Python (e.g. for exporting coefficients or future API).
"""
import os
import numpy as np
from sklearn.linear_model import LinearRegression
from sklearn.metrics import mean_squared_error

def generate_sample_data(n_days=60, seed=42):
    np.random.seed(seed)
    base = 150.0
    returns = np.random.randn(n_days) * 0.02
    prices = base * np.exp(np.cumsum(returns))
    return prices

def create_features(prices, lookback=5):
    X, y = [], []
    for i in range(lookback, len(prices)):
        X.append(prices[i - lookback:i].tolist())
        y.append(prices[i])
    return np.array(X), np.array(y)

def main():
    prices = generate_sample_data(100)
    X, y = create_features(prices, lookback=5)

    model = LinearRegression()
    model.fit(X, y)
    preds = model.predict(X)
    mse = mean_squared_error(y, preds)
    print(f"Linear regression trained. MSE: {mse:.4f}")
    print(f"Coefficients: {model.coef_}, Intercept: {model.intercept_:.4f}")

    os.makedirs("models", exist_ok=True)
    # Save coefficients for reference (Java app uses its own regression)
    np.savez("models/linreg_params.npz", coef=model.coef_, intercept=model.intercept_)
    print("Saved model params to ml/models/linreg_params.npz")

if __name__ == "__main__":
    main()
