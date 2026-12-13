package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class ClasseNonAutoriseeException extends HerosException {

    public ClasseNonAutoriseeException() {
        super("CLASS_NOT_ALLOWED", CategorieErreur.REGLE_REFUSEE, "Cette capacité est réservée au Rôdeur.");
    }
}
