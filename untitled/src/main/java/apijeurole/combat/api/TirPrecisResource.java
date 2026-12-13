package apijeurole.combat.api;

import apijeurole.combat.api.dto.AttackResponse;
import apijeurole.combat.api.dto.AttaqueRequest;
import apijeurole.combat.application.AttaquerService;
import apijeurole.commun.api.Authentification;
import apijeurole.commun.api.Requetes;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

import java.util.UUID;

@Path("/heroes/{heroId}/precise-shots")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TirPrecisResource {

    private final AttaquerService attaquerService;

    public TirPrecisResource(AttaquerService attaquerService) {
        this.attaquerService = attaquerService;
    }

    @POST
    public AttackResponse tirerPrecis(@PathParam("heroId") UUID heroId, AttaqueRequest requete,
                                      @Context SecurityContext contexte) {
        UUID joueurId = Authentification.joueurId(contexte);
        UUID cibleId = Requetes.uuidObligatoire(requete == null ? null : requete.targetHeroId, "targetHeroId");
        return AttackResponse.de(attaquerService.tirerPrecis(joueurId, heroId, cibleId));
    }
}
