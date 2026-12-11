package apijeurole.heros.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

import java.util.UUID;

public class HerosIntrouvableException extends HerosException {
    public HerosIntrouvableException(UUID id) {
        super("HERO_NOT_FOUND", CategorieErreur.INTROUVABLE, "Héros introuvable : " + id);
    }
}
