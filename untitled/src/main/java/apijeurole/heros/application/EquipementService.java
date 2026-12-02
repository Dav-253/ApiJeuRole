package apijeurole.heros.application;

import apijeurole.heros.domain.equipement.CatalogueEquipement;
import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.domain.exception.EquipementIntrouvableException;

import java.util.List;

/** Consultation du catalogue d'équipement (E1, E2). */
public class EquipementService {

    private final CatalogueEquipement catalogue;

    public EquipementService(CatalogueEquipement catalogue) {
        this.catalogue = catalogue;
    }

    public List<Equipement> consulterCatalogue() {
        return catalogue.tous();
    }

    public Equipement consulter(String equipementId) {
        return catalogue.trouver(equipementId).orElseThrow(() -> new EquipementIntrouvableException(equipementId));
    }
}