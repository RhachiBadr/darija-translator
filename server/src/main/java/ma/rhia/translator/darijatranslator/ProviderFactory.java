package ma.rhia.translator.darijatranslator;

public final class ProviderFactory {

    private ProviderFactory() { }

    public static TranslationProvider create() {
        String name = TranslationProvider.env("TRANSLATOR_PROVIDER", "gemini");
        return "ollama".equalsIgnoreCase(name) ? new OllamaClient() : new GeminiClient();
    }
}