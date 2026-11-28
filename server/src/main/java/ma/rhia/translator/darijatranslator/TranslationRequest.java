package ma.rhia.translator.darijatranslator;

public class TranslationRequest {

    private String text;

    // Constructeur vide obligatoire pour JSON-B
    public TranslationRequest() {
    }

    public TranslationRequest(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}