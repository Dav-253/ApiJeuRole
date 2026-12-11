package apijeurole.partie.infrastructure;

import apijeurole.heros.domain.HerosRepository;
import apijeurole.partie.domain.HerosGateway;

import java.util.Optional;
import java.util.UUID;

public class HerosGatewayAdapter implements HerosGateway {
    private final HerosRepository herosRepository;

    public HerosGatewayAdapter(HerosRepository herosRepository) {
        this.herosRepository = herosRepository;
    }

    @Override
    public Optional<HerosApercu> trouver(UUID herosId) {
        return herosRepository.trouverParId(herosId)
                .map(h -> new HerosApercu(h.getId(), h.getNom(), h.getProprietaireId(),
                        h.getNiveauActuel(), h.getPvActuel(), h.getPvMax()));
    }
}
