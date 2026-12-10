package apijeurole.heros.api;

import apijeurole.heros.application.HerosService.UtilisationObjet;

/** Résultat de l'utilisation d'une potion (H6) : {@code healed} est le nombre de points de vie réellement récupérés. */
public record ItemUseResponse(String equipmentId, int healed, HeroSheetResponse.HitPoints hitPoints) {

    public static ItemUseResponse de(UtilisationObjet utilisation) {
        return new ItemUseResponse(utilisation.equipementId(), utilisation.soigne(),
                new HeroSheetResponse.HitPoints(utilisation.pvActuel(), utilisation.pvMax()));
    }
}