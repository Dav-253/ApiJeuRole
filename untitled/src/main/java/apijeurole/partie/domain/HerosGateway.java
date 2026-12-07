package apijeurole.partie.domain;

import java.util.Optional;
import java.util.UUID;

/** Port : ce que le module partie a besoin de savoir d'un héros, sans dépendre du module heros. */
public interface HerosGateway {

    Optional<HerosApercu> trouver(UUID herosId);

    /** Ce qui est visible d'un héros dans une partie : jamais ses caractéristiques, son équipement ni son inventaire. */
    record HerosApercu(UUID id, String nom, UUID joueurId, int niveau, int pvActuel, int pvMax) {}
}
