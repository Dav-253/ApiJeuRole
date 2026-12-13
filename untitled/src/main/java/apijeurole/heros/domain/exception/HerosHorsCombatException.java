package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class HerosHorsCombatException extends HerosException {
    public HerosHorsCombatException() {
        super("HERO_OUT_OF_COMBAT", CategorieErreur.CONFLIT, "Ce héros ne peut plus combattre : il est éliminé ou a fui la partie.");
    }
}
