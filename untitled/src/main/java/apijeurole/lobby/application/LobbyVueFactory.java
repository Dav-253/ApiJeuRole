package apijeurole.lobby.application;

import apijeurole.joueur.domain.Joueur;
import apijeurole.joueur.domain.JoueurRepository;
import apijeurole.lobby.application.LobbyVue.HerosVue;
import apijeurole.lobby.application.LobbyVue.MembreVue;
import apijeurole.lobby.domain.HerosGateway;
import apijeurole.lobby.domain.Lobby;

import java.util.List;
import java.util.UUID;

class LobbyVueFactory {

    private static final String PSEUDONYME_INCONNU = "?";

    private final JoueurRepository joueurRepository;
    private final HerosGateway herosGateway;

    LobbyVueFactory(JoueurRepository joueurRepository, HerosGateway herosGateway) {
        this.joueurRepository = joueurRepository;
        this.herosGateway = herosGateway;
    }

    LobbyVue creer(Lobby lobby) {
        List<MembreVue> membres = lobby.getJoueursIds().stream()
                .map(joueurId -> new MembreVue(joueurId, pseudonyme(joueurId), herosVue(lobby, joueurId)))
                .toList();
        return new LobbyVue(lobby.getId(), lobby.getEtat(), lobby.getHostId(), membres, lobby.placesDisponibles());
    }

    private String pseudonyme(UUID joueurId) {
        return joueurRepository.findById(joueurId).map(Joueur::getPseudonyme).orElse(PSEUDONYME_INCONNU);
    }

    private HerosVue herosVue(Lobby lobby, UUID joueurId) {
        return lobby.herosDe(joueurId)
                .flatMap(herosGateway::trouver)
                .map(h -> new HerosVue(h.id(), h.nom()))
                .orElse(null);
    }
}
