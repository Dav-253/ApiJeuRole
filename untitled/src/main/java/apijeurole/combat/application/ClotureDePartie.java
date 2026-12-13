package apijeurole.combat.application;

import apijeurole.combat.domain.FinDePartie;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.exception.HerosIntrouvableException;
import apijeurole.partie.domain.Partie;
import apijeurole.partie.domain.PartieRepository;

import java.util.List;

class ClotureDePartie {

    private final HerosRepository herosRepository;
    private final PartieRepository partieRepository;

    ClotureDePartie(HerosRepository herosRepository, PartieRepository partieRepository) {
        this.herosRepository = herosRepository;
        this.partieRepository = partieRepository;
    }

    boolean terminerSiUnSeulDebout(Partie partie) {
        List<Heros> heros = herosDeLaPartie(partie);
        return FinDePartie.vainqueurUnique(heros)
                .map(vainqueur -> cloturer(partie, vainqueur, heros))
                .orElse(false);
    }

    private boolean cloturer(Partie partie, Heros vainqueur, List<Heros> heros) {
        partie.terminer(vainqueur.getId());
        partieRepository.save(partie);
        heros.forEach(h -> {
            h.terminerPartie();
            herosRepository.sauvegarder(h);
        });
        return true;
    }

    private List<Heros> herosDeLaPartie(Partie partie) {
        return partie.getHerosIds().stream()
                .map(id -> herosRepository.trouverParId(id).orElseThrow(() -> new HerosIntrouvableException(id)))
                .toList();
    }
}
