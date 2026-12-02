package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;
import apijeurole.commun.domain.ErreurMetier;

/** Racine des erreurs du module héros (voir les codes dans les stories H1 à H10, E1, E2). */
public abstract class HerosException extends ErreurMetier {
    protected HerosException(String code, CategorieErreur categorie, String description) {
        super(code, categorie, description);
    }
}