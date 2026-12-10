package apijeurole.combat.api;

import apijeurole.combat.application.AttaqueVue;
import jakarta.json.bind.annotation.JsonbNillable;

/**
 * Résultat d'une attaque (H9). {@code itemGained} vaut null sans potion gagnée (aussi quand l'inventaire est plein) ;
 * une attaque ratée a {@code damage} à 0.
 */
@JsonbNillable
public record AttackResponse(
        String attackerId,
        String targetId,
        int roll,
        int attackTotal,
        int targetArmorClass,
        String outcome,
        int damage,
        HitPoints targetHitPoints,
        boolean targetDefeated,
        int experienceGained,
        Item itemGained,
        String gameState) {

    public record HitPoints(int current, int max) {}

    public record Item(String id, String name) {}

    public static AttackResponse de(AttaqueVue vue) {
        return new AttackResponse(
                vue.attaquantId().toString(),
                vue.cibleId().toString(),
                vue.jet(),
                vue.totalAttaque(),
                vue.classeArmureCible(),
                vue.issue().name(),
                vue.degats(),
                new HitPoints(vue.pvActuelsCible(), vue.pvMaxCible()),
                vue.cibleEliminee(),
                vue.experienceGagnee(),
                vue.objetGagne() == null ? null : new Item(vue.objetGagne().id(), vue.objetGagne().nom()),
                vue.partieTerminee() ? "FINISHED" : "IN_PROGRESS");
    }
}