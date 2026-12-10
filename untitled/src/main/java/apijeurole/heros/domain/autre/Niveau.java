package apijeurole.heros.domain.autre;

public class Niveau {

    private static final int[] XP_NIVEAUX = {0, 300, 900, 2700, 6500};
    private static final int NIVEAU_MAX = 5;

    private int niveauActuel;
    private int xpTotal;


    public Niveau() {
        this.niveauActuel = 1;
        this.xpTotal = 0;
    }


    public int getNiveauActuel() { return niveauActuel; }

    public int getXpTotal() { return xpTotal; }

    public boolean estNiveauMax() { return NIVEAU_MAX == this.niveauActuel; }

    /** @return le nombre de niveaux gagnés grâce à cette expérience (0 si aucun) */
    public int ajoutXp(int quantite) {
        if (quantite < 0) {
            throw new IllegalArgumentException("L'expérience gagnée ne peut pas être négative");
        }

        int niveauAvant = niveauActuel;
        this.xpTotal += quantite;

        // Au niveau 5 (maximum), l'expérience continue de s'accumuler sans autre effet.
        while (!estNiveauMax() && xpTotal >= XP_NIVEAUX[niveauActuel]) {
            niveauActuel++;
        }
        return niveauActuel - niveauAvant;
    }
}
