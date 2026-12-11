package apijeurole.commun.api;

import apijeurole.commun.domain.RequeteInvalideException;

import java.util.UUID;

public final class Requetes {

    private Requetes() {}

    public static <T> T corps(T requete) {
        if (requete == null) {
            throw new RequeteInvalideException("Le corps de la requête est obligatoire.");
        }
        return requete;
    }

    public static <T> T exiger(T valeur, String message) {
        if (valeur == null) {
            throw new RequeteInvalideException(message);
        }
        return valeur;
    }

    public static String texteObligatoire(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw new RequeteInvalideException("Le champ " + champ + " est obligatoire.");
        }
        return valeur;
    }

    public static UUID uuidObligatoire(String valeur, String champ) {
        String texte = texteObligatoire(valeur, champ);
        try {
            return UUID.fromString(texte);
        } catch (IllegalArgumentException e) {
            throw new RequeteInvalideException("Le champ " + champ + " n'est pas un identifiant valide.");
        }
    }
}
