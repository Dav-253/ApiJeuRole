package apijeurole.lobby.application;

import java.util.UUID;

public record LobbyResume(UUID id, UUID hostId, int nombreJoueurs, int maximumJoueurs) {}
