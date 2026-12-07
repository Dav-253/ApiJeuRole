package apijeurole.partie.application;

import apijeurole.commun.domain.ActionInterditeException;
import apijeurole.partie.domain.HerosGateway;
import apijeurole.partie.domain.Partie;
import apijeurole.partie.domain.PartieRepository;

import java.util.UUID;

public class ConsulterPartieUseCase {

    private final PartieRepository partieRepository;
    private final HerosGateway herosGateway;

    public ConsulterPartieUseCase(PartieRepository partieRepository, HerosGateway herosGateway) {
        this.partieRepository = partieRepository;
        this.herosGateway = herosGateway;
    }

    /**
     * @throws apijeurole.partie.domain.exception.PartieIntrouvableException GAME_NOT_FOUND (404)
     * @throws ActionInterditeException FORBIDDEN (403) si le joueur n'a aucun héros dans cette partie, même terminée
     */
    public PartieOutput execute(ConsulterPartieQuery query) {
        Partie partie = partieRepository.fetchById(query.partieId());
        if (!partie.contientJoueur(query.joueurId())) {
            throw new ActionInterditeException("Seuls les joueurs de la partie peuvent la consulter.");
        }
        return new PartieOutput(
                partie.getId(),
                partie.getLobbyId(),
                partie.getEtat(),
                partie.getGagnantHerosId().orElse(null),
                partie.getHerosIds().stream().map(this::apercu).toList());
    }

    private PartieOutput.HerosOutput apercu(UUID herosId) {
        HerosGateway.HerosApercu h = herosGateway.trouver(herosId)
                .orElseThrow(() -> new IllegalStateException("Héros de la partie introuvable : " + herosId));
        return new PartieOutput.HerosOutput(h.id(), h.nom(), h.joueurId(), h.niveau(), h.pvActuel(), h.pvMax());
    }
}
