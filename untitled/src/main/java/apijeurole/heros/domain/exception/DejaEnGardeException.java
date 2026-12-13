package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class DejaEnGardeException extends HerosException {

    public DejaEnGardeException() {
        super("ALREADY_GUARDING", CategorieErreur.CONFLIT, "Ce héros est déjà en position de garde.");
    }
}
