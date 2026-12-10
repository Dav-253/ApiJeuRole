package apijeurole.combat.api;

/** Corps JSON de POST /heroes/{heroId}/attacks : { "targetHeroId": "..." } (champ public pour JSON-B). */
public class AttaqueRequest {
    public String targetHeroId;
}