package apijeurole.config;

import apijeurole.combat.api.CombatResource;
import apijeurole.combat.api.FuiteResource;
import apijeurole.combat.api.GardeResource;
import apijeurole.combat.api.TirPrecisResource;
import apijeurole.combat.application.AttaquerService;
import apijeurole.combat.application.FuirService;
import apijeurole.combat.application.GardeService;
import apijeurole.commun.domain.LanceurDes;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.equipement.CatalogueEquipement;
import apijeurole.partie.domain.PartieRepository;
import org.glassfish.jersey.server.ResourceConfig;

public class CombatInstaller {
    private final AttaquerService attaquerService;
    private final FuirService fuirService;
    private final GardeService gardeService;

    public CombatInstaller(HerosRepository herosRepository, PartieRepository partieRepository,
                           CatalogueEquipement catalogue, LanceurDes lanceur) {
        this.attaquerService = new AttaquerService(herosRepository, partieRepository, catalogue, lanceur);
        this.fuirService = new FuirService(herosRepository, partieRepository);
        this.gardeService = new GardeService(herosRepository, partieRepository);
    }

    public void install(ResourceConfig resourceConfig) {
        resourceConfig.register(new CombatResource(attaquerService));
        resourceConfig.register(new FuiteResource(fuirService));
        resourceConfig.register(new GardeResource(gardeService));
        resourceConfig.register(new TirPrecisResource(attaquerService));
    }
}
