package apijeurole.config;

import apijeurole.commun.api.ErreurMetierMapper;
import apijeurole.commun.domain.LanceurDes;
import apijeurole.commun.infrastructure.DesAleatoires;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.infrastructure.InMemoryCatalogueEquipement;
import apijeurole.heros.infrastructure.InMemoryHerosRepository;
import apijeurole.joueur.domain.JoueurRepository;
import apijeurole.joueur.infrastructure.Argon2PasswordHasher;
import apijeurole.joueur.infrastructure.InMemoryGestionJetons;
import apijeurole.joueur.infrastructure.InMemoryJoueurRepository;
import apijeurole.partie.domain.PartieRepository;
import apijeurole.partie.infrastructure.InMemoryPartieRepository;
import apijeurole.partie.infrastructure.PartiePersistenceMapper;
import org.glassfish.jersey.server.ResourceConfig;

public class ConfigurationApplication {

    private final JoueurRepository joueurRepository = new InMemoryJoueurRepository();
    private final HerosRepository herosRepository = new InMemoryHerosRepository();
    private final InMemoryCatalogueEquipement catalogue = new InMemoryCatalogueEquipement();
    private final PartieRepository partieRepository = new InMemoryPartieRepository(new PartiePersistenceMapper());
    private final LanceurDes des = new DesAleatoires();

    public ResourceConfig creer() {
        ResourceConfig config = new ResourceConfig();
        config.register(new ErreurMetierMapper());
        installerJoueurs(config);
        installerHeros(config);
        installerPartiesEtLobbies(config);
        installerCombat(config);
        return config;
    }

    private void installerJoueurs(ResourceConfig config) {
        new JoueurInstaller(joueurRepository, new Argon2PasswordHasher(), new InMemoryGestionJetons())
                .install(config);
    }

    private void installerHeros(ResourceConfig config) {
        new HerosInstaller(herosRepository, catalogue, des).install(config);
    }

    private void installerPartiesEtLobbies(ResourceConfig config) {
        PartieInstaller partieInstaller = new PartieInstaller(partieRepository, herosRepository);
        new LobbyInstaller(joueurRepository, herosRepository, partieRepository,
                partieInstaller.consulterPartieUseCase(), partieInstaller.responseMapper()).install(config);
        partieInstaller.install(config);
    }

    private void installerCombat(ResourceConfig config) {
        new CombatInstaller(herosRepository, partieRepository, catalogue, des).install(config);
    }
}
