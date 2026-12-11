package apijeurole.lobby.domain;

import java.util.Optional;
import java.util.UUID;

public interface HerosGateway {
    Optional<HerosResume> trouver(UUID herosId);
    record HerosResume(UUID id, UUID proprietaireId, String nom) {}
}
