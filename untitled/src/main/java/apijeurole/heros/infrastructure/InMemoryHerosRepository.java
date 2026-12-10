package apijeurole.heros.infrastructure;

import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.exception.NomDejaUtiliseException;
import apijeurole.heros.domain.valeur.Nom;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryHerosRepository implements HerosRepository {
    private final Map<UUID, Heros> herosParId = Collections.synchronizedMap(new LinkedHashMap<>());

    private final ConcurrentHashMap<String, UUID> idParNom = new ConcurrentHashMap<>();

    @Override
    public void sauvegarder(Heros heros) {
        Objects.requireNonNull(heros, "Le héros est obligatoire.");

        UUID existant = idParNom.putIfAbsent(cle(heros.getNom()), heros.getId());
        if (existant != null && !existant.equals(heros.getId())) {
            throw new NomDejaUtiliseException("Le nom « " + heros.getNom() + " » est déjà utilisé.");
        }
        herosParId.put(heros.getId(), heros);
    }

    @Override
    public Optional<Heros> trouverParId(UUID id) {
        return Optional.ofNullable(herosParId.get(id));
    }

    @Override
    public List<Heros> trouverParProprietaire(UUID proprietaireId) {
        synchronized (herosParId) {
            return herosParId.values().stream()
                    .filter(h -> h.getProprietaireId().equals(proprietaireId))
                    .toList();
        }
    }

    @Override
    public boolean nomExiste(Nom nom) {
        return idParNom.containsKey(cle(nom.getValue()));
    }

    private static String cle(String nom) {
        return nom.toLowerCase(Locale.ROOT);
    }
}
