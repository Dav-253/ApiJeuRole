package apijeurole.combat.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class HerosPasEnPartieException extends CombatException {
    public HerosPasEnPartieException() {
        super("HERO_NOT_IN_GAME", CategorieErreur.CONFLIT, "Ce héros n'est dans aucune partie en cours.");
    }
}
