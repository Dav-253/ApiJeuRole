package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class EquipementIntrouvableException extends HerosException {
    public EquipementIntrouvableException(String id) {
        super("EQUIPMENT_NOT_FOUND", CategorieErreur.INTROUVABLE, "Équipement introuvable : " + id);
    }
}
