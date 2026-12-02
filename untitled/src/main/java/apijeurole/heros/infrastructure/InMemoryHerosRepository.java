package apijeurole.heros.infrastructure;

import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.autre.Nom;
import apijeurole.heros.domain.exception.NomDejaUtiliseException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryHerosRepository implements HerosRepository {

    // Ordre d'insertion conservé : la liste d'un joueur va du plus ancien au plus récent héros (H2).
    // Un nouvel enregistrement d'un héros déjà présent ne change pas sa position.
    private final Map<UUID, Heros> herosParId = Collections.synchronizedMap(new LinkedHashMap<>());
    // Index des noms (en minuscules) -> id du héros ; sert à garantir l'unicité
    private final ConcurrentHashMap<String, UUID> idParNom = new ConcurrentHashMap<>();

    @Override
    public void sauvegarder(Heros heros) {
        Objects.requireNonNull(heros, "Le héros est obligatoire.");

        // putIfAbsent est atomique : deux requêtes simultanées avec le même nom ne passent pas toutes les deux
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