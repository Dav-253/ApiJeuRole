package apijeurole.combat.domain.exception;

import apijeurole.commun.domain.CategorieErreur;
import apijeurole.commun.domain.ErreurMetier;

/** Racine des erreurs d'attaque (H9) renvoyées au format {"error", "description"}. */
public abstract class CombatException extends ErreurMetier {
    protected CombatException(String code, CategorieErreur categorie, String description) {
        super(code, categorie, description);
    }
}