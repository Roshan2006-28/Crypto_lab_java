/* ============================================================
   CRYPTO LAB — MAIN APPLICATION JAVASCRIPT
   ============================================================ */

// ==================== CONFIG ====================
const API_BASE = 'http://localhost:8080/api';

// ==================== STATE ====================
const State = {
  token: localStorage.getItem('cl_token') || null,
  user:  JSON.parse(localStorage.getItem('cl_user') || 'null'),
  setAuth(token, user) {
    this.token = token; this.user = user;
    localStorage.setItem('cl_token', token);
    localStorage.setItem('cl_user', JSON.stringify(user));
  },
  clearAuth() {
    this.token = null; this.user = null;
    localStorage.removeItem('cl_token');
    localStorage.removeItem('cl_user');
  },
  isLoggedIn() { return !!this.token && !!this.user; }
};

// ==================== API CLIENT ====================
const Api = {
  async request(method, path, body = null, auth = true) {
    const headers = { 'Content-Type': 'application/json' };
    if (auth && State.token) headers['Authorization'] = 'Bearer ' + State.token;
    const opts = { method, headers };
    if (body) opts.body = JSON.stringify(body);
    try {
      const res = await fetch(API_BASE + path, opts);
      const data = await res.json();
      if (!res.ok) throw new Error(data.error || 'Request failed');
      return data;
    } catch (err) {
      throw err;
    }
  },
  post:   (path, body, auth) => Api.request('POST', path, body, auth),
  get:    (path, auth)       => Api.request('GET',  path, null, auth),
  delete: (path, auth)       => Api.request('DELETE', path, null, auth),
};

// ==================== ROUTER ====================
const Router = {
  pages: {},
  register(id, el) { this.pages[id] = el; },
  go(id) {
    // Auth guard
    if (!['intro','login','register'].includes(id) && !State.isLoggedIn()) {
      id = 'login';
    }
    Object.values(this.pages).forEach(p => p.classList.remove('active'));
    if (this.pages[id]) {
      this.pages[id].classList.add('active');
      PageHandlers[id] && PageHandlers[id]();
    }
    window.scrollTo(0, 0);
  }
};

// ==================== UI HELPERS ====================
const UI = {
  showAlert(id, type, msg) {
    const el = document.getElementById(id);
    if (!el) return;
    el.className = `alert alert-${type} show`;
    el.textContent = msg;
    if (type === 'success') setTimeout(() => el.classList.remove('show'), 4000);
  },
  hideAlert(id) {
    const el = document.getElementById(id);
    if (el) el.classList.remove('show');
  },
  show(id) { const el=document.getElementById(id); if(el) el.classList.remove('hidden'); },
  hide(id) { const el=document.getElementById(id); if(el) el.classList.add('hidden'); },
  val(id)  { const el=document.getElementById(id); return el ? el.value.trim() : ''; },
  set(id, v) { const el=document.getElementById(id); if(el) el.textContent = v; },
  html(id, v) { const el=document.getElementById(id); if(el) el.innerHTML = v; }
};

// ==================== AUTH HANDLERS ====================
async function handleRegister() {
  UI.hideAlert('reg-alert');
  const name = UI.val('r-name'), email = UI.val('r-email'),
        username = UI.val('r-user'), password = UI.val('r-pass');
  if (!name||!email||!username||!password) {
    return UI.showAlert('reg-alert','error','All fields are required.');
  }
  try {
    const data = await Api.post('/auth/register', {name, email, username, password}, false);
    State.setAuth(data.token, { id: data.userId, username: data.username, name: data.name });
    UI.showAlert('reg-alert','success','Account created! Redirecting...');
    setTimeout(() => Router.go('dashboard'), 900);
  } catch(e) { UI.showAlert('reg-alert','error', e.message); }
}

async function handleLogin() {
  UI.hideAlert('login-alert');
  const username = UI.val('l-user'), password = UI.val('l-pass');
  if (!username||!password) return UI.showAlert('login-alert','error','Enter credentials.');
  try {
    const data = await Api.post('/auth/login', {username, password}, false);
    State.setAuth(data.token, { id: data.userId, username: data.username, name: data.name });
    Router.go('dashboard');
  } catch(e) { UI.showAlert('login-alert','error', e.message); }
}

function handleLogout() {
  State.clearAuth();
  Router.go('login');
}

