package apijeurole.heros.application;

import apijeurole.heros.domain.equipement.CatalogueEquipement;
import apijeurole.heros.domain.exception.EquipementIntrouvableException;

import java.util.List;

public class EquipementService {

    private final CatalogueEquipement catalogue;

    public EquipementService(CatalogueEquipement catalogue) {
        this.catalogue = catalogue;
    }

    public List<EquipementVue> consulterCatalogue() {
        return catalogue.tous().stream().map(EquipementVueMapper::versVue).toList();
    }

    public EquipementVue consulter(String equipementId) {
        return catalogue.trouver(equipementId)
                .map(EquipementVueMapper::versVue)
                .orElseThrow(() -> new EquipementIntrouvableException(equipementId));
    }
}
