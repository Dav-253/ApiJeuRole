package apijeurole.partie;

import apijeurole.heros.domain.HerosRepository;
import apijeurole.partie.api.PartieResponseMapper;
import apijeurole.partie.api.PartieRessource;
import apijeurole.partie.application.ConsulterPartieUseCase;
import apijeurole.partie.domain.PartieRepository;
import apijeurole.partie.infrastructure.HerosGatewayAdapter;
import org.glassfish.jersey.server.ResourceConfig;

/** DÉMARRAGE — installer du module partie : GET /games/{id}. */
public class PartieInstaller {

    private final ConsulterPartieUseCase consulterPartieUseCase;
    private final PartieResponseMapper responseMapper = new PartieResponseMapper();

    public PartieInstaller(PartieRepository partieRepository, HerosRepository herosRepository) {
        this.consulterPartieUseCase = new ConsulterPartieUseCase(
                partieRepository, new HerosGatewayAdapter(herosRepository));
    }

    public ConsulterPartieUseCase consulterPartieUseCase() {
        return consulterPartieUseCase;
    }

    public PartieResponseMapper responseMapper() {
        return responseMapper;
    }

    public void install(ResourceConfig resourceConfig) {
        resourceConfig.register(new PartieRessource(consulterPartieUseCase, responseMapper));
    }
}