// ==================== KEY HINTS ====================
const KEY_HINTS = {
  caesar:         'Integer shift 1–25 (default: 3). E.g. key=3: A→D',
  additive:       'Integer shift value 0–25',
  multiplicative: 'Odd integer coprime to 26 — valid: 3,5,7,9,11,15,17,19,21,23,25',
  affine:         'Two comma-separated values "a,b" — e.g. 3,5 (a must be coprime to 26)',
  autokey:        'Keyword (letters only) e.g. KEY or SECRET',
  railfence:      'Number of rails e.g. 3',
  columnar:       'Keyword e.g. SECRET (determines column order)',
  otp:            'Any string key — XORed byte-by-byte with the message',
  stream:         'Numeric seed for PRNG keystream e.g. 42',
  block:          'Any keyword — used to derive a byte constant',
  rsa:            'No key needed — uses built-in demo keys (p=61, q=53, e=17)',
  elgamal:        'Private key integer e.g. 7 (used as x in g^x mod p)',
  entropy:        'No key needed — entropy is auto-calculated',
  digital_sig:    'Signing key (any integer) e.g. 42',
};

function updateKeyHint(prefix) {
  const algo = document.getElementById(prefix + '-algo')?.value;
  const hint = document.getElementById(prefix + '-key-hint');
  if (hint && algo) hint.textContent = KEY_HINTS[algo] || '';
}

// ==================== ENCRYPT ====================
async function handleEncrypt() {
  const text = UI.val('enc-text'), algo = UI.val('enc-algo'), key = UI.val('enc-key');
  if (!text) return UI.showAlert('enc-alert','error','Enter some text to encrypt.');
  UI.hide('enc-result-wrap'); UI.show('enc-loading');
  try {
    const data = await Api.post('/crypto/encrypt', { text, algorithm: algo, key });
    renderCryptoResult('enc', data);
  } catch(e) {
    UI.showAlert('enc-alert','error', e.message);
  } finally { UI.hide('enc-loading'); }
}

// ==================== DECRYPT ====================
async function handleDecrypt() {
  const text = UI.val('dec-text'), algo = UI.val('dec-algo'), key = UI.val('dec-key');
  if (!text) return UI.showAlert('dec-alert','error','Enter ciphertext to decrypt.');
  UI.hide('dec-result-wrap'); UI.show('dec-loading');
  try {
    const data = await Api.post('/crypto/decrypt', { text, algorithm: algo, key });
    renderCryptoResult('dec', data);
  } catch(e) {
    UI.showAlert('dec-alert','error', e.message);
  } finally { UI.hide('dec-loading'); }
}

function renderCryptoResult(prefix, data) {
  const algoNames = {
    caesar:'Caesar Cipher', additive:'Additive Cipher', multiplicative:'Multiplicative Cipher',
    affine:'Affine Cipher', autokey:'Autokey Cipher', railfence:'Rail Fence Cipher',
    columnar:'Columnar Transposition', otp:'One Time Pad', stream:'Stream Cipher',
    block:'Block Cipher', rsa:'RSA Cryptosystem', elgamal:'ElGamal Cryptosystem',
    digital_sig:'Digital Signature', entropy:'Entropy Analysis'
  };
  UI.set(prefix+'-res-algo', algoNames[data.algorithm] || data.algorithm);
  document.getElementById(prefix+'-res-input').textContent = data.inputText;
  document.getElementById(prefix+'-res-output').textContent = data.outputText;
  // Entropy bar
  if (prefix === 'enc') {
    const ent = data.entropy || 0;
    const pct = Math.min(100, (ent / 4.7 * 100)).toFixed(1);
    const bar = document.getElementById('enc-entropy-bar');
    if (bar) bar.style.width = pct + '%';
    UI.set('enc-entropy-val', `Output entropy: ${ent.toFixed(3)} bits/symbol (${pct}% of max)`);
  }
  UI.show(prefix + '-result-wrap');
}

// ==================== HISTORY PAGE ====================
async function loadHistory() {
  UI.show('hist-loading'); UI.hide('hist-table-wrap'); UI.hide('hist-empty');
  try {
    const data = await Api.get('/history');
    const rows = data.history || [];
    if (!rows.length) {
      UI.hide('hist-loading'); UI.show('hist-empty'); return;
    }
    const tbody = document.getElementById('hist-body');
    if (tbody) {
      tbody.innerHTML = rows.map((r, i) => `
        <tr>
          <td class="font-mono text-muted">${i + 1}</td>
          <td><span class="badge ${r.operationType==='ENCRYPT'?'badge-green':'badge-blue'}">${r.operationType}</span></td>
          <td class="text-accent2">${r.cipherType}</td>
          <td title="${escHtml(r.inputText)}">${escHtml(r.inputText?.substring(0,35))}${r.inputText?.length>35?'…':''}</td>
          <td class="font-mono" title="${escHtml(r.outputText)}">${escHtml(r.outputText?.substring(0,35))}${r.outputText?.length>35?'…':''}</td>
          <td class="font-mono text-muted">${r.keyValue || '-'}</td>
          <td class="text-muted" style="white-space:nowrap;font-size:.75rem">${r.createdAt?.replace('T',' ').substring(0,19) || '-'}</td>
        </tr>`).join('');
    }
    UI.hide('hist-loading'); UI.show('hist-table-wrap');
  } catch(e) {
    UI.hide('hist-loading');
    UI.html('hist-body','<tr><td colspan="7" style="text-align:center;color:var(--danger);padding:1.5rem">Failed to load history: '+escHtml(e.message)+'</td></tr>');
    UI.show('hist-table-wrap');
  }
}

