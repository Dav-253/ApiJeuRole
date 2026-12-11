package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class InventairePleinException extends HerosException {
    public InventairePleinException() {
        super("INVENTORY_FULL", CategorieErreur.CONFLIT, "L'inventaire contient déjà 10 objets.");
    }
}
