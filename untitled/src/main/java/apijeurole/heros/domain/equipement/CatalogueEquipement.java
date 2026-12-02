package apijeurole.heros.domain.equipement;

import java.util.List;
import java.util.Optional;

/** Port : le catalogue d'équipement est le même pour tous les joueurs et ne se modifie pas. */
public interface CatalogueEquipement {

    /** Tous les équipements, dans l'ordre du catalogue. */
    List<Equipement> tous();

    Optional<Equipement> trouver(String id);
}