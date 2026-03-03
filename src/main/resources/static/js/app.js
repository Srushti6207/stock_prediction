const API_BASE = '';

let state = {
    symbol: 'AAPL',
    range: '1D',
    chartType: 'line',
    history: [],
    quote: null,
    company: null
};

let stockChart = null;
let comparisonChart = null;
let searchDebounce = null;

const searchInput = document.getElementById('searchInput');
const searchResults = document.getElementById('searchResults');
const marketStatusEl = document.getElementById('marketStatus');
const companyName = document.getElementById('companyName');
const companySector = document.getElementById('companySector');
const companyDesc = document.getElementById('companyDesc');
const symbolDisplay = document.getElementById('symbolDisplay');
const currentPrice = document.getElementById('currentPrice');
const priceChange = document.getElementById('priceChange');
const priceUpdated = document.getElementById('priceUpdated');
const nextDayPrice = document.getElementById('nextDayPrice');
const nextDayRange = document.getElementById('nextDayRange');
const forecastList = document.getElementById('forecastList');
const statusEl = document.getElementById('status');

function setStatus(msg, isError = false) {
    statusEl.textContent = msg || '';
    statusEl.classList.toggle('error', isError);
}

async function api(path, options = {}) {
    const res = await fetch(API_BASE + path, options);
    if (!res.ok) throw new Error(res.statusText || 'Request failed');
    return res.json();
}

async function fetchSearch(q) {
    if (!q || q.length < 1) return [];
    return api('/api/stocks/search?q=' + encodeURIComponent(q));
}

async function fetchQuote(symbol) {
    return api('/api/stocks/' + encodeURIComponent(symbol) + '/quote');
}

async function fetchHistory(symbol, range) {
    return api('/api/stocks/' + encodeURIComponent(symbol) + '/history?range=' + (range || '1M'));
}

async function fetchCompany(symbol) {
    return api('/api/stocks/' + encodeURIComponent(symbol) + '/company');
}

async function fetchMarketStatus() {
    return api('/api/market/status');
}

async function fetchPredict(symbol, prices) {
    return api('/api/predict', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ symbol, prices, horizonDays: 1 })
    });
}

async function fetchForecast(symbol, prices) {
    return api('/api/forecast', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ symbol, prices })
    });
}

async function fetchPredictedVsActual(symbol, days = 14) {
    return api('/api/stocks/' + encodeURIComponent(symbol) + '/predicted-vs-actual?days=' + days);
}

function renderMarketStatus(data) {
    marketStatusEl.className = 'market-status ' + (data.open ? 'open' : 'closed');
    marketStatusEl.querySelector('.status-text').textContent = data.status + ' – ' + data.message;
}

function renderCompany(data) {
    companyName.textContent = data.name || data.symbol;
    companySector.textContent = (data.sector || '') + (data.industry ? ' · ' + data.industry : '');
    companyDesc.textContent = data.description || '—';
}

function renderQuote(data) {
    symbolDisplay.textContent = data.symbol;
    currentPrice.textContent = '$' + (data.price != null ? Number(data.price).toFixed(2) : '—');
    const ch = data.change != null ? Number(data.change) : 0;
    const pct = data.changePercent != null ? Number(data.changePercent) : 0;
    priceChange.textContent = (ch >= 0 ? '+' : '') + ch.toFixed(2) + ' (' + (pct >= 0 ? '+' : '') + pct.toFixed(2) + '%)';
    priceChange.className = 'price-change ' + (ch >= 0 ? 'up' : 'down');
    priceUpdated.textContent = data.updatedAt ? 'Updated ' + data.updatedAt.slice(0, 19).replace('T', ' ') : '';
}

function renderNextDayPrediction(data) {
    nextDayPrice.textContent = data ? '$' + Number(data.predictedPrice).toFixed(2) : '—';
    nextDayRange.textContent = data ? '95% interval: $' + Number(data.confidenceLow).toFixed(2) + ' – $' + Number(data.confidenceHigh).toFixed(2) : '';
}

function renderForecast(data) {
    if (!data || !data.forecast || !data.forecast.length) {
        forecastList.innerHTML = '<p class="muted">No forecast</p>';
        return;
    }
    forecastList.innerHTML = data.forecast.map(f =>
        '<div><span>Day ' + f.day + ' · ' + (f.date || '') + '</span><span>$' + Number(f.predictedPrice).toFixed(2) + '</span></div>'
    ).join('');
}

const gridColor = 'rgba(255,255,255,0.06)';
const textColor = '#8888a0';

function drawLineChart(labels, closes) {
    const ctx = document.getElementById('stockChart').getContext('2d');
    if (stockChart) stockChart.destroy();
    stockChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels,
            datasets: [{
                label: 'Close',
                data: closes,
                borderColor: '#00d4aa',
                backgroundColor: 'rgba(0, 212, 170, 0.1)',
                fill: true,
                tension: 0.2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: {
                x: { grid: { color: gridColor }, ticks: { color: textColor, maxTicksLimit: 10 } },
                y: { grid: { color: gridColor }, ticks: { color: textColor } }
            }
        }
    });
}

