package ma.rhia.translator.darijatranslator;


import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.logging.Level;
import java.util.logging.Logger;

@Path("/translator")
public class TranslatorResource {

    private static final Logger LOGGER = Logger.getLogger(TranslatorResource.class.getName());
    private final TranslationProvider provider = ProviderFactory.create();

    @POST
    @Path("/translate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public TranslationResponse translate(TranslationRequest request) {
        LOGGER.info("Translation provider: " + provider.getClass().getSimpleName());

        // Validation de l'entrée
        if (request == null || request.getText() == null || request.getText().isBlank()) {
            throw new BadRequestException(
                    Response.status(Response.Status.BAD_REQUEST)
                            .entity("{\"error\":\"Field 'text' is required\"}")
                            .type(MediaType.APPLICATION_JSON)
                            .build());
        }

        try {
            String translation = provider.translate(request.getText());
            TranslationResponse response = new TranslationResponse(request.getText(), translation);
            response.setProvider(provider.getClass().getSimpleName());
            return response;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Translation failed (" + e.getClass().getSimpleName() + ")");
            throw new WebApplicationException(
                    Response.status(Response.Status.BAD_GATEWAY)
                            .entity("{\"error\":\"Translation failed\"}")
                            .type(MediaType.APPLICATION_JSON)
                            .build());
        }
    }
}
