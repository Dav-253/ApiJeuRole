package apijeurole.combat.application;

import apijeurole.combat.domain.exception.HerosPasEnPartieException;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.exception.HerosHorsCombatException;
import apijeurole.partie.domain.Partie;
import apijeurole.partie.domain.PartieRepository;

import java.util.UUID;

public class FuirService {

    private final HerosRepository herosRepository;
    private final PartieRepository partieRepository;
    private final ChargeurDeHeros chargeur;
    private final ClotureDePartie cloture;

    public FuirService(HerosRepository herosRepository, PartieRepository partieRepository) {
        this.herosRepository = herosRepository;
        this.partieRepository = partieRepository;
        this.chargeur = new ChargeurDeHeros(herosRepository);
        this.cloture = new ClotureDePartie(herosRepository, partieRepository);
    }

    public synchronized FuiteVue fuir(UUID joueurId, UUID herosId) {
        Heros heros = chargeur.duJoueur(joueurId, herosId);
        Partie partie = partieRepository.trouverPartieEnCoursDuHeros(herosId)
                .orElseThrow(HerosPasEnPartieException::new);
        verifierPeutCombattre(heros);

        heros.fuir();
        herosRepository.sauvegarder(heros);
        boolean terminee = cloture.terminerSiUnSeulDebout(partie);
        return new FuiteVue(herosId, partie.getId(), terminee, partie.getGagnantHerosId().orElse(null));
    }

    private void verifierPeutCombattre(Heros heros) {
        if (!heros.peutCombattre()) {
            throw new HerosHorsCombatException();
        }
    }
}
