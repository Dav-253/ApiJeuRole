package apijeurole.combat.api.dto;

import apijeurole.combat.application.FuiteVue;
import jakarta.json.bind.annotation.JsonbNillable;

@JsonbNillable
public record RetreatResponse(String heroId, String gameId, String gameState, String winnerHeroId) {

    public static RetreatResponse de(FuiteVue vue) {
        return new RetreatResponse(
                vue.herosId().toString(),
                vue.partieId().toString(),
                vue.partieTerminee() ? "FINISHED" : "IN_PROGRESS",
                vue.gagnantHerosId() == null ? null : vue.gagnantHerosId().toString());
    }
}
