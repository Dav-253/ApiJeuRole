package apijeurole.partie.api;

import apijeurole.commun.api.Authentification;
import apijeurole.partie.application.ConsulterPartieQuery;
import apijeurole.partie.application.ConsulterPartieUseCase;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import java.util.UUID;

@Path("/games")
@Produces(MediaType.APPLICATION_JSON)
public class PartieRessource {

    private final ConsulterPartieUseCase consulterPartieUseCase;
    private final PartieResponseMapper responseMapper;

    public PartieRessource(ConsulterPartieUseCase consulterPartieUseCase, PartieResponseMapper responseMapper) {
        this.consulterPartieUseCase = consulterPartieUseCase;
        this.responseMapper = responseMapper;
    }

    /** P2 : 200 + la partie ; 403 FORBIDDEN sans héros dans la partie ; 404 GAME_NOT_FOUND. */
    @GET
    @Path("{gameId}")
    public Response consulterPartie(@PathParam("gameId") UUID gameId, @Context SecurityContext contexte) {
        UUID joueurId = Authentification.joueurId(contexte);
        return Response.ok(responseMapper.toResponse(
                consulterPartieUseCase.execute(new ConsulterPartieQuery(gameId, joueurId)))).build();
    }
}
