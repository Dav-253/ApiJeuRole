package apijeurole.combat.application;

import apijeurole.combat.domain.ResolveurAttaque;
import apijeurole.combat.domain.ResultatAttaque;
import apijeurole.combat.domain.exception.CibleHorsCombatException;
import apijeurole.combat.domain.exception.CibleHorsPartieException;
import apijeurole.combat.domain.exception.CibleIntrouvableException;
import apijeurole.combat.domain.exception.CibleInvalideException;
import apijeurole.combat.domain.exception.HerosPasEnPartieException;
import apijeurole.commun.domain.ActionInterditeException;
import apijeurole.commun.util.LanceurDes;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.equipement.CatalogueEquipement;
import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.domain.equipement.IdsEquipement;
import apijeurole.heros.domain.exception.HerosHorsCombatException;
import apijeurole.heros.domain.exception.HerosIntrouvableException;
import apijeurole.partie.domain.Partie;
import apijeurole.partie.domain.PartieRepository;

import java.util.List;
import java.util.UUID;

/** H9 (avec H4) : un héros attaque un autre héros de sa partie en cours. Il n'y a pas de tour. */
public class AttaquerService {

    private final HerosRepository herosRepository;
    private final PartieRepository partieRepository;
    private final CatalogueEquipement catalogue;
    private final ResolveurAttaque resolveur;

    public AttaquerService(HerosRepository herosRepository, PartieRepository partieRepository,
                           CatalogueEquipement catalogue, LanceurDes lanceur) {
        this.herosRepository = herosRepository;
        this.partieRepository = partieRepository;
        this.catalogue = catalogue;
        this.resolveur = new ResolveurAttaque(lanceur);
    }

    /**
     * Ordre des vérifications : attaquant inexistant (404), attaquant d'un autre joueur (403), cible inexistante
     * (404), cible = attaquant (422), attaquant dans aucune partie en cours (409), cible dans une autre partie
     * (409), attaquant éliminé (409), cible éliminée (409).
     */
    public synchronized AttaqueVue attaquer(UUID joueurId, UUID attaquantId, UUID cibleId) {
        Heros attaquant = herosRepository.trouverParId(attaquantId)
                .orElseThrow(() -> new HerosIntrouvableException(attaquantId));
        if (!attaquant.getProprietaireId().equals(joueurId)) {
            throw new ActionInterditeException("Ce héros appartient à un autre joueur.");
        }
        Heros cible = herosRepository.trouverParId(cibleId).orElseThrow(CibleIntrouvableException::new);
        if (attaquantId.equals(cibleId)) {
            throw new CibleInvalideException();
        }
        Partie partie = partieRepository.trouverPartieEnCoursDuHeros(attaquantId)
                .orElseThrow(HerosPasEnPartieException::new);
        if (!partie.contientHeros(cibleId)) {
            throw new CibleHorsPartieException();
        }
        if (attaquant.estHorsCombat()) {
            throw new HerosHorsCombatException();
        }
        if (cible.estHorsCombat()) {
            throw new CibleHorsCombatException();
        }

        ResultatAttaque resultat = resolveur.resoudre(attaquant, cible);
        int pvActuelsCible = cible.getPvActuel();
        int pvMaxCible = cible.getPvMax();
        boolean eliminee = cible.estHorsCombat();

        int experience = 0;
        Equipement objetGagne = null;
        boolean terminee = false;
        if (eliminee) {
            experience = Heros.EXPERIENCE_PAR_ELIMINATION;
            attaquant.gagnerExperience(experience);
            Equipement potion = catalogue.trouver(IdsEquipement.POTION_DE_SOIN)
                    .orElseThrow(() -> new IllegalStateException("La potion de soin est absente du catalogue."));
            if (attaquant.recevoirSiPlace(potion)) {
                objetGagne = potion;
            }
            terminee = terminerSiUnSeulDebout(partie);
        }
        herosRepository.sauvegarder(attaquant);
        herosRepository.sauvegarder(cible);
        return new AttaqueVue(attaquantId, cibleId, resultat.jet(), resultat.totalAttaque(),
                resultat.classeArmureCible(), resultat.issue(), resultat.degats(), pvActuelsCible, pvMaxCible,
                eliminee, experience, objetGagne, terminee);
    }

    /**
     * S'il ne reste qu'un seul héros debout, la partie prend fin et ce héros la gagne. Tous les héros de la
     * partie récupèrent alors tous leurs points de vie (éliminés ou non).
     */
    private boolean terminerSiUnSeulDebout(Partie partie) {
        List<Heros> heros = partie.getHerosIds().stream()
                .map(id -> herosRepository.trouverParId(id).orElseThrow(() -> new HerosIntrouvableException(id)))
                .toList();
        List<Heros> debout = heros.stream().filter(h -> !h.estHorsCombat()).toList();
        if (debout.size() != 1) {
            return false;
        }
        partie.terminer(debout.get(0).getId());
        partieRepository.save(partie);
        heros.forEach(h -> {
            h.recupererTousSesPv();
            herosRepository.sauvegarder(h);
        });
        return true;
    }
}