package apijeurole.lobby.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class PasAssezDeJoueursException extends LobbyException {
    public PasAssezDeJoueursException() {
        super("NOT_ENOUGH_PLAYERS", CategorieErreur.CONFLIT,
                "Il manque des joueurs : une partie se lance de 2 à 4 joueurs.");
    }
}
