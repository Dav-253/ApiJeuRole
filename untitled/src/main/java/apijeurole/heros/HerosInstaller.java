package apijeurole.heros;

import apijeurole.heros.api.EquipementResource;
import apijeurole.heros.application.EquipementService;
import apijeurole.heros.domain.equipement.CatalogueEquipement;
import org.glassfish.jersey.server.ResourceConfig;

/** DÉMARRAGE — installer du module héros. */
public class HerosInstaller {

    private final EquipementService equipementService;

    public HerosInstaller(CatalogueEquipement catalogue) {
        this.equipementService = new EquipementService(catalogue);
    }

    public void install(ResourceConfig resourceConfig) {
        resourceConfig.register(new EquipementResource(equipementService));
    }
}