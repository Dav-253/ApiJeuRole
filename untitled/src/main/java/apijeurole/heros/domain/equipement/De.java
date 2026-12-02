package apijeurole.heros.domain.equipement;

import apijeurole.commun.util.LanceurDes;

/** Un jet de dés « NdF » : {@code nombre} dés à {@code faces} faces (ex. 1d8). */
public record De(int nombre, int faces) {

    public De {
        if (nombre <= 0 || faces <= 0) {
            throw new IllegalArgumentException("Le nombre de dés et le nombre de faces doivent être positifs.");
        }
    }

    public int lancer(LanceurDes lanceur) {
        return lanceur.lancer(nombre, faces);
    }

    /** Même dé avec le nombre de dés doublé (coup critique). */
    public De doubler() {
        return new De(nombre * 2, faces);
    }

    @Override
    public String toString() {
        return nombre + "d" + faces;
    }
}