package apijeurole.partie.domain;

import apijeurole.partie.domain.exception.GroupeInvalideException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Une partie « chacun pour soi » : de 2 à 4 héros, un par joueur, sans équipes ni tours. Elle se termine dès
 * qu'il ne reste qu'un héros debout, qui en est le gagnant.
 */
public class Partie {

    public static final int TAILLE_GROUPE_MIN = 2;
    public static final int TAILLE_GROUPE_MAX = 4;

    private final UUID id;
    private final UUID lobbyId;
    private final List<MembreGroupe> groupe;
    private EtatPartie etat;
    private UUID gagnantHerosId;

    /** Nouvelle partie, en cours. */
    public Partie(UUID id, UUID lobbyId, List<MembreGroupe> groupe) {
        this(id, lobbyId, groupe, EtatPartie.EN_COURS, null);
    }

    /** Reconstitution depuis la persistance. */
    public Partie(UUID id, UUID lobbyId, List<MembreGroupe> groupe, EtatPartie etat, UUID gagnantHerosId) {
        this.id = Objects.requireNonNull(id, "L'identifiant de la partie est obligatoire.");
        this.lobbyId = Objects.requireNonNull(lobbyId, "Le lobby est obligatoire.");
        this.groupe = List.copyOf(verifierGroupe(groupe));
        this.etat = Objects.requireNonNull(etat, "L'état est obligatoire.");
        this.gagnantHerosId = gagnantHerosId;
        if ((etat == EtatPartie.TERMINEE) != (gagnantHerosId != null)) {
            throw new IllegalArgumentException("Une partie a un gagnant si et seulement si elle est terminée.");
        }
        if (gagnantHerosId != null && !contientHeros(gagnantHerosId)) {
            throw new IllegalArgumentException("Le gagnant doit faire partie de la partie.");
        }
    }

    private static List<MembreGroupe> verifierGroupe(List<MembreGroupe> groupe) {
        if (groupe == null || groupe.size() < TAILLE_GROUPE_MIN || groupe.size() > TAILLE_GROUPE_MAX) {
            throw new GroupeInvalideException("Taille reçue : " + (groupe == null ? 0 : groupe.size()) + ".");
        }
        Set<UUID> joueurs = new HashSet<>();
        Set<UUID> heros = new HashSet<>();
        for (MembreGroupe membre : groupe) {
            if (!joueurs.add(membre.joueurId()) || !heros.add(membre.herosId())) {
                throw new GroupeInvalideException("Un joueur ou un héros apparaît deux fois.");
            }
        }
        return new ArrayList<>(groupe);
    }

    public UUID getId() { return id; }

    public UUID getLobbyId() { return lobbyId; }

    public List<MembreGroupe> getGroupe() { return groupe; }

    public EtatPartie getEtat() { return etat; }

    public boolean estTerminee() { return etat == EtatPartie.TERMINEE; }

    public Optional<UUID> getGagnantHerosId() { return Optional.ofNullable(gagnantHerosId); }

    public boolean contientHeros(UUID herosId) {
        return groupe.stream().anyMatch(m -> m.herosId().equals(herosId));
    }

    /** Vrai si le joueur a un héros dans cette partie. */
    public boolean contientJoueur(UUID joueurId) {
        return groupe.stream().anyMatch(m -> m.joueurId().equals(joueurId));
    }

    public List<UUID> getHerosIds() {
        return groupe.stream().map(MembreGroupe::herosId).toList();
    }

    /** Termine la partie : le héros donné en est le gagnant. */
    public void terminer(UUID gagnantHerosId) {
        if (!contientHeros(Objects.requireNonNull(gagnantHerosId, "Le gagnant est obligatoire."))) {
            throw new IllegalArgumentException("Le gagnant doit faire partie de la partie.");
        }
        this.etat = EtatPartie.TERMINEE;
        this.gagnantHerosId = gagnantHerosId;
    }
}
