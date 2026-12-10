package apijeurole.partie.domain;

import java.util.Optional;
import java.util.UUID;

public interface HerosGateway {
    Optional<HerosApercu> trouver(UUID herosId);

    record HerosApercu(UUID id, String nom, UUID joueurId, int niveau, int pvActuel, int pvMax) {}
}