// ==================== DASHBOARD STATS ====================
async function loadDashStats() {
  try {
    const data = await Api.get('/history/stats');
    UI.set('stat-total',   data.total   || 0);
    UI.set('stat-encrypt', data.encrypted || 0);
    UI.set('stat-decrypt', data.decrypted || 0);
  } catch(e) { /* silently fail stats */ }
  try {
    const hist = await Api.get('/history');
    const rows = (hist.history || []).slice(0, 5);
    const recent = document.getElementById('dash-recent');
    if (!recent) return;
    if (!rows.length) {
      recent.innerHTML = '<div style="text-align:center;padding:2rem;color:var(--text3)">No operations yet — start encrypting!</div>';
      return;
    }
    recent.innerHTML = `
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr><th>Type</th><th>Algorithm</th><th>Input</th><th>Output</th><th>Time</th></tr></thead>
          <tbody>${rows.map(r=>`<tr>
            <td><span class="badge ${r.operationType==='ENCRYPT'?'badge-green':'badge-blue'}">${r.operationType}</span></td>
            <td class="text-accent2">${r.cipherType}</td>
            <td>${escHtml(r.inputText?.substring(0,30))}…</td>
            <td class="font-mono">${escHtml(r.outputText?.substring(0,30))}…</td>
            <td class="text-muted" style="font-size:.75rem">${r.createdAt?.substring(0,19).replace('T',' ')||'-'}</td>
          </tr>`).join('')}</tbody>
        </table>
      </div>`;
  } catch(e) { /* silent */ }
}

// ==================== PAGE HANDLERS ====================
const PageHandlers = {
  dashboard: loadDashStats,
  history:   loadHistory,
};

