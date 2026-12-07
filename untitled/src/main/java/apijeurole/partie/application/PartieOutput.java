package apijeurole.partie.application;

import apijeurole.partie.domain.EtatPartie;

import java.util.List;
import java.util.UUID;

/** Vue d'une partie (P1, P2). {@code gagnantHerosId} est null tant que la partie est en cours. */
public record PartieOutput(
        UUID id,
        UUID lobbyId,
        EtatPartie etat,
        UUID gagnantHerosId,
        List<HerosOutput> heros) {

    public record HerosOutput(UUID id, String nom, UUID joueurId, int niveau, int pvActuel, int pvMax) {}
}
