package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class HerosHorsCombatException extends HerosException {
    public HerosHorsCombatException() {
        super("HERO_OUT_OF_COMBAT", CategorieErreur.CONFLIT, "Ce héros est éliminé : il est à 0 point de vie.");
    }
}
