package apijeurole.combat.application;

import apijeurole.commun.domain.ActionInterditeException;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.exception.HerosIntrouvableException;

import java.util.UUID;

class ChargeurDeHeros {

    private final HerosRepository herosRepository;

    ChargeurDeHeros(HerosRepository herosRepository) {
        this.herosRepository = herosRepository;
    }

    Heros duJoueur(UUID joueurId, UUID herosId) {
        Heros heros = herosRepository.trouverParId(herosId).orElseThrow(() -> new HerosIntrouvableException(herosId));
        if (!heros.getProprietaireId().equals(joueurId)) {
            throw new ActionInterditeException("Ce héros appartient à un autre joueur.");
        }
        return heros;
    }
}
