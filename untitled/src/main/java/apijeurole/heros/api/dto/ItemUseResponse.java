package apijeurole.heros.api.dto;

import apijeurole.heros.application.UtilisationObjet;

public record ItemUseResponse(String equipmentId, int healed, HeroSheetResponse.HitPoints hitPoints) {

    public static ItemUseResponse de(UtilisationObjet utilisation) {
        return new ItemUseResponse(utilisation.equipementId(), utilisation.soigne(),
                new HeroSheetResponse.HitPoints(utilisation.pvActuel(), utilisation.pvMax()));
    }
}
