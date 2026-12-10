package apijeurole.lobby.infrastructure;

import apijeurole.lobby.domain.Lobby;
import apijeurole.lobby.domain.LobbyRepository;
import apijeurole.lobby.domain.exception.LobbyIntrouvableException;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryLobbyRepository implements LobbyRepository {
    private final Map<UUID, Lobby> lobbys = new ConcurrentHashMap<>();

    @Override
    public void save(Lobby lobby) {
        lobbys.put(lobby.getId(), lobby);
    }

    @Override
    public Lobby fetchById(UUID id) {
        Lobby lobby = lobbys.get(id);
        if (lobby == null) {
            throw new LobbyIntrouvableException(id);
        }
        return lobby;
    }

    @Override
    public Collection<Lobby> findAll() {
        return List.copyOf(lobbys.values());
    }
}
