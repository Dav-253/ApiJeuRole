package apijeurole.partie.application;

import apijeurole.commun.domain.ActionInterditeException;
import apijeurole.partie.domain.EtatPartie;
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

    public PartieOutput execute(ConsulterPartieQuery query) {
        Partie partie = partieRepository.fetchById(query.partieId());
        if (!partie.contientJoueur(query.joueurId())) {
            throw new ActionInterditeException("Seuls les joueurs de la partie peuvent la consulter.");
        }
        return new PartieOutput(
                partie.getId(),
                partie.getLobbyId(),
                partie.getEtat() == EtatPartie.TERMINEE,
                partie.getGagnantHerosId().orElse(null),
                partie.getHerosIds().stream().map(this::apercu).toList());
    }

    private PartieOutput.HerosOutput apercu(UUID herosId) {
        HerosGateway.HerosApercu h = herosGateway.trouver(herosId)
                .orElseThrow(() -> new IllegalStateException("Héros de la partie introuvable : " + herosId));
        return new PartieOutput.HerosOutput(h.id(), h.nom(), h.joueurId(), h.niveau(), h.pvActuel(), h.pvMax());
    }
}
