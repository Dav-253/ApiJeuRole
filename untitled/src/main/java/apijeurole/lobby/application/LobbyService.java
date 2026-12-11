package apijeurole.lobby.application;

import apijeurole.commun.domain.ActionInterditeException;
import apijeurole.joueur.domain.JoueurRepository;
import apijeurole.lobby.domain.EtatLobby;
import apijeurole.lobby.domain.HerosGateway;
import apijeurole.lobby.domain.Lobby;
import apijeurole.lobby.domain.LobbyRepository;
import apijeurole.lobby.domain.exception.DejaDansUnLobbyException;
import apijeurole.lobby.domain.exception.HerosEnPartieException;
import apijeurole.lobby.domain.exception.HerosIntrouvableException;
import apijeurole.lobby.domain.exception.LobbyIntrouvableException;
import apijeurole.partie.domain.MembreGroupe;
import apijeurole.partie.domain.Partie;
import apijeurole.partie.domain.PartieRepository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class LobbyService {

    private final LobbyRepository lobbyRepository;
    private final HerosGateway herosGateway;
    private final PartieRepository partieRepository;
    private final LobbyVueFactory vueFactory;

    public LobbyService(LobbyRepository lobbyRepository, JoueurRepository joueurRepository,
                        HerosGateway herosGateway, PartieRepository partieRepository) {
        this.lobbyRepository = lobbyRepository;
        this.herosGateway = herosGateway;
        this.partieRepository = partieRepository;
        this.vueFactory = new LobbyVueFactory(joueurRepository, herosGateway);
    }

    public LobbyVue creerLobby(UUID joueurId) {
        if (lobbyOuvertDe(joueurId).isPresent()) {
            throw new DejaDansUnLobbyException();
        }
        Lobby lobby = Lobby.creer(UUID.randomUUID(), joueurId);
        lobbyRepository.save(lobby);
        return vueFactory.creer(lobby);
    }

    public List<LobbyResume> listerLobbysRejoignables() {
        return lobbyRepository.findAll().stream()
                .filter(Lobby::estOuvertAvecPlace)
                .map(l -> new LobbyResume(l.getId(), l.getHostId(), l.nombreJoueurs(), Lobby.MAX_JOUEURS))
                .toList();
    }

    public LobbyVue consulterLobby(UUID lobbyId) {
        return vueFactory.creer(charger(lobbyId));
    }

    public LobbyVue rejoindreLobby(UUID lobbyId, UUID joueurId) {
        Lobby lobby = charger(lobbyId);
        lobby.rejoindre(joueurId, estDansUnAutreLobby(joueurId, lobbyId));
        lobbyRepository.save(lobby);
        return vueFactory.creer(lobby);
    }

    public void quitterLobby(UUID lobbyId, UUID joueurId) {
        Lobby lobby = charger(lobbyId);
        lobby.quitter(joueurId);
        lobbyRepository.save(lobby);
    }

    public LobbyVue choisirHeros(UUID lobbyId, UUID joueurId, UUID herosId) {
        Lobby lobby = charger(lobbyId);
        verifierHerosAppartientAuJoueur(herosId, joueurId);
        lobby.verifierPeutChoisirHeros(joueurId);
        verifierAucunHerosEnPartie(Set.of(herosId));
        lobby.choisirHeros(joueurId, herosId);
        lobbyRepository.save(lobby);
        return vueFactory.creer(lobby);
    }

    public PartieLancee lancerPartie(UUID lobbyId, UUID demandeurId) {
        Lobby lobby = charger(lobbyId);
        lobby.verifierPeutLancer(demandeurId);
        Map<UUID, UUID> selections = lobby.selections();
        verifierAucunHerosEnPartie(selections.values());

        List<PartieLancee.HerosEngage> herosEngages = herosEngages(selections);

        Partie partie = new Partie(UUID.randomUUID(), lobbyId, formerGroupe(selections));
        lobby.lancer(demandeurId);
        partieRepository.save(partie);
        lobbyRepository.save(lobby);
        return new PartieLancee(partie.getId(), lobbyId, herosEngages);
    }

    private void verifierHerosAppartientAuJoueur(UUID herosId, UUID joueurId) {
        HerosGateway.HerosResume heros = herosGateway.trouver(herosId)
                .orElseThrow(() -> new HerosIntrouvableException(herosId));
        if (!heros.proprietaireId().equals(joueurId)) {
            throw new ActionInterditeException("Ce héros n'appartient pas à ce joueur.");
        }
    }

    private void verifierAucunHerosEnPartie(Collection<UUID> herosIds) {
        if (!partieRepository.herosDejaEnPartieEnCours(herosIds).isEmpty()) {
            throw new HerosEnPartieException();
        }
    }

    private List<MembreGroupe> formerGroupe(Map<UUID, UUID> selections) {
        return selections.entrySet().stream()
                .map(selection -> new MembreGroupe(selection.getKey(), selection.getValue()))
                .toList();
    }

    private List<PartieLancee.HerosEngage> herosEngages(Map<UUID, UUID> selections) {
        return selections.entrySet().stream()
                .map(selection -> new PartieLancee.HerosEngage(
                        selection.getValue(), nomDuHeros(selection.getValue()), selection.getKey()))
                .toList();
    }

    private String nomDuHeros(UUID herosId) {
        return herosGateway.trouver(herosId)
                .orElseThrow(() -> new HerosIntrouvableException(herosId))
                .nom();
    }

    private boolean estDansUnAutreLobby(UUID joueurId, UUID lobbyId) {
        return lobbyOuvertDe(joueurId).filter(autre -> !autre.getId().equals(lobbyId)).isPresent();
    }

    private Lobby charger(UUID lobbyId) {
        Lobby lobby = lobbyRepository.fetchById(lobbyId);
        if (lobby.getEtat() == EtatLobby.CLOSED) {
            throw new LobbyIntrouvableException(lobbyId);
        }
        return lobby;
    }

    private Optional<Lobby> lobbyOuvertDe(UUID joueurId) {
        return lobbyRepository.findAll().stream()
                .filter(l -> l.getEtat() == EtatLobby.OPEN && l.contient(joueurId))
                .findFirst();
    }
}
