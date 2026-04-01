const API_BASE = "http://localhost:8080/api";

const State = {
  token: localStorage.getItem("cl_token"),
  user: JSON.parse(localStorage.getItem("cl_user") || "null"),
  setAuth(token, user) {
    this.token = token;
    this.user = user;
    localStorage.setItem("cl_token", token);
    localStorage.setItem("cl_user", JSON.stringify(user));
  },
  clearAuth() {
    this.token = null;
    this.user = null;
    localStorage.removeItem("cl_token");
    localStorage.removeItem("cl_user");
  }
};

const ALGORITHMS = [
  ["caesar", "Caesar Cipher"],
  ["additive", "Additive Cipher"],
  ["multiplicative", "Multiplicative Cipher"],
  ["affine", "Affine Cipher"],
  ["autokey", "Autokey Cipher"],
  ["railfence", "Rail Fence Cipher"],
  ["columnar", "Columnar Transposition Cipher"],
  ["otp", "One Time Pad"],
  ["stream", "Stream Cipher using XOR"],
  ["block", "Block Cipher (Substitution Demo)"],
  ["rsa", "RSA Cryptosystem"],
  ["elgamal", "ElGamal Cryptosystem"],
  ["digital_sig", "Digital Signature Scheme"],
  ["entropy", "Entropy Calculation"]
];

