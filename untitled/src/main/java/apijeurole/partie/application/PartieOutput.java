package apijeurole.partie.application;

import java.util.List;
import java.util.UUID;

public record PartieOutput(
        UUID id,
        UUID lobbyId,
        boolean terminee,
        UUID gagnantHerosId,
        List<HerosOutput> heros) {
    public record HerosOutput(UUID id, String nom, UUID joueurId, int niveau, int pvActuel, int pvMax) {}
}
