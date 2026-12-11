package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class ObjetNonUtilisableException extends HerosException {
    public ObjetNonUtilisableException(String description) {
        super("ITEM_NOT_USABLE", CategorieErreur.REGLE_REFUSEE, description);
    }
}
