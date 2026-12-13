package apijeurole.combat.application;

import apijeurole.combat.domain.ResolveurAttaque;
import apijeurole.combat.domain.ResultatAttaque;
import apijeurole.combat.domain.exception.CibleHorsCombatException;
import apijeurole.combat.domain.exception.CibleHorsPartieException;
import apijeurole.combat.domain.exception.CibleIntrouvableException;
import apijeurole.combat.domain.exception.CibleInvalideException;
import apijeurole.combat.domain.exception.HerosPasEnPartieException;
import apijeurole.commun.domain.LanceurDes;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.equipement.CatalogueEquipement;
import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.domain.equipement.IdsEquipement;
import apijeurole.heros.domain.exception.HerosHorsCombatException;
import apijeurole.heros.domain.exception.HerosIntrouvableException;
import apijeurole.partie.domain.Partie;
import apijeurole.partie.domain.PartieRepository;

import java.util.UUID;

public class AttaquerService {

    static final int BONUS_TIR_PRECIS = 5;

    private final HerosRepository herosRepository;
    private final PartieRepository partieRepository;
    private final CatalogueEquipement catalogue;
    private final ResolveurAttaque resolveur;
    private final ChargeurDeHeros chargeur;
    private final ClotureDePartie cloture;

    public AttaquerService(HerosRepository herosRepository, PartieRepository partieRepository,
                           CatalogueEquipement catalogue, LanceurDes lanceur) {
        this.herosRepository = herosRepository;
        this.partieRepository = partieRepository;
        this.catalogue = catalogue;
        this.resolveur = new ResolveurAttaque(lanceur);
        this.chargeur = new ChargeurDeHeros(herosRepository);
        this.cloture = new ClotureDePartie(herosRepository, partieRepository);
    }

    public synchronized AttaqueVue attaquer(UUID joueurId, UUID attaquantId, UUID cibleId) {
        return executer(joueurId, attaquantId, cibleId, false);
    }

    public synchronized AttaqueVue tirerPrecis(UUID joueurId, UUID attaquantId, UUID cibleId) {
        return executer(joueurId, attaquantId, cibleId, true);
    }

    private AttaqueVue executer(UUID joueurId, UUID attaquantId, UUID cibleId, boolean tirPrecis) {
        Heros attaquant = chargeur.duJoueur(joueurId, attaquantId);
        Heros cible = cibleDistincte(attaquantId, cibleId);
        Partie partie = partieCommune(attaquantId, cibleId);
        verifierEnCombat(attaquant, cible);
        int bonus = tirPrecis ? preparerTirPrecis(attaquant) : 0;

        ResultatAttaque resultat = resolveur.resoudre(attaquant, cible, bonus);
        attaquant.baisserLaGarde();
        cible.baisserLaGarde();
        int pvActuelsCible = cible.getPvActuel();
        int pvMaxCible = cible.getPvMax();
        boolean eliminee = cible.estHorsCombat();
        Recompense recompense = eliminee ? recompenser(attaquant, partie) : Recompense.AUCUNE;

        herosRepository.sauvegarder(attaquant);
        herosRepository.sauvegarder(cible);
        return new AttaqueVue(attaquantId, cibleId, resultat.jet(), resultat.totalAttaque(),
                resultat.classeArmureCible(), resultat.issue(), resultat.degats(), pvActuelsCible, pvMaxCible,
                eliminee, recompense.experience(), recompense.objetGagne(), recompense.partieTerminee());
    }

    private int preparerTirPrecis(Heros attaquant) {
        attaquant.preparerTirPrecis();
        return BONUS_TIR_PRECIS;
    }

    private Heros cibleDistincte(UUID attaquantId, UUID cibleId) {
        Heros cible = herosRepository.trouverParId(cibleId).orElseThrow(CibleIntrouvableException::new);
        if (attaquantId.equals(cibleId)) {
            throw new CibleInvalideException();
        }
        return cible;
    }

    private Partie partieCommune(UUID attaquantId, UUID cibleId) {
        Partie partie = partieRepository.trouverPartieEnCoursDuHeros(attaquantId)
                .orElseThrow(HerosPasEnPartieException::new);
        if (!partie.contientHeros(cibleId)) {
            throw new CibleHorsPartieException();
        }
        return partie;
    }

    private void verifierEnCombat(Heros attaquant, Heros cible) {
        if (!attaquant.peutCombattre()) {
            throw new HerosHorsCombatException();
        }
        if (!cible.peutCombattre()) {
            throw new CibleHorsCombatException();
        }
    }

    private Recompense recompenser(Heros attaquant, Partie partie) {
        attaquant.gagnerExperience(Heros.EXPERIENCE_PAR_ELIMINATION);
        AttaqueVue.ObjetGagne objet = recevoirPotion(attaquant);
        boolean terminee = cloture.terminerSiUnSeulDebout(partie);
        return new Recompense(Heros.EXPERIENCE_PAR_ELIMINATION, objet, terminee);
    }

    private AttaqueVue.ObjetGagne recevoirPotion(Heros attaquant) {
        Equipement potion = catalogue.trouver(IdsEquipement.POTION_DE_SOIN)
                .orElseThrow(() -> new IllegalStateException("La potion de soin est absente du catalogue."));
        return attaquant.recevoirSiPlace(potion) ? new AttaqueVue.ObjetGagne(potion.id(), potion.nom()) : null;
    }

    private record Recompense(int experience, AttaqueVue.ObjetGagne objetGagne, boolean partieTerminee) {
        static final Recompense AUCUNE = new Recompense(0, null, false);
    }
}
