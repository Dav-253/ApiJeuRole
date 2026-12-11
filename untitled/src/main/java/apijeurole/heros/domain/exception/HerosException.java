package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;
import apijeurole.commun.domain.ErreurMetier;

public abstract class HerosException extends ErreurMetier {
    protected HerosException(String code, CategorieErreur categorie, String description) {
        super(code, categorie, description);
    }
}
