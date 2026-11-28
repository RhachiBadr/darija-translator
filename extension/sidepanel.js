const DEFAULT_URL =
  "http://localhost:8080/darija-translator-1.0-SNAPSHOT/api/translator/translate";

const $ = (id) => document.getElementById(id);

function setStatus(message, isError = false) {
  $("status").textContent = message;
  $("status").className = isError ? "error" : "";
}

// ----- Réglages (stockés localement dans le navigateur, pas dans le code) -----
async function loadSettings() {
  const s = await chrome.storage.local.get({
    apiUrl: DEFAULT_URL, username: "", password: ""
  });
  $("apiUrl").value = s.apiUrl;
  $("username").value = s.username;
  $("password").value = s.password;
  return s;
}

async function saveSettings() {
  await chrome.storage.local.set({
    apiUrl: $("apiUrl").value.trim(),
    username: $("username").value.trim(),
    password: $("password").value
  });
  setStatus("Réglages enregistrés.");
}

// ----- Appel à l'API REST -----
async function translate() {
  const text = $("input").value.trim();
  if (!text) {
    setStatus("Saisissez ou sélectionnez du texte à traduire.", true);
    $("input").focus();
    return;
  }

  const { apiUrl, username, password } = await chrome.storage.local.get({
    apiUrl: DEFAULT_URL, username: "", password: ""
  });

  if (!username || !password) {
    setStatus("Renseigne d'abord l'utilisateur et le mot de passe dans les réglages.", true);
    return;
  }

  setStatus("Traduction en cours...");
  $("output").textContent = "";
  $("translateBtn").disabled = true;
  $("translateBtn").textContent = "Traduction...";
  $("copyBtn").disabled = true;

  try {
    const response = await fetch(apiUrl, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        // Basic Auth : "utilisateur:motdepasse" encodé en base64
        "Authorization": "Basic " + btoa(username + ":" + password)
      },
      body: JSON.stringify({ text })
    });

    if (response.status === 401) {
      throw new Error("Identifiants incorrects (401). Vérifie les réglages.");
    }
    if (!response.ok) {
      throw new Error("Erreur du serveur (" + response.status + ").");
    }

    const data = await response.json();
    $("output").textContent = data.translation;
    $("copyBtn").disabled = !data.translation;
    setStatus("");
  } catch (error) {
    // "Failed to fetch" = serveur éteint ou mauvaise URL
    setStatus(error.message === "Failed to fetch"
      ? "Serveur injoignable : WildFly est-il démarré ? L'URL est-elle correcte ?"
      : error.message, true);
  } finally {
    $("translateBtn").disabled = false;
    $("translateBtn").textContent = "Traduire";
  }
}

// ----- Récupérer le texte sélectionné -----
async function consumePendingText() {
  const { pendingText } = await chrome.storage.session.get("pendingText");
  if (!pendingText) return false;
  await chrome.storage.session.remove("pendingText");
  $("input").value = pendingText;
  translate();
  return true;
}

async function grabPageSelection() {
  try {
    const [tab] = await chrome.tabs.query({ active: true, currentWindow: true });
    const [{ result }] = await chrome.scripting.executeScript({
      target: { tabId: tab.id },
      func: () => window.getSelection().toString()
    });
    if (result && result.trim()) {
      $("input").value = result.trim();
      translate();
    } else {
      setStatus("Aucun texte sélectionné sur la page.");
    }
  } catch (e) {
    setStatus("Impossible de lire la sélection de cette page.", true);
  }
}

// ----- Initialisation -----
$("translateBtn").addEventListener("click", translate);
$("selectionBtn").addEventListener("click", grabPageSelection);
$("saveBtn").addEventListener("click", saveSettings);
$("copyBtn").addEventListener("click", async () => {
  const text = $("output").textContent;
  if (!text) return;

  await navigator.clipboard.writeText(text);
  $("copyBtn").textContent = "Copié";
  setStatus("Traduction copiée.");
  setTimeout(() => {
    $("copyBtn").textContent = "Copier";
  }, 1600);
});

// Si le panneau est déjà ouvert quand on fait clic droit > Traduire
chrome.storage.onChanged.addListener((changes, area) => {
  if (area === "session" && changes.pendingText && changes.pendingText.newValue) {
    consumePendingText();
  }
});

(async () => {
  await loadSettings();
  const hadPending = await consumePendingText();
  if (!hadPending) await grabPageSelection();
})();