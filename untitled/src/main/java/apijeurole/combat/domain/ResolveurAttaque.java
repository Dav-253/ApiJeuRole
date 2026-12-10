package apijeurole.combat.domain;

import apijeurole.commun.util.LanceurDes;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.equipement.Arme;
import apijeurole.heros.domain.equipement.De;

/**
 * Règles d'une attaque (H9). Les dés passent par {@link LanceurDes} : les tests y branchent un dé dont le
 * résultat est connu pour vérifier un 1, un 20 ou des dégâts précis.
 */
public class ResolveurAttaque {

    /** Le bonus de maîtrise reste de +2 à tous les niveaux. */
    public static final int BONUS_MAITRISE = 2;
    private static final int FACES_DU_DE_D_ATTAQUE = 20;

    private final LanceurDes lanceur;

    public ResolveurAttaque(LanceurDes lanceur) {
        this.lanceur = lanceur;
    }

    /**
     * Jet d'attaque : 1d20 + modificateur de la caractéristique de l'arme + maîtrise. Touche si le total est
     * supérieur ou égal à la classe d'armure de la cible ; un 1 rate toujours, un 20 touche toujours (coup
     * critique : le nombre de dés de dégâts double, pas le bonus). Applique les dégâts à la cible, qui ne
     * descend jamais sous 0 point de vie.
     */
    public ResultatAttaque resoudre(Heros attaquant, Heros cible) {
        Arme arme = attaquant.getArmeDeCombat();
        int modificateur = attaquant.getModificateur(arme.caracteristique());
        int jet = lanceur.lancer(1, FACES_DU_DE_D_ATTAQUE);
        int total = jet + modificateur + BONUS_MAITRISE;
        int classeArmure = cible.getClasseArmure();

        IssueAttaque issue;
        if (jet == 1) {
            issue = IssueAttaque.CRITICAL_MISS;
        } else if (jet == FACES_DU_DE_D_ATTAQUE) {
            issue = IssueAttaque.CRITICAL_HIT;
        } else {
            issue = total >= classeArmure ? IssueAttaque.HIT : IssueAttaque.MISS;
        }

        int degats = 0;
        if (issue.touche()) {
            De de = issue == IssueAttaque.CRITICAL_HIT ? arme.degats().doubler() : arme.degats();
            degats = Math.max(0, de.lancer(lanceur) + modificateur);
            cible.subirDegats(degats);
        }
        return new ResultatAttaque(jet, total, classeArmure, issue, degats);
    }
}