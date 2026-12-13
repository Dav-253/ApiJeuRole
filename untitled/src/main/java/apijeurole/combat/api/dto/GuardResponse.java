package apijeurole.combat.api.dto;

import apijeurole.combat.application.GardeVue;

public record GuardResponse(String heroId, boolean guarding, int armorClass) {

    public static GuardResponse de(GardeVue vue) {
        return new GuardResponse(vue.herosId().toString(), vue.enGarde(), vue.classeArmure());
    }
}
