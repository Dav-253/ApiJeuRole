package apijeurole.combat.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class CibleHorsCombatException extends CombatException {
    public CibleHorsCombatException() {
        super("TARGET_OUT_OF_COMBAT", CategorieErreur.CONFLIT, "La cible ne peut plus être attaquée : elle est éliminée ou a fui la partie.");
    }
}
