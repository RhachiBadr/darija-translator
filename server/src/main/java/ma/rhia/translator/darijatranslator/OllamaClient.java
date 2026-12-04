package ma.rhia.translator.darijatranslator;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class OllamaClient implements TranslationProvider {

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final String baseUrl = TranslationProvider.env("OLLAMA_URL", "http://localhost:11434");
    private final String model   = TranslationProvider.env("OLLAMA_MODEL", "");

    @Override
    public String translate(String text) throws IOException, InterruptedException {
        if (model.isBlank()) {
            throw new IllegalStateException("OLLAMA_MODEL is not configured");
        }

        String prompt = SYSTEM_PROMPT + "\n\nText to translate:\n" + text;

        JsonObject body = Json.createObjectBuilder()
                .add("model", model)
                .add("stream", false)
                .add("messages", Json.createArrayBuilder()
                        .add(Json.createObjectBuilder()
                                .add("role", "user")
                                .add("content", prompt)))
                .add("options", Json.createObjectBuilder().add("temperature", 0.2))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/chat"))
                .timeout(Duration.ofSeconds(120))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Ollama error " + response.statusCode() + ": " + response.body());
        }

        try (JsonReader reader = Json.createReader(new StringReader(response.body()))) {
            return reader.readObject()
                    .getJsonObject("message")
                    .getString("content")
                    .trim();
        }
    }
}
