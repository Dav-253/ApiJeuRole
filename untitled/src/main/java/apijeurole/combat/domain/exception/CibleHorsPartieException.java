package apijeurole.combat.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class CibleHorsPartieException extends CombatException {
    public CibleHorsPartieException() {
        super("TARGET_NOT_IN_SAME_GAME", CategorieErreur.CONFLIT, "La cible n'est pas dans la même partie.");
    }
}
