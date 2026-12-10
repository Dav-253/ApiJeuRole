package apijeurole.heros.api.dto;

import apijeurole.heros.domain.Heros;

public record HeroSummaryResponse(String id, String name, String species, String heroClass, int level) {
    public static HeroSummaryResponse de(Heros heros) {
        return new HeroSummaryResponse(heros.getId().toString(), heros.getNom(), heros.getEspece().code(),
                heros.getClasseHeros().code(), heros.getNiveauActuel());
    }
}
