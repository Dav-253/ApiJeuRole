package apijeurole.combat.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class CibleIntrouvableException extends CombatException {
    public CibleIntrouvableException() {
        super("TARGET_NOT_FOUND", CategorieErreur.INTROUVABLE, "La cible est introuvable.");
    }
}
