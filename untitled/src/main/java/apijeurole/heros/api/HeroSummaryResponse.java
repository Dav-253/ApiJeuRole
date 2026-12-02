package apijeurole.heros.api;

import apijeurole.heros.domain.Heros;

/** Un héros dans la liste de ses héros (H2) : nom, espèce, classe et niveau. */
public record HeroSummaryResponse(String id, String name, String species, String heroClass, int level) {

    public static HeroSummaryResponse de(Heros heros) {
        return new HeroSummaryResponse(heros.getId().toString(), heros.getNom(), heros.getEspece().code(),
                heros.getClasseHeros().code(), heros.getNiveauActuel());
    }
}