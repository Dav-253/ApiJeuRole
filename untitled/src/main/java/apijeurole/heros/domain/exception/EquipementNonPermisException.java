package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class EquipementNonPermisException extends HerosException {
    public EquipementNonPermisException(String description) {
        super("EQUIPMENT_NOT_ALLOWED", CategorieErreur.REGLE_REFUSEE, description);
    }
}
