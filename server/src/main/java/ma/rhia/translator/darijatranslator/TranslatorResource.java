package ma.rhia.translator.darijatranslator;


import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/translator")
public class TranslatorResource {

    private final GeminiClient gemini = new GeminiClient();

    @POST
    @Path("/translate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public TranslationResponse translate(TranslationRequest request) {

        // Validation de l'entrée
        if (request == null || request.getText() == null || request.getText().isBlank()) {
            throw new BadRequestException(
                    Response.status(Response.Status.BAD_REQUEST)
                            .entity("{\"error\":\"Field 'text' is required\"}")
                            .type(MediaType.APPLICATION_JSON)
                            .build());
        }

        try {
            String translation = gemini.translate(request.getText());
            return new TranslationResponse(request.getText(), translation);
        } catch (Exception e) {
            // 502 = la passerelle (notre service) a échoué à joindre le service en amont (Gemini)
            throw new WebApplicationException(
                    Response.status(Response.Status.BAD_GATEWAY)
                            .entity("{\"error\":\"Translation failed\"}")
                            .type(MediaType.APPLICATION_JSON)
                            .build());
        }
    }
}
