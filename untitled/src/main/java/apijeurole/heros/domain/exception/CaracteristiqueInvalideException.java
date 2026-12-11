package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class CaracteristiqueInvalideException extends HerosException {
    public CaracteristiqueInvalideException(String message) {
        super("INVALID_ABILITY_SCORE", CategorieErreur.REGLE_REFUSEE, message);
    }
}
