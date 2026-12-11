package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class NomPersonnageInvalideException extends HerosException {
    public NomPersonnageInvalideException(String message) {
        super("INVALID_HERO_NAME", CategorieErreur.REGLE_REFUSEE, message);
    }
}
