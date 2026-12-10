package apijeurole.combat.domain;

import apijeurole.commun.domain.LanceurDes;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.equipement.Arme;
import apijeurole.heros.domain.equipement.De;

public class ResolveurAttaque {
    public static final int BONUS_MAITRISE = 2;
    private static final int FACES_DU_DE_D_ATTAQUE = 20;

    private final LanceurDes lanceur;

    public ResolveurAttaque(LanceurDes lanceur) {
        this.lanceur = lanceur;
    }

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
