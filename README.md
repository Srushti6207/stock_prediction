# Stock Prediction App

Full-stack stock prediction application with **HTML/CSS/JavaScript** frontend, **Spring Boot** REST APIs, and an **ML model** for price prediction. Ready to deploy and push to GitHub.

## Tech Stack

| Layer    | Technology        |
|----------|--------------------|
| Frontend | HTML5, CSS3, JavaScript |
| Backend  | Spring Boot 3 (Java 17) |
| APIs     | REST (JSON)        |
| ML       | In-app regression + optional Python training script |

## Project Structure

```
stock_prediction/
├── src/main/java/          # Spring Boot application
├── src/main/resources/
│   ├── static/             # Frontend (HTML, CSS, JS)
│   └── application.properties
├── ml/                     # Python ML training script
├── pom.xml
└── README.md
```

## Quick Start

### Prerequisites

- **Java 17+** (JDK, not just JRE)
- **Maven 3.6+**
- (Optional) **Python 3.8+** for training the ML model

### Fix "JAVA_HOME is not defined correctly"

Maven needs the **JAVA_HOME** environment variable pointing to your JDK folder (the one that contains `bin`, `lib`, etc.).

**Option A — This session only (PowerShell):**
```powershell
# From project root (run once per terminal)
. .\scripts\set-java-home.ps1
```

**Option B — Set permanently on Windows:**
1. Press **Win + R**, type `sysdm.cpl`, Enter → **Advanced** → **Environment Variables**.
2. Under **User** or **System**, click **New**.
3. Variable name: `JAVA_HOME`
4. Variable value: your JDK path, e.g. `C:\Program Files\Java\jdk-24` or `C:\Program Files\Java\jdk-17`.
5. Confirm **OK**. Close and reopen the terminal (and Cursor if needed).

**Option C — Quick one-liner (current PowerShell session):**
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-24"   # use your actual JDK path
```

### Run the application

```bash
# Clone or navigate to project
cd stock_prediction

# Build and run Spring Boot
mvn spring-boot:run
```

Open **http://localhost:8080** in your browser.

### API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/health` | Health check |
| GET | `/api/stocks/search?q=` | Live symbol search |
| GET | `/api/stocks/{symbol}/quote` | Real-time price quote |
| GET | `/api/stocks/{symbol}/history?range=1D\|1W\|1M\|1Y` | Historical OHLC |
| GET | `/api/stocks/{symbol}/company` | Company details |
| GET | `/api/stocks/{symbol}/predicted-vs-actual?days=` | Predicted vs actual comparison |
| GET | `/api/market/status` | Market open/closed |
| POST | `/api/predict` | Next-day ML prediction |
| POST | `/api/forecast` | 7-day price forecast |

### Train ML model (optional)

```bash
cd ml
python -m venv venv
# Windows: venv\Scripts\activate
# macOS/Linux: source venv/bin/activate
pip install -r requirements.txt
python train_model.py
```

## How to make it deployable

### 1. Build a runnable JAR

From the project root (with Java 17+ and Maven installed):

```bash
mvn clean package -DskipTests
```

This produces a single **fat JAR** at:

`target/stock-prediction-0.0.1-SNAPSHOT.jar`

The JAR includes the app, dependencies, and the static frontend (HTML/CSS/JS). No separate web server is required.

### 2. Run the JAR locally

```bash
java -jar target/stock-prediction-0.0.1-SNAPSHOT.jar
```

- App runs on **port 8080** by default.
- Open **http://localhost:8080** in a browser.

To use another port:

```bash
java -jar target/stock-prediction-0.0.1-SNAPSHOT.jar --server.port=9090
```

Or set the port via environment variable:

```bash
# Windows PowerShell
$env:PORT=9090; java -jar target/stock-prediction-0.0.1-SNAPSHOT.jar

# Linux / macOS
PORT=9090 java -jar target/stock-prediction-0.0.1-SNAPSHOT.jar
```

(To make the app read `PORT`, add in `application.properties`: `server.port=${PORT:8080}` so it works on cloud platforms that set `PORT`.)

### 3. Optional: Docker

Create a `Dockerfile` in the project root so the app can be deployed anywhere Docker runs (e.g. AWS ECS, Google Cloud Run, Azure, or your own server).

### 4. Push to GitHub

```bash
git init
git add .
git commit -m "Initial commit: Stock Prediction app"
git remote add origin https://github.com/YOUR_USERNAME/stock_prediction.git
git branch -M main
git push -u origin main
```

### 5. Deploy to a cloud platform

- **Railway / Render / Fly.io:** Connect the GitHub repo; set build command `mvn clean package -DskipTests` and start command `java -jar target/stock-prediction-0.0.1-SNAPSHOT.jar`. Set `PORT` if required.
- **Heroku:** Use the Java buildpack; Procfile: `web: java -jar target/stock-prediction-0.0.1-SNAPSHOT.jar`.
- **AWS / Azure / GCP:** Run the JAR in a VM, container (ECS, Cloud Run, etc.), or serverless (e.g. custom runtime). Ensure the app listens on the port the platform assigns (often via `PORT`).

For any host: ensure **Java 17+** is available (or use a Docker image that includes it).

## License

MIT
Updated by Shruti