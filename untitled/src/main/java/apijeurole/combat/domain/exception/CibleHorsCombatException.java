package apijeurole.combat.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class CibleHorsCombatException extends CombatException {
    public CibleHorsCombatException() {
        super("TARGET_OUT_OF_COMBAT", CategorieErreur.CONFLIT, "La cible est déjà éliminée : elle est à 0 point de vie.");
    }
}
