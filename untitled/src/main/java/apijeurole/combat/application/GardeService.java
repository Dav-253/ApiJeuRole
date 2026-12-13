package apijeurole.combat.application;

import apijeurole.combat.domain.exception.HerosPasEnPartieException;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.exception.HerosHorsCombatException;
import apijeurole.partie.domain.PartieRepository;

import java.util.UUID;

public class GardeService {

    private final HerosRepository herosRepository;
    private final PartieRepository partieRepository;
    private final ChargeurDeHeros chargeur;

    public GardeService(HerosRepository herosRepository, PartieRepository partieRepository) {
        this.herosRepository = herosRepository;
        this.partieRepository = partieRepository;
        this.chargeur = new ChargeurDeHeros(herosRepository);
    }

    public synchronized GardeVue seMettreEnGarde(UUID joueurId, UUID herosId) {
        Heros heros = chargeur.duJoueur(joueurId, herosId);
        verifierEnPartie(herosId);
        verifierPeutCombattre(heros);

        heros.seMettreEnGarde();
        herosRepository.sauvegarder(heros);
        return new GardeVue(herosId, heros.estEnGarde(), heros.getClasseArmure());
    }

    private void verifierEnPartie(UUID herosId) {
        partieRepository.trouverPartieEnCoursDuHeros(herosId).orElseThrow(HerosPasEnPartieException::new);
    }

    private void verifierPeutCombattre(Heros heros) {
        if (!heros.peutCombattre()) {
            throw new HerosHorsCombatException();
        }
    }
}
