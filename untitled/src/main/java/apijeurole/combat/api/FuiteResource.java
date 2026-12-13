package apijeurole.combat.api;

import apijeurole.combat.api.dto.RetreatResponse;
import apijeurole.combat.application.FuirService;
import apijeurole.commun.api.Authentification;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

import java.util.UUID;

@Path("/heroes/{heroId}/retreats")
@Produces(MediaType.APPLICATION_JSON)
public class FuiteResource {

    private final FuirService fuirService;

    public FuiteResource(FuirService fuirService) {
        this.fuirService = fuirService;
    }

    @POST
    public RetreatResponse fuir(@PathParam("heroId") UUID heroId, @Context SecurityContext contexte) {
        return RetreatResponse.de(fuirService.fuir(Authentification.joueurId(contexte), heroId));
    }
}
