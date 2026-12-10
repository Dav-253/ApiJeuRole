package apijeurole.heros.api;

import apijeurole.commun.api.Authentification;
import apijeurole.commun.domain.RequeteInvalideException;
import apijeurole.heros.application.HerosService;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import java.net.URI;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Routes des héros. L'identifiant du joueur vient du jeton, jamais du corps de la requête. */
@Path("/heroes")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class HerosResource {

    private final HerosService herosService;

    public HerosResource(HerosService herosService) {
        this.herosService = herosService;
    }

    /** H1 : 201 + Location: /heroes/{id} + la fiche. */
    @POST
    public Response creer(CreerHerosRequest requete, @Context SecurityContext contexte) {
        UUID joueurId = Authentification.joueurId(contexte);
        if (requete == null) {
            throw new RequeteInvalideException("Le corps de la requête est obligatoire.");
        }
        exiger(requete.name, "Le nom est obligatoire.");
        exiger(requete.species, "L'espèce est obligatoire.");
        exiger(requete.heroClass, "La classe est obligatoire.");
        exiger(requete.abilities, "Les six caractéristiques sont obligatoires.");
        Heros heros = herosService.creerHeros(joueurId, requete.name, requete.species, requete.heroClass,
                caracteristiques(requete.abilities));
        return Response.created(URI.create("/heroes/" + heros.getId()))
                .entity(HeroSheetResponse.de(heros))
                .build();
    }

    /** H2 : les héros du joueur connecté, du plus ancien au plus récent. */
    @GET
    public List<HeroSummaryResponse> lister(@Context SecurityContext contexte) {
        return herosService.listerHeros(Authentification.joueurId(contexte)).stream()
                .map(HeroSummaryResponse::de)
                .toList();
    }

    /** H3 : la fiche d'un de ses héros (403 FORBIDDEN pour celui d'un autre joueur, 404 HERO_NOT_FOUND). */
    @GET
    @Path("{heroId}")
    public HeroSheetResponse consulter(@PathParam("heroId") UUID heroId, @Context SecurityContext contexte) {
        return HeroSheetResponse.de(herosService.consulterHeros(Authentification.joueurId(contexte), heroId));
    }

    /** H10 : 201 + la fiche avec l'objet dans l'inventaire (non équipé). */
    @POST
    @Path("{heroId}/inventory")
    public Response ajouterALInventaire(@PathParam("heroId") UUID heroId, EquipementRequest requete,
                                        @Context SecurityContext contexte) {
        UUID joueurId = Authentification.joueurId(contexte);
        Heros heros = herosService.ajouterALInventaire(joueurId, heroId, equipementId(requete));
        return Response.status(201).entity(HeroSheetResponse.de(heros)).build();
    }

    /** H6 : 200 + { equipmentId, healed, hitPoints }. */
    @POST
    @Path("{heroId}/item-uses")
    public ItemUseResponse utiliserObjet(@PathParam("heroId") UUID heroId, EquipementRequest requete,
                                         @Context SecurityContext contexte) {
        return ItemUseResponse.de(herosService.utiliserObjet(
                Authentification.joueurId(contexte), heroId, equipementId(requete)));
    }

    /** H7 : 200 + la fiche avec l'arme à jour. */
    @PUT
    @Path("{heroId}/weapon")
    public HeroSheetResponse equiperArme(@PathParam("heroId") UUID heroId, EquipementRequest requete,
                                         @Context SecurityContext contexte) {
        return HeroSheetResponse.de(herosService.equiperArme(
                Authentification.joueurId(contexte), heroId, equipementId(requete)));
    }

    /** H7 : 200 + la fiche avec l'armure à jour. */
    @PUT
    @Path("{heroId}/armor")
    public HeroSheetResponse equiperArmure(@PathParam("heroId") UUID heroId, EquipementRequest requete,
                                           @Context SecurityContext contexte) {
        return HeroSheetResponse.de(herosService.equiperArmure(
                Authentification.joueurId(contexte), heroId, equipementId(requete)));
    }

    /** H8 : 200 + la fiche sans arme (weapon vaut null). */
    @DELETE
    @Path("{heroId}/weapon")
    public HeroSheetResponse retirerArme(@PathParam("heroId") UUID heroId, @Context SecurityContext contexte) {
        return HeroSheetResponse.de(herosService.retirerArme(Authentification.joueurId(contexte), heroId));
    }

    /** H8 : 200 + la fiche sans armure (armor vaut null). */
    @DELETE
    @Path("{heroId}/armor")
    public HeroSheetResponse retirerArmure(@PathParam("heroId") UUID heroId, @Context SecurityContext contexte) {
        return HeroSheetResponse.de(herosService.retirerArmure(Authentification.joueurId(contexte), heroId));
    }

    /** L'identifiant d'équipement est obligatoire : sinon 400 INVALID_REQUEST. */
    private static String equipementId(EquipementRequest requete) {
        if (requete == null || requete.equipmentId == null || requete.equipmentId.isBlank()) {
            throw new RequeteInvalideException("Le champ equipmentId est obligatoire.");
        }
        return requete.equipmentId;
    }

    private static Map<TypeCaracteristique, Integer> caracteristiques(CreerHerosRequest.AbilitiesRequest a) {
        Map<TypeCaracteristique, Integer> valeurs = new EnumMap<>(TypeCaracteristique.class);
        valeurs.put(TypeCaracteristique.FORCE, exiger(a.strength, "strength"));
        valeurs.put(TypeCaracteristique.DEXTERITE, exiger(a.dexterity, "dexterity"));
        valeurs.put(TypeCaracteristique.CONSTITUTION, exiger(a.constitution, "constitution"));
        valeurs.put(TypeCaracteristique.INTELLIGENCE, exiger(a.intelligence, "intelligence"));
        valeurs.put(TypeCaracteristique.SAGESSE, exiger(a.wisdom, "wisdom"));
        valeurs.put(TypeCaracteristique.CHARISME, exiger(a.charisma, "charisma"));
        return valeurs;
    }

    private static <T> T exiger(T valeur, String champ) {
        if (valeur == null) {
            throw new RequeteInvalideException(champ.contains(" ") ? champ : "Champ obligatoire : " + champ);
        }
        return valeur;
    }
}