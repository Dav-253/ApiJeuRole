package apijeurole.heros;

import apijeurole.commun.util.LanceurDes;
import apijeurole.heros.api.EquipementResource;
import apijeurole.heros.api.HerosResource;
import apijeurole.heros.application.EquipementService;
import apijeurole.heros.application.HerosService;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.equipement.CatalogueEquipement;
import org.glassfish.jersey.server.ResourceConfig;

/** DÉMARRAGE — installer du module héros. */
public class HerosInstaller {

    private final EquipementService equipementService;
    private final HerosService herosService;

    public HerosInstaller(HerosRepository herosRepository, CatalogueEquipement catalogue, LanceurDes lanceur) {
        this.equipementService = new EquipementService(catalogue);
        this.herosService = new HerosService(herosRepository, catalogue, lanceur);
    }

    public void install(ResourceConfig resourceConfig) {
        resourceConfig.register(new HerosResource(herosService));
        resourceConfig.register(new EquipementResource(equipementService));
    }
}