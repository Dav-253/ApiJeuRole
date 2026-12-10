package apijeurole.combat.api;

import apijeurole.combat.application.AttaquerService;
import apijeurole.commun.api.Authentification;
import apijeurole.commun.domain.RequeteInvalideException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

import java.util.UUID;

/** H9 : POST /heroes/{heroId}/attacks, où heroId est l'attaquant. 200 même quand l'attaque rate. */
@Path("/heroes/{heroId}/attacks")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CombatResource {

    private final AttaquerService attaquerService;

    public CombatResource(AttaquerService attaquerService) {
        this.attaquerService = attaquerService;
    }

    @POST
    public AttackResponse attaquer(@PathParam("heroId") UUID heroId, AttaqueRequest requete,
                                   @Context SecurityContext contexte) {
        UUID joueurId = Authentification.joueurId(contexte);
        if (requete == null || requete.targetHeroId == null || requete.targetHeroId.isBlank()) {
            throw new RequeteInvalideException("Le champ targetHeroId est obligatoire.");
        }
        return AttackResponse.de(attaquerService.attaquer(joueurId, heroId, lireUuid(requete.targetHeroId)));
    }

    private static UUID lireUuid(String valeur) {
        try {
            return UUID.fromString(valeur);
        } catch (IllegalArgumentException e) {
            throw new RequeteInvalideException("Le champ targetHeroId n'est pas un identifiant valide.");
        }
    }
}