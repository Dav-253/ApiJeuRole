package apijeurole.heros.domain;

import apijeurole.heros.domain.exception.NomDejaUtiliseException;
import apijeurole.heros.domain.valeur.Nom;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HerosRepository extends HerosFactory.NomRepository {
    void sauvegarder(Heros heros);

    Optional<Heros> trouverParId(UUID id);

    List<Heros> trouverParProprietaire(UUID proprietaireId);

    @Override
    boolean nomExiste(Nom nom);
}
