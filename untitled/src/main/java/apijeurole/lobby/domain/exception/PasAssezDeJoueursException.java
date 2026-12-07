package apijeurole.lobby.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

/** P3 : une partie se lance de 2 à 4 joueurs. Le lobby reste ouvert après ce refus. */
public class PasAssezDeJoueursException extends LobbyException {
    public PasAssezDeJoueursException() {
        super("NOT_ENOUGH_PLAYERS", CategorieErreur.CONFLIT,
                "Il manque des joueurs : une partie se lance de 2 à 4 joueurs.");
    }
}
