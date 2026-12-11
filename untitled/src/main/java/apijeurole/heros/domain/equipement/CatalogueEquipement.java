package apijeurole.heros.domain.equipement;

import java.util.List;
import java.util.Optional;

public interface CatalogueEquipement {
    List<Equipement> tous();

    Optional<Equipement> trouver(String id);
}
