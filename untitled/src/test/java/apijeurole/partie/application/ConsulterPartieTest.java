package apijeurole.partie.application;

import apijeurole.commun.domain.CategorieErreur;
import apijeurole.commun.domain.ErreurMetier;
import apijeurole.partie.api.PartieResponseMapper;
import apijeurole.partie.api.dto.PartieResponse;
import apijeurole.partie.domain.HerosGateway;
import apijeurole.partie.domain.MembreGroupe;
import apijeurole.partie.domain.Partie;
import apijeurole.partie.infrastructure.InMemoryPartieRepository;
import apijeurole.partie.infrastructure.PartiePersistenceMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsulterPartieTest {

    private final UUID aria = UUID.randomUUID();
    private final UUID bram = UUID.randomUUID();
    private final UUID intrus = UUID.randomUUID();
    private final UUID thorin = UUID.randomUUID();
    private final UUID eldrin = UUID.randomUUID();
    private final Map<UUID, HerosGateway.HerosApercu> heros = new HashMap<>();
    private final InMemoryPartieRepository parties = new InMemoryPartieRepository(new PartiePersistenceMapper());
    private final PartieResponseMapper mapper = new PartieResponseMapper();
    private ConsulterPartieUseCase useCase;
    private Partie partie;

    @BeforeEach
    void preparer() {
        heros.put(thorin, new HerosGateway.HerosApercu(thorin, "Thorin", aria, 2, 24, 24));
        heros.put(eldrin, new HerosGateway.HerosApercu(eldrin, "Eldrin", bram, 1, 0, 10));
        useCase = new ConsulterPartieUseCase(parties, id -> Optional.ofNullable(heros.get(id)));
        partie = new Partie(UUID.randomUUID(), UUID.randomUUID(),
                List.of(new MembreGroupe(aria, thorin), new MembreGroupe(bram, eldrin)));
        parties.save(partie);
    }

    private PartieResponse consulter(UUID joueur) {
        return mapper.toResponse(useCase.execute(new ConsulterPartieQuery(partie.getId(), joueur)));
    }

    @Test
    void une_partie_en_cours_montre_son_etat_et_aucun_gagnant() {
        PartieResponse r = consulter(aria);
        assertEquals(partie.getId().toString(), r.id());
        assertEquals(partie.getLobbyId().toString(), r.lobbyId());
        assertEquals("FREE_FOR_ALL", r.mode());
        assertEquals("IN_PROGRESS", r.state());
        assertNull(r.winnerHeroId());
    }

    @Test
    void chaque_heros_montre_son_nom_son_joueur_son_niveau_et_ses_points_de_vie() {
        PartieResponse r = consulter(bram);
        assertEquals(2, r.heroes().size());
        PartieResponse.HeroResponse t = r.heroes().get(0);
        assertEquals(thorin.toString(), t.id());
        assertEquals("Thorin", t.name());
        assertEquals(aria.toString(), t.playerId());
        assertEquals(2, t.level());
        assertEquals(24, t.hitPoints().current());
        assertEquals(24, t.hitPoints().max());
        PartieResponse.HeroResponse e = r.heroes().get(1);
        assertEquals(0, e.hitPoints().current()); // éliminé : 0 point de vie
        assertEquals(10, e.hitPoints().max());
    }

    @Test
    void une_partie_terminee_montre_son_gagnant() {
        partie.terminer(thorin);
        parties.save(partie);
        PartieResponse r = consulter(aria);
        assertEquals("FINISHED", r.state());
        assertEquals(thorin.toString(), r.winnerHeroId());
    }

    @Test
    void seuls_les_joueurs_de_la_partie_peuvent_la_consulter_meme_terminee() {
        ErreurMetier erreur = assertThrows(ErreurMetier.class, () -> consulter(intrus));
        assertEquals("FORBIDDEN", erreur.getCode());
        assertEquals(CategorieErreur.INTERDIT, erreur.getCategorie());
        partie.terminer(thorin);
        parties.save(partie);
        assertEquals("FORBIDDEN", assertThrows(ErreurMetier.class, () -> consulter(intrus)).getCode());
        assertEquals("FINISHED", consulter(bram).state());
    }

    @Test
    void une_partie_inexistante_donne_GAME_NOT_FOUND() {
        ErreurMetier erreur = assertThrows(ErreurMetier.class,
                () -> useCase.execute(new ConsulterPartieQuery(UUID.randomUUID(), aria)));
        assertEquals("GAME_NOT_FOUND", erreur.getCode());
        assertEquals(CategorieErreur.INTROUVABLE, erreur.getCategorie());
    }

    @Test
    void le_gagnant_et_l_etat_survivent_a_la_persistance() {
        partie.terminer(eldrin);
        parties.save(partie);
        Partie relue = parties.fetchById(partie.getId());
        assertTrue(relue.estTerminee());
        assertEquals(eldrin, relue.getGagnantHerosId().orElseThrow());
    }

    @Test
    void une_partie_terminee_n_est_plus_une_partie_en_cours_pour_ses_heros() {
        assertTrue(parties.trouverPartieEnCoursDuHeros(thorin).isPresent());
        assertTrue(parties.herosDejaEnPartieEnCours(List.of(thorin)).contains(thorin));
        partie.terminer(thorin);
        parties.save(partie);
        assertFalse(parties.trouverPartieEnCoursDuHeros(thorin).isPresent());
        assertTrue(parties.herosDejaEnPartieEnCours(List.of(thorin, eldrin)).isEmpty());
    }

    @Test
    void un_gagnant_etranger_a_la_partie_est_refuse() {
        assertThrows(IllegalArgumentException.class, () -> partie.terminer(UUID.randomUUID()));
    }
}