async function api(path, method = "GET", body = null, auth = true) {
  const headers = { "Content-Type": "application/json" };
  if (auth && State.token) {
    headers.Authorization = `Bearer ${State.token}`;
  }
  const res = await fetch(`${API_BASE}${path}`, {
    method,
    headers,
    body: body ? JSON.stringify(body) : null
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.error || "Request failed");
  return data;
}

function redirectIfNoAuth() {
  const page = document.body.dataset.page;
  if (!["intro", "login", "register"].includes(page) && !State.token) {
    window.location.href = "login.html";
  }
}

function bindCommonNav() {
  document.querySelectorAll("[data-nav]").forEach((el) => {
    el.addEventListener("click", () => {
      const target = el.dataset.nav;
      if (target === "logout") {
        State.clearAuth();
        window.location.href = "login.html";
      } else {
        window.location.href = `${target}.html`;
      }
    });
  });
}

function fillAlgorithmSelect(selectId) {
  const select = document.getElementById(selectId);
  if (!select) return;
  select.innerHTML = ALGORITHMS.map(([k, label]) => `<option value="${k}">${label}</option>`).join("");
}

function renderSteps(input, output, algorithm) {
  return `1) Input: ${input}\n2) Algorithm Selected: ${algorithm}\n3) Key Scheduling Applied\n4) Cipher Transformation Executed\n5) Output: ${output}`;
}

async function handleRegister(e) {
  e.preventDefault();
  const payload = {
    name: document.getElementById("name").value.trim(),
    email: document.getElementById("email").value.trim(),
    username: document.getElementById("username").value.trim(),
    password: document.getElementById("password").value
  };
  try {
    const data = await api("/auth/register", "POST", payload, false);
    State.setAuth(data.token, { id: data.userId, name: data.name, username: data.username });
    window.location.href = "dashboard.html";
  } catch (err) {
    alert(err.message);
  }
}

async function handleLogin(e) {
  e.preventDefault();
  const payload = {
    username: document.getElementById("username").value.trim(),
    password: document.getElementById("password").value
  };
  try {
    const data = await api("/auth/login", "POST", payload, false);
    State.setAuth(data.token, { id: data.userId, name: data.name, username: data.username });
    window.location.href = "dashboard.html";
  } catch (err) {
    alert(err.message);
  }
}

async function handleEncrypt(e) {
  e.preventDefault();
  const text = document.getElementById("inputText").value;
  const algorithm = document.getElementById("algorithm").value;
  const key = document.getElementById("key").value;
  const data = await api("/crypto/encrypt", "POST", { text, algorithm, key });
  document.getElementById("result").textContent = data.outputText;
  document.getElementById("entropy").textContent = `Entropy: ${Number(data.entropy).toFixed(4)}`;
  document.getElementById("steps").textContent = renderSteps(text, data.outputText, algorithm);
}

async function handleDecrypt(e) {
  e.preventDefault();
  const text = document.getElementById("inputText").value;
  const algorithm = document.getElementById("algorithm").value;
  const key = document.getElementById("key").value;
  const data = await api("/crypto/decrypt", "POST", { text, algorithm, key });
  document.getElementById("result").textContent = data.outputText;
  document.getElementById("steps").textContent = renderSteps(text, data.outputText, algorithm);
}

async function loadDashboard() {
  const user = State.user;
  const who = document.getElementById("welcomeUser");
  if (who && user) who.textContent = `Welcome, ${user.name}`;
  const stats = await api("/history/stats");
  document.getElementById("sTotal").textContent = stats.total;
  document.getElementById("sEnc").textContent = stats.encrypted;
  document.getElementById("sDec").textContent = stats.decrypted;
}

async function loadHistory() {
  const data = await api("/history");
  const rows = data.history || [];
  const tbody = document.getElementById("historyBody");
  tbody.innerHTML = rows.map((r) => `
    <tr>
      <td>${r.inputText || "-"}</td>
      <td>${r.cipherType || "-"}</td>
      <td>${r.keyValue || "-"}</td>
      <td>${r.encryptedText || "-"}</td>
      <td>${r.decryptedText || "-"}</td>
      <td>${(r.createdAt || "").replace("T", " ").slice(0, 19)}</td>
    </tr>
  `).join("");
}

function initIntro() {
  document.addEventListener("keydown", (e) => {
    if (e.key === "Enter") window.location.href = "login.html";
  });
}

function initAlgorithmsPage() {
  const list = document.getElementById("algorithmsList");
  if (!list) return;
  const content = [
    ["Caesar Cipher", "Shift cipher", "C=(P+K) mod 26", "HELLO -> KHOOR (K=3)"],
    ["Additive Cipher", "Same as Caesar", "C=(P+K) mod 26", "ABC -> DEF (K=3)"],
    ["Multiplicative Cipher", "Multiply then mod", "C=(P*K) mod 26", "A->A, B->D (K=3)"],
    ["Affine Cipher", "Linear transform", "C=(aP+b) mod 26", "a=5,b=8"],
    ["Autokey Cipher", "Key extended by plaintext", "Ki from key+plaintext", "KEY + message"],
    ["Rail Fence", "Zig-zag transposition", "Row-wise read", "WEARE... pattern"],
    ["Columnar Transposition", "Column reorder by key", "Sort key columns", "SECRET key"],
    ["One Time Pad", "Perfect secrecy demo", "C=P XOR K", "Equal-length random key"],
    ["Stream Cipher (XOR)", "PRNG keystream", "Ci=Pi XOR KSi", "Seeded stream"],
    ["Block Cipher", "Byte substitution demo", "enc=((b+kc) XOR 0x5A)", "Educational block"],
    ["RSA", "Public-key based", "C=M^e mod n", "n=pq"],
    ["ElGamal", "Discrete log based", "C1=g^k, C2=M*h^k", "p,g,x"],
    ["Digital Signature", "Authenticity check", "Sig=Hash(M,priv)", "Sign and verify"],
    ["Entropy Calculation", "Randomness measure", "H=-sum(p log2 p)", "Higher H => stronger"]
  ];
  list.innerHTML = content.map((c) => `
    <div class="col-md-6 col-lg-4">
      <div class="card h-100 bg-dark text-light border-info">
        <div class="card-body">
          <h5 class="text-info">${c[0]}</h5>
          <p><strong>Description:</strong> ${c[1]}</p>
          <p><strong>Formula:</strong> <code>${c[2]}</code></p>
          <p><strong>Example:</strong> ${c[3]}</p>
        </div>
      </div>
    </div>
  `).join("");
}

document.addEventListener("DOMContentLoaded", () => {
  redirectIfNoAuth();
  bindCommonNav();
  const page = document.body.dataset.page;

  if (page === "intro") initIntro();
  if (page === "register") document.getElementById("registerForm")?.addEventListener("submit", handleRegister);
  if (page === "login") document.getElementById("loginForm")?.addEventListener("submit", handleLogin);
  if (page === "dashboard") loadDashboard().catch((e) => alert(e.message));
  if (page === "encrypt") {
    fillAlgorithmSelect("algorithm");
    document.getElementById("encryptForm")?.addEventListener("submit", (e) => handleEncrypt(e).catch((err) => alert(err.message)));
  }
  if (page === "decrypt") {
    fillAlgorithmSelect("algorithm");
    document.getElementById("decryptForm")?.addEventListener("submit", (e) => handleDecrypt(e).catch((err) => alert(err.message)));
  }
  if (page === "history") loadHistory().catch((e) => alert(e.message));
  if (page === "algorithms") initAlgorithmsPage();
});
