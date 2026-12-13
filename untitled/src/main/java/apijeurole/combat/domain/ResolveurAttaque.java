package apijeurole.combat.domain;

import apijeurole.commun.domain.LanceurDes;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.equipement.Arme;
import apijeurole.heros.domain.equipement.De;

public class ResolveurAttaque {

    public static final int BONUS_MAITRISE = 2;
    private static final int FACES_DU_DE_D_ATTAQUE = 20;
    private static final int ECHEC_CRITIQUE = 1;

    private final LanceurDes lanceur;

    public ResolveurAttaque(LanceurDes lanceur) {
        this.lanceur = lanceur;
    }

    public ResultatAttaque resoudre(Heros attaquant, Heros cible) {
        return resoudre(attaquant, cible, 0);
    }

    public ResultatAttaque resoudre(Heros attaquant, Heros cible, int bonusAttaque) {
        Arme arme = attaquant.getArmeDeCombat();
        int modificateur = attaquant.getModificateur(arme.caracteristique());
        int jet = lanceur.lancer(1, FACES_DU_DE_D_ATTAQUE);
        int total = jet + modificateur + BONUS_MAITRISE + bonusAttaque;
        int classeArmure = cible.getClasseArmure();

        IssueAttaque issue = determinerIssue(jet, total, classeArmure);
        int degats = issue.touche() ? infligerDegats(arme, issue, modificateur, cible) : 0;
        return new ResultatAttaque(jet, total, classeArmure, issue, degats);
    }

    private IssueAttaque determinerIssue(int jet, int total, int classeArmure) {
        if (jet == ECHEC_CRITIQUE) {
            return IssueAttaque.CRITICAL_MISS;
        }
        if (jet == FACES_DU_DE_D_ATTAQUE) {
            return IssueAttaque.CRITICAL_HIT;
        }
        return total >= classeArmure ? IssueAttaque.HIT : IssueAttaque.MISS;
    }

    private int infligerDegats(Arme arme, IssueAttaque issue, int modificateur, Heros cible) {
        De de = issue == IssueAttaque.CRITICAL_HIT ? arme.degats().doubler() : arme.degats();
        int degats = Math.max(0, de.lancer(lanceur) + modificateur);
        cible.subirDegats(degats);
        return degats;
    }
}
