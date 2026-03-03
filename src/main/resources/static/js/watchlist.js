const API_BASE = '';
const STORAGE_KEY = 'stock_prediction_watchlist';

function getList() {
    try {
        const raw = localStorage.getItem(STORAGE_KEY);
        return raw ? JSON.parse(raw) : [];
    } catch (_) {
        return [];
    }
}

function setList(symbols) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(symbols));
}

function setStatus(el, msg, isError) {
    if (!el) return;
    el.textContent = msg || '';
    el.classList.toggle('error', !!isError);
}

async function fetchQuote(symbol) {
    const res = await fetch(API_BASE + '/api/stocks/' + encodeURIComponent(symbol) + '/quote');
    if (!res.ok) throw new Error('Failed to fetch quote');
    return res.json();
}

function renderList() {
    const ul = document.getElementById('watchlist');
    const empty = document.getElementById('watchlistEmpty');
    const symbols = getList();
    ul.innerHTML = '';
    empty.style.display = symbols.length ? 'none' : 'block';

    symbols.forEach(symbol => {
        const li = document.createElement('li');
        li.innerHTML = '<span class="symbol">' + symbol + '</span><span class="quote">Loading...</span><button type="button" class="remove" data-symbol="' + symbol + '">Remove</button>';
        ul.appendChild(li);
        fetchQuote(symbol)
            .then(q => {
                const span = li.querySelector('.quote');
                if (span) span.textContent = '$' + Number(q.price).toFixed(2) + ' (' + (q.change >= 0 ? '+' : '') + Number(q.changePercent).toFixed(2) + '%)';
            })
            .catch(() => {
                const span = li.querySelector('.quote');
                if (span) span.textContent = '—';
            });
    });

    ul.querySelectorAll('.remove').forEach(btn => {
        btn.addEventListener('click', () => {
            const sym = btn.dataset.symbol;
            setList(getList().filter(s => s !== sym));
            renderList();
            setStatus(document.getElementById('watchlistStatus'), sym + ' removed.');
        });
    });
}

document.getElementById('watchlistAdd').addEventListener('click', () => {
    const input = document.getElementById('watchlistSymbol');
    const statusEl = document.getElementById('watchlistStatus');
    const symbol = (input.value || '').trim().toUpperCase();
    if (!symbol) {
        setStatus(statusEl, 'Enter a symbol.', true);
        return;
    }
    const list = getList();
    if (list.includes(symbol)) {
        setStatus(statusEl, symbol + ' is already in the watchlist.');
        return;
    }
    list.push(symbol);
    setList(list);
    input.value = '';
    setStatus(statusEl, symbol + ' added.');
    renderList();
});

renderList();
