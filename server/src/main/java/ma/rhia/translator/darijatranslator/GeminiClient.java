package ma.rhia.translator.darijatranslator;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GeminiClient {

    private static final String BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/";

    // Instruction système : définit le "rôle" du LLM
    private static final String SYSTEM_PROMPT =
            "You are a professional translator into Moroccan Arabic (Darija). "
                    + "Translate the user's text into natural, everyday Moroccan Darija. "
                    + "ALWAYS write the translation in Arabic script (Arabic letters). "
                    + "Never use Latin letters, digits such as 3 or 7, or Arabizi. "
                    + "Return ONLY the translation, with no explanation, no quotes and no extra text.";

    // Un seul HttpClient réutilisé (il est thread-safe et coûteux à créer)
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final String apiKey = read("GEMINI_API_KEY");
    private final String model  = readOrDefault("GEMINI_MODEL", "gemini-3.5-flash-lite");

    public String translate(String text) throws IOException, InterruptedException {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY is not configured");
        }

        // 1) Construire le corps JSON attendu par Gemini
        JsonObject body = Json.createObjectBuilder()
                .add("systemInstruction", Json.createObjectBuilder()
                        .add("parts", Json.createArrayBuilder()
                                .add(Json.createObjectBuilder().add("text", SYSTEM_PROMPT))))
                .add("contents", Json.createArrayBuilder()
                        .add(Json.createObjectBuilder()
                                .add("parts", Json.createArrayBuilder()
                                        .add(Json.createObjectBuilder().add("text", text)))))
                .add("generationConfig", Json.createObjectBuilder()
                        .add("temperature", 0.2))   // peu de créativité = traduction fidèle
                .build();

        // 2) Envoyer la requête HTTP
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + model + ":generateContent"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> response =
                HTTP.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Gemini error " + response.statusCode()
                    + ": " + response.body());
        }

        // 3) Extraire candidates[0].content.parts[0].text
        try (JsonReader reader = Json.createReader(new StringReader(response.body()))) {
            JsonObject json = reader.readObject();
            JsonArray candidates = json.getJsonArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                throw new IOException("Gemini returned no candidates (content may be blocked)");
            }
            return candidates.getJsonObject(0)
                    .getJsonObject("content")
                    .getJsonArray("parts")
                    .getJsonObject(0)
                    .getString("text")
                    .trim();
        }
    }

    private static String read(String name) {
        String v = System.getenv(name);
        return (v != null) ? v : System.getProperty(name);
    }

    private static String readOrDefault(String name, String def) {
        String v = read(name);
        return (v == null || v.isBlank()) ? def : v;
    }
}



