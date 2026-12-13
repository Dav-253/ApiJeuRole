package apijeurole.combat.api;

import apijeurole.combat.api.dto.GuardResponse;
import apijeurole.combat.application.GardeService;
import apijeurole.commun.api.Authentification;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

import java.util.UUID;

@Path("/heroes/{heroId}/guards")
@Produces(MediaType.APPLICATION_JSON)
public class GardeResource {

    private final GardeService gardeService;

    public GardeResource(GardeService gardeService) {
        this.gardeService = gardeService;
    }

    @POST
    public GuardResponse seMettreEnGarde(@PathParam("heroId") UUID heroId, @Context SecurityContext contexte) {
        return GuardResponse.de(gardeService.seMettreEnGarde(Authentification.joueurId(contexte), heroId));
    }
}
