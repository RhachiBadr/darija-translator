package ma.rhia.translator.darijatranslator;

public class TranslationResponse {

    private String original;
    private String translation;
    private String provider;

    // Constructeur vide obligatoire pour JSON-B
    public TranslationResponse() {
    }

    public TranslationResponse(String original, String translation) {
        this.original = original;
        this.translation = translation;
    }

    public String getOriginal() {
        return original;
    }

    public void setOriginal(String original) {
        this.original = original;
    }

    public String getTranslation() {
        return translation;
    }

    public void setTranslation(String translation) {
        this.translation = translation;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }
}