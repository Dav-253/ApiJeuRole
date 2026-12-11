package apijeurole.combat.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class CibleInvalideException extends CombatException {
    public CibleInvalideException() {
        super("INVALID_TARGET", CategorieErreur.REGLE_REFUSEE, "Un héros ne peut pas s'attaquer lui-même.");
    }
}
