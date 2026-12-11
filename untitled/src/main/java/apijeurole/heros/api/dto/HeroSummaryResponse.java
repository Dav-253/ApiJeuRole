package apijeurole.heros.api.dto;

import apijeurole.heros.application.HerosResumeVue;

public record HeroSummaryResponse(String id, String name, String species, String heroClass, int level) {

    public static HeroSummaryResponse de(HerosResumeVue vue) {
        return new HeroSummaryResponse(vue.id().toString(), vue.nom(), vue.espece(), vue.classe(), vue.niveau());
    }
}
