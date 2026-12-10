package apijeurole.combat.domain.exception;

import apijeurole.commun.domain.CategorieErreur;
import apijeurole.commun.domain.ErreurMetier;

public abstract class CombatException extends ErreurMetier {
    protected CombatException(String code, CategorieErreur categorie, String description) {
        super(code, categorie, description);
    }
}
