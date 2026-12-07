package apijeurole.partie.domain.exception;

import apijeurole.commun.domain.CategorieErreur;

public class GroupeInvalideException extends PartieException {
    public GroupeInvalideException(String raison) {
        super("INVALID_GROUP", CategorieErreur.REGLE_REFUSEE,
                "Le groupe doit compter de 2 à 4 héros, chacun avec un joueur et un héros différents. " + raison);
    }
}
