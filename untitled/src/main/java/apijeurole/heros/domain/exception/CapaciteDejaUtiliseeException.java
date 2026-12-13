package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class CapaciteDejaUtiliseeException extends HerosException {

    public CapaciteDejaUtiliseeException() {
        super("ABILITY_ALREADY_USED", CategorieErreur.CONFLIT, "Cette capacité a déjà été utilisée durant cette partie.");
    }
}
