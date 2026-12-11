package apijeurole.lobby.domain;
import apijeurole.lobby.domain.exception.DejaDansUnLobbyException;
import apijeurole.lobby.domain.exception.JoueurAbsentException;
import apijeurole.lobby.domain.exception.JoueurDejaPresentException;
import apijeurole.lobby.domain.exception.JoueursPasPretsException;
import apijeurole.lobby.domain.exception.LobbyIntrouvableException;
import apijeurole.lobby.domain.exception.LobbyPleinException;
import apijeurole.lobby.domain.exception.PartieDejaLanceeException;
import apijeurole.lobby.domain.exception.PasAssezDeJoueursException;
import apijeurole.lobby.domain.exception.PasHoteException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Lobby {
    public static final int MAX_JOUEURS = 4;

    public static final int MIN_JOUEURS_POUR_LANCER = 2;
    private final UUID id;
    private UUID hostId;
    private EtatLobby etat = EtatLobby.OPEN;

    private final Map<UUID, UUID> herosParJoueur = new LinkedHashMap<>();
    private Lobby(UUID id, UUID hostId) {
        this.id = Objects.requireNonNull(id, "L'identifiant du lobby est obligatoire.");
        this.hostId = Objects.requireNonNull(hostId, "L'hôte est obligatoire.");
    }

    public static Lobby creer(UUID id, UUID hostId) {
        Lobby lobby = new Lobby(id, hostId);
        lobby.herosParJoueur.put(hostId, null);
        return lobby;
    }
    public synchronized UUID getId() {
        return id;
    }
    public synchronized UUID getHostId() {
        return hostId;
    }
    public synchronized EtatLobby getEtat() {
        return etat;
    }

    public synchronized List<UUID> getJoueursIds() {
        return new ArrayList<>(herosParJoueur.keySet());
    }
    public synchronized boolean contient(UUID joueurId) {
        return herosParJoueur.containsKey(joueurId);
    }
    public synchronized Optional<UUID> herosDe(UUID joueurId) {
        return Optional.ofNullable(herosParJoueur.get(joueurId));
    }
    public synchronized int nombreJoueurs() {
        return herosParJoueur.size();
    }
    public synchronized int placesDisponibles() {
        return MAX_JOUEURS - herosParJoueur.size();
    }

    public synchronized boolean estOuvertAvecPlace() {
        return etat == EtatLobby.OPEN && herosParJoueur.size() < MAX_JOUEURS;
    }

    public synchronized void rejoindre(UUID joueurId, boolean dejaDansUnAutreLobbyOuvert) {
        Objects.requireNonNull(joueurId, "Le joueur est obligatoire.");
        verifierOuvert();
        if (herosParJoueur.containsKey(joueurId)) {
            throw new JoueurDejaPresentException();
        }
        if (herosParJoueur.size() >= MAX_JOUEURS) {
            throw new LobbyPleinException();
        }
        if (dejaDansUnAutreLobbyOuvert) {
            throw new DejaDansUnLobbyException();
        }
        herosParJoueur.put(joueurId, null);
    }

    public synchronized void quitter(UUID joueurId) {
        verifierOuvert();
        if (!herosParJoueur.containsKey(joueurId)) {
            throw new JoueurAbsentException();
        }
        herosParJoueur.remove(joueurId);
        if (herosParJoueur.isEmpty()) {
            etat = EtatLobby.CLOSED;
        } else if (joueurId.equals(hostId)) {
            hostId = herosParJoueur.keySet().iterator().next();
        }
    }

    public synchronized void choisirHeros(UUID joueurId, UUID herosId) {
        Objects.requireNonNull(herosId, "Le héros est obligatoire.");
        verifierPeutChoisirHeros(joueurId);
        herosParJoueur.put(joueurId, herosId);
    }
    public synchronized void verifierPeutChoisirHeros(UUID joueurId) {
        verifierOuvert();
        if (!herosParJoueur.containsKey(joueurId)) {
            throw new JoueurAbsentException();
        }
    }

    public synchronized Map<UUID, UUID> selections() {
        return new LinkedHashMap<>(herosParJoueur);
    }

    public synchronized void verifierPeutLancer(UUID demandeurId) {
        if (!hostId.equals(demandeurId)) {
            throw new PasHoteException();
        }
        verifierOuvert();
        if (herosParJoueur.size() < MIN_JOUEURS_POUR_LANCER) {
            throw new PasAssezDeJoueursException();
        }
        if (herosParJoueur.containsValue(null)) {
            throw new JoueursPasPretsException();
        }
    }

    public synchronized void lancer(UUID demandeurId) {
        verifierPeutLancer(demandeurId);
        etat = EtatLobby.STARTED;
    }

    private void verifierOuvert() {
        if (etat == EtatLobby.STARTED) {
            throw new PartieDejaLanceeException();
        }
        if (etat == EtatLobby.CLOSED) {
            throw new LobbyIntrouvableException(id);
        }
    }
}