function drawCandlestickChart(history) {
    const ctx = document.getElementById('stockChart').getContext('2d');
    if (stockChart) stockChart.destroy();
    const labels = history.map(p => p.date);
    const barData = history.map(p => [p.low, p.high]);
    const colors = history.map(p => p.close >= p.open ? 'rgba(0, 212, 170, 0.85)' : 'rgba(255, 107, 107, 0.85)');
    stockChart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels,
            datasets: [{
                label: 'OHLC',
                data: barData,
                backgroundColor: colors,
                borderColor: colors.map(c => c.replace('0.85', '1')),
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: {
                x: { grid: { color: gridColor }, ticks: { color: textColor, maxTicksLimit: 10 } },
                y: { grid: { color: gridColor }, ticks: { color: textColor } }
            },
            barPercentage: 0.8,
            categoryPercentage: 0.9
        }
    });
}

function drawChart() {
    const h = state.history;
    if (!h || h.length === 0) return;
    const labels = h.map(p => p.date);
    const closes = h.map(p => p.close);
    if (state.chartType === 'candlestick') {
        drawCandlestickChart(h);
    } else {
        drawLineChart(labels, closes);
    }
}

function drawComparisonChart(points) {
    const ctx = document.getElementById('comparisonChart');
    if (!ctx) return;
    const cctx = ctx.getContext('2d');
    if (comparisonChart) comparisonChart.destroy();
    if (!points || points.length === 0) {
        comparisonChart = new Chart(cctx, {
            type: 'line',
            data: { labels: [], datasets: [] },
            options: { responsive: true, maintainAspectRatio: false }
        });
        return;
    }
    const labels = points.map(p => p.date);
    comparisonChart = new Chart(cctx, {
        type: 'line',
        data: {
            labels,
            datasets: [
                { label: 'Predicted', data: points.map(p => p.predicted), borderColor: '#00d4aa', backgroundColor: 'rgba(0,212,170,0.1)', fill: true, tension: 0.2 },
                { label: 'Actual', data: points.map(p => p.actual), borderColor: '#f0a050', backgroundColor: 'rgba(240,160,80,0.1)', fill: true, tension: 0.2 }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: true, position: 'top' } },
            scales: {
                x: { grid: { color: gridColor }, ticks: { color: textColor, maxTicksLimit: 8 } },
                y: { grid: { color: gridColor }, ticks: { color: textColor } }
            }
        }
    });
}

async function loadSymbol(symbol) {
    state.symbol = symbol;
    setStatus('Loading ' + symbol + '…');
    try {
        const [quote, history, company, pred, forecast, pva] = await Promise.all([
            fetchQuote(symbol),
            fetchHistory(symbol, state.range),
            fetchCompany(symbol),
            fetchHistory(symbol, '1M').then(h => {
                const closes = (h || []).map(p => p.close);
                return closes.length >= 5 ? fetchPredict(symbol, closes) : null;
            }),
            fetchHistory(symbol, '1M').then(h => {
                const closes = (h || []).map(p => p.close);
                return closes.length >= 5 ? fetchForecast(symbol, closes) : null;
            }),
            fetchPredictedVsActual(symbol, 14)
        ]);
        state.quote = quote;
        state.history = history || [];
        state.company = company;
        renderQuote(quote);
        renderCompany(company);
        renderNextDayPrediction(pred);
        renderForecast(forecast);
        drawChart();
        drawComparisonChart(pva || []);
        setStatus('');
    } catch (e) {
        setStatus(e.message || 'Failed to load ' + symbol, true);
    }
}

searchInput.addEventListener('input', () => {
    clearTimeout(searchDebounce);
    const q = searchInput.value.trim();
    searchResults.classList.remove('visible');
    if (q.length < 1) return;
    searchDebounce = setTimeout(async () => {
        try {
            const list = await fetchSearch(q);
            searchResults.innerHTML = list.length
                ? list.map(r => '<li data-symbol="' + r.symbol + '">' + r.symbol + ' <span class="muted">' + (r.name || '') + '</span></li>').join('')
                : '<li class="muted">No results</li>';
            searchResults.classList.add('visible');
        } catch (_) {
            searchResults.innerHTML = '<li class="muted">Search failed</li>';
            searchResults.classList.add('visible');
        }
    }, 250);
});

searchResults.addEventListener('click', (e) => {
    const li = e.target.closest('li[data-symbol]');
    if (li) {
        searchInput.value = li.dataset.symbol;
        searchResults.classList.remove('visible');
        loadSymbol(li.dataset.symbol);
    }
});

document.querySelectorAll('.range-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.range-btn').forEach(b => b.classList.remove('active'));
        btn.classList.add('active');
        state.range = btn.dataset.range;
        fetchHistory(state.symbol, state.range).then(h => {
            state.history = h || [];
            drawChart();
        }).catch(() => setStatus('Failed to load history', true));
    });
});

document.querySelectorAll('.chart-type-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.chart-type-btn').forEach(b => b.classList.remove('active'));
        btn.classList.add('active');
        state.chartType = btn.dataset.type;
        drawChart();
    });
});

fetchMarketStatus().then(renderMarketStatus).catch(() => {
    marketStatusEl.querySelector('.status-text').textContent = 'Status unknown';
});

loadSymbol(state.symbol);

fetch(API_BASE + '/api/health').then(r => r.json()).then(() => {}).catch(() => setStatus('Backend not reachable. Start with: mvn spring-boot:run', true));
