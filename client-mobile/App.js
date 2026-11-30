import { useState } from "react";
import { StatusBar } from "expo-status-bar";
import {
  ActivityIndicator, Button, KeyboardAvoidingView, Platform,
  ScrollView, StyleSheet, Text, TextInput, View,
} from "react-native";

// À adapter : remplace 192.168.1.23 par l'IP de ton PC
const DEFAULT_URL =
  "http://192.168.1.23:8080/darija-translator-1.0-SNAPSHOT/api/translator/translate";

export default function App() {
  const [apiUrl, setApiUrl] = useState(DEFAULT_URL);
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [input, setInput] = useState("");
  const [translation, setTranslation] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  async function translate() {
    const text = input.trim();
    if (!text) return;
    if (!username || !password) {
      setError("Renseigne l'utilisateur et le mot de passe dans les réglages.");
      return;
    }

    setLoading(true);
    setError("");
    setTranslation("");

    // Abandonner si le serveur ne répond pas au bout de 40 s
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 40000);

    try {
      const response = await fetch(apiUrl.trim(), {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: "Basic " + btoa(username + ":" + password),
        },
        body: JSON.stringify({ text }),
        signal: controller.signal,
      });

      if (response.status === 401) {
        throw new Error("Identifiants incorrects (401).");
      }
      if (!response.ok) {
        throw new Error("Erreur du serveur (" + response.status + ").");
      }

      const data = await response.json();
      setTranslation(data.translation);
    } catch (e) {
      if (e.name === "AbortError") {
        setError("Le serveur ne répond pas (délai dépassé).");
      } else if (e.message === "Network request failed") {
        setError("Serveur injoignable : même Wi-Fi ? IP correcte ? WildFly démarré ? Pare-feu ?");
      } else {
        setError(e.message);
      }
    } finally {
      clearTimeout(timer);
      setLoading(false);
    }
  }

  return (
    <KeyboardAvoidingView
      style={styles.flex}
      behavior={Platform.OS === "ios" ? "padding" : undefined}
    >
      <ScrollView contentContainerStyle={styles.container} keyboardShouldPersistTaps="handled">
        <Text style={styles.title}>Traduction vers la Darija</Text>

        <Text style={styles.label}>Texte à traduire</Text>
        <TextInput
          style={[styles.input, styles.multiline]}
          multiline
          value={input}
          onChangeText={setInput}
          placeholder="Écris ton texte ici..."
        />

        <Button title="Traduire" onPress={translate} disabled={loading} />

        {loading && <ActivityIndicator style={styles.spacer} size="large" />}
        {error !== "" && <Text style={styles.error}>{error}</Text>}

        <Text style={styles.label}>Traduction</Text>
        <View style={styles.result}>
          <Text style={styles.resultText} selectable>{translation}</Text>
        </View>

        <Text style={[styles.label, styles.settingsTitle]}>Réglages du serveur</Text>
        <TextInput
          style={styles.input}
          value={apiUrl}
          onChangeText={setApiUrl}
          autoCapitalize="none"
          autoCorrect={false}
          placeholder="URL de l'API"
        />
        <TextInput
          style={styles.input}
          value={username}
          onChangeText={setUsername}
          autoCapitalize="none"
          autoCorrect={false}
          placeholder="Utilisateur"
        />
        <TextInput
          style={styles.input}
          value={password}
          onChangeText={setPassword}
          secureTextEntry
          autoCapitalize="none"
          placeholder="Mot de passe"
        />
      </ScrollView>
      <StatusBar style="auto" />
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: "#fff" },
  container: { padding: 16, paddingTop: 60 },
  title: { fontSize: 22, fontWeight: "bold", marginBottom: 12 },
  label: { fontWeight: "600", marginTop: 14, marginBottom: 6 },
  settingsTitle: { marginTop: 30 },
  input: {
    borderWidth: 1, borderColor: "#ccc", borderRadius: 6,
    padding: 8, marginBottom: 8, fontSize: 16,
  },
  multiline: { height: 110, textAlignVertical: "top" },
  spacer: { marginTop: 12 },
  error: { color: "#b00020", marginTop: 10 },
  result: {
    minHeight: 80, borderWidth: 1, borderColor: "#ccc",
    borderRadius: 6, padding: 10,
  },
  resultText: { fontSize: 20, lineHeight: 32 },
});