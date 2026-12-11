package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class NomDejaUtiliseException extends HerosException {
    public NomDejaUtiliseException(String message) {
        super("HERO_NAME_TAKEN", CategorieErreur.CONFLIT, message);
    }
}
