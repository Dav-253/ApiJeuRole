package apijeurole.partie.infrastructure;

import apijeurole.partie.domain.EtatPartie;
import apijeurole.partie.domain.MembreGroupe;
import apijeurole.partie.domain.Partie;

import java.util.UUID;

public class PartiePersistenceMapper {

    public PartiePersistenceModel toPersistence(Partie partie) {
        return new PartiePersistenceModel(
                partie.getId().toString(),
                partie.getLobbyId().toString(),
                partie.getGroupe().stream()
                        .map(m -> new PartiePersistenceModel.MembreModel(
                                m.joueurId().toString(), m.herosId().toString()))
                        .toList(),
                partie.getEtat().name(),
                partie.getGagnantHerosId().map(UUID::toString).orElse(null));
    }

    public Partie toDomain(PartiePersistenceModel model) {
        return new Partie(
                UUID.fromString(model.id()),
                UUID.fromString(model.lobbyId()),
                model.groupe().stream()
                        .map(m -> new MembreGroupe(UUID.fromString(m.joueurId()), UUID.fromString(m.herosId())))
                        .toList(),
                EtatPartie.valueOf(model.etat()),
                model.gagnantHerosId() == null ? null : UUID.fromString(model.gagnantHerosId()));
    }
}
