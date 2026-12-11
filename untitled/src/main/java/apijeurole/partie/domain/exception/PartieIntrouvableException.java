package apijeurole.partie.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

import java.util.UUID;

public class PartieIntrouvableException extends PartieException {
    public PartieIntrouvableException(UUID partieId) {
        super("GAME_NOT_FOUND", CategorieErreur.INTROUVABLE, "Partie introuvable : " + partieId);
    }
}
