package apijeurole.partie.domain;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface PartieRepository {
    void save(Partie partie);

    /** @throws apijeurole.partie.domain.exception.PartieIntrouvableException si la partie n'existe pas */
    Partie fetchById(UUID id);

    /** Ceux des héros donnés qui sont dans une partie qui n'est pas terminée. */
    Set<UUID> herosDejaEnPartieEnCours(Collection<UUID> herosIds);

    /** La partie en cours où ce héros est engagé, s'il y en a une. */
    Optional<Partie> trouverPartieEnCoursDuHeros(UUID herosId);
}
