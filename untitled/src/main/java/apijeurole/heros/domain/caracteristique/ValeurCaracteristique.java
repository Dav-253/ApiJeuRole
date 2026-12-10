package apijeurole.heros.domain.caracteristique;

import apijeurole.heros.domain.exception.CaracteristiqueInvalideException;

public class ValeurCaracteristique {
    public static final int MIN_CREATION = 3;
    public static final int MAX_CREATION = 18;
    public static final int MAX_CARACTERISTIQUE = 20;

    private final int valeur;

    public ValeurCaracteristique(int valeur) {
        if (valeur < MIN_CREATION || valeur > MAX_CREATION) {
            throw new CaracteristiqueInvalideException(
                    "Chaque caractéristique doit valoir de " + MIN_CREATION + " à " + MAX_CREATION + " (reçu : " + valeur + ").");
        }

        this.valeur = valeur;
    }

    private ValeurCaracteristique(int valeurFinale, boolean interne) { this.valeur = valeurFinale; }

    public ValeurCaracteristique appliquerBonus(int bonus) {
        int valeur = Math.min(MAX_CARACTERISTIQUE, this.valeur + bonus);
        return new ValeurCaracteristique(valeur, true);
    }

    public int getValeur() {
        return valeur;
    }

    public int getModificateur() {
        return Math.floorDiv(valeur - 10, 2);
    }
}
