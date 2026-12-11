package apijeurole.partie.domain.exception;

import apijeurole.commun.domain.CategorieErreur;
import apijeurole.commun.domain.ErreurMetier;

public abstract class PartieException extends ErreurMetier {
    protected PartieException(String code, CategorieErreur categorie, String description) {
        super(code, categorie, description);
    }
}