// ==================== ALGO DATA ====================
const ALGORITHMS = [
  { name:'Caesar Cipher',         cat:'Classical Cipher',
    desc:'Substitution cipher where each letter is shifted by a fixed position. Julius Caesar used a shift of 3. One of the oldest known ciphers.',
    formula:'C = (P + K) mod 26\nP = (C − K + 26) mod 26',
    example:'Key=3: HELLO → KHOOR' },
  { name:'Additive Cipher',       cat:'Classical Cipher',
    desc:'Identical to the Caesar cipher. The key integer is added modulo 26. Only 26 possible keys — easily brute-forced.',
    formula:'C = (P + K) mod 26',
    example:'Key=13 (ROT13): HELLO → URYYB' },
  { name:'Multiplicative Cipher', cat:'Classical Cipher',
    desc:'Each letter position is multiplied by a key mod 26. Key must be coprime to 26. Without this, decryption is impossible.',
    formula:'C = (P × K) mod 26\nP = (C × K⁻¹) mod 26',
    example:'Key=3: A→A, B→D, C→G, ...' },
  { name:'Affine Cipher',         cat:'Classical Cipher',
    desc:'Combines multiplicative and additive ciphers with two keys: a (multiply) and b (add). Key a must be coprime to 26.',
    formula:'C = (a·P + b) mod 26\nP = a⁻¹ · (C − b) mod 26',
    example:'a=3,b=5: A→H, B→K, C→N' },
  { name:'Autokey Cipher',        cat:'Classical Cipher',
    desc:'Polyalphabetic cipher. Key is the keyword followed by the plaintext itself, eliminating the repeating key weakness of Vigenère.',
    formula:'K_i = plaintext[i − |keyword|] for i ≥ |keyword|',
    example:'Key=KEY: HELLO → RIJVS' },
  { name:'Rail Fence Cipher',     cat:'Transposition Cipher',
    desc:'Writes plaintext in a zigzag pattern across N rails, then reads each row sequentially. Pure transposition — no substitution.',
    formula:'Write diagonally on r rails, read row by row',
    example:'Rails=3: WEAREDISCOVEREDRUNATONCE → WECRLTEERDSOEEFEAABORADICVNE' },
  { name:'Columnar Transposition', cat:'Transposition Cipher',
    desc:'Plaintext is arranged in rows under a keyword. Columns are read out in alphabetical order of keyword characters.',
    formula:'Reorder columns by sorted keyword character positions',
    example:'Key=SECRET: rearranges 6 columns alphabetically' },
  { name:'One Time Pad',          cat:'Modern Cryptography',
    desc:'Provably unbreakable cipher. Each plaintext byte is XORed with a random key byte. Security requires key is random, secret, and never reused.',
    formula:'C = P ⊕ K\nP = C ⊕ K',
    example:'Key must be as long as message; output in hex' },
  { name:'Stream Cipher (XOR)',   cat:'Modern Cryptography',
    desc:'Generates a pseudorandom keystream from a numeric seed using a linear congruential generator, then XORs with plaintext bytes.',
    formula:'KS_i = LCG(seed)\nC_i = P_i ⊕ KS_i',
    example:'Seed=42 → PRNG generates keystream bytes' },
  { name:'Block Cipher',          cat:'Modern Cryptography',
    desc:'Encrypts data in blocks using byte-level substitution derived from the key. Simulates the core concept of AES block operations.',
    formula:'C = E(K, P) per block\nByte: enc = (byte + kc) XOR 0x5A',
    example:'Key="BLOCK" → kc=323; applies to each byte' },
  { name:'RSA Cryptosystem',      cat:'Public Key Cryptography',
    desc:'Asymmetric encryption based on difficulty of integer factorization. Each character is encrypted independently. Demo uses p=61, q=53.',
    formula:'C = Mᵉ mod n\nM = Cᵈ mod n\nn=pq, φ=(p−1)(q−1), e·d≡1 mod φ',
    example:'p=61, q=53, n=3233, e=17, d=2753' },
  { name:'ElGamal Cryptosystem',  cat:'Public Key Cryptography',
    desc:'Asymmetric scheme based on the discrete logarithm problem. Uses an ephemeral random key per encryption. Demo: p=257, g=3.',
    formula:'C=(g^k mod p, M·h^k mod p)\nM=C₂·(C₁^x)⁻¹ mod p',
    example:'p=257, g=3, x=private key, h=g^x mod p' },
  { name:'Digital Signature',     cat:'Security Mechanisms',
    desc:'Provides authentication and non-repudiation. A hash of the message is computed and "signed" with a private key to prove origin.',
    formula:'Sig = Hash(M) XOR (key × 0x1F)\nVerify: recompute and compare',
    example:'Output: message hash + hex signature string' },
  { name:'Entropy Analysis',      cat:'Security Mechanisms',
    desc:'Shannon entropy measures information unpredictability. Higher entropy = harder to predict = stronger cipher output. Max ≈ 4.7 bits for English.',
    formula:'H = −Σ p(x) · log₂ p(x)\nMax entropy for 26 symbols ≈ 4.7 bits',
    example:'Random text → H≈4.7 bits; English prose → H≈4.0' },
];

function renderAlgorithms() {
  const grid = document.getElementById('algo-grid');
  if (!grid) return;
  const catColors = {
    'Classical Cipher':     'badge-green',
    'Transposition Cipher': 'badge-blue',
    'Modern Cryptography':  'badge-yellow',
    'Public Key Cryptography':'badge-red',
    'Security Mechanisms':  'badge-blue',
  };
  grid.innerHTML = ALGORITHMS.map(a => `
    <div class="algo-card">
      <div class="algo-name">${a.name}</div>
      <div class="algo-category"><span class="badge ${catColors[a.cat]||'badge-blue'}">${a.cat}</span></div>
      <div class="algo-desc">${a.desc}</div>
      <div class="algo-formula">${a.formula}</div>
      <div class="algo-example"><b>Example:</b> ${a.example}</div>
    </div>
  `).join('');
}

// ==================== UTILITIES ====================
function escHtml(str) {
  if (!str) return '';
  return str.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
}

// ==================== INIT ====================
document.addEventListener('DOMContentLoaded', () => {
  // Register all pages
  document.querySelectorAll('.page').forEach(p => Router.register(p.id.replace('page-',''), p));

  // ENTER key on intro
  document.addEventListener('keydown', e => {
    if (e.key === 'Enter') {
      const intro = document.getElementById('page-intro');
      if (intro && intro.classList.contains('active')) {
        Router.go(State.isLoggedIn() ? 'dashboard' : 'login');
      }
    }
  });

  // Render algorithms page content once
  renderAlgorithms();

  // Key hint updates
  document.getElementById('enc-algo')?.addEventListener('change', () => updateKeyHint('enc'));
  document.getElementById('dec-algo')?.addEventListener('change', () => updateKeyHint('dec'));
  updateKeyHint('enc'); updateKeyHint('dec');

  // Enter key in auth forms
  document.getElementById('l-pass')?.addEventListener('keydown', e => { if(e.key==='Enter') handleLogin(); });
  document.getElementById('r-pass')?.addEventListener('keydown', e => { if(e.key==='Enter') handleRegister(); });

  // Initial route
  Router.go('intro');
});
