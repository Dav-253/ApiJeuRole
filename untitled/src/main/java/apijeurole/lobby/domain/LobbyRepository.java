package apijeurole.lobby.domain;

import java.util.Collection;
import java.util.UUID;

public interface LobbyRepository {
    void save(Lobby lobby);

    Lobby fetchById(UUID id);

    Collection<Lobby> findAll();
}
