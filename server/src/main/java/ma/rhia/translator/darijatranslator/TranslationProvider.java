package ma.rhia.translator.darijatranslator;

import java.io.IOException;

public interface TranslationProvider {

    String SYSTEM_PROMPT =
            "You are a professional translator into Moroccan Arabic (Darija). "
          + "Translate the user's text into natural, everyday Moroccan Darija. "
          + "ALWAYS write the translation in Arabic script (Arabic letters). "
          + "Never use Latin letters, digits such as 3 or 7, or Arabizi. "
          + "Return ONLY the translation, with no explanation, no quotes and no extra text.";

    String translate(String text) throws IOException, InterruptedException;

    static String env(String name, String def) {
        String v = System.getenv(name);
        if (v == null || v.isBlank()) v = System.getProperty(name);
        return (v == null || v.isBlank()) ? def : v;
    }
}
