package apijeurole.config;

import apijeurole.combat.api.CombatResource;
import apijeurole.combat.application.AttaquerService;
import apijeurole.commun.domain.LanceurDes;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.equipement.CatalogueEquipement;
import apijeurole.partie.domain.PartieRepository;
import org.glassfish.jersey.server.ResourceConfig;

public class CombatInstaller {
    private final AttaquerService attaquerService;

    public CombatInstaller(HerosRepository herosRepository, PartieRepository partieRepository,
                           CatalogueEquipement catalogue, LanceurDes lanceur) {
        this.attaquerService = new AttaquerService(herosRepository, partieRepository, catalogue, lanceur);
    }

    public void install(ResourceConfig resourceConfig) {
        resourceConfig.register(new CombatResource(attaquerService));
    }
}
