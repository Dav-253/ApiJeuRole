package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class ObjetNonPossedeException extends HerosException {
    public ObjetNonPossedeException(String equipementId) {
        super("ITEM_NOT_IN_INVENTORY", CategorieErreur.CONFLIT, "Le héros ne possède pas cet équipement : " + equipementId);
    }
}
