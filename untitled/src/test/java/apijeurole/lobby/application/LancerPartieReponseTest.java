package apijeurole.lobby.application;

import apijeurole.joueur.domain.Joueur;
import apijeurole.lobby.api.LobbyResource;
import apijeurole.lobby.infrastructure.InMemoryLobbyRepository;
import apijeurole.partie.api.PartieResponseMapper;
import apijeurole.partie.api.dto.PartieResponse;
import apijeurole.partie.application.ConsulterPartieUseCase;
import apijeurole.partie.domain.HerosGateway.HerosApercu;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.Principal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** P1 : le lancement renvoie 201, l'en-tête Location et la même représentation que GET /games/{id}. */
class LancerPartieReponseTest extends LobbyServiceTestBase {

    private LobbyResource ressource;
    private Joueur aria;
    private Joueur bram;
    private UUID thorin;
    private UUID eldrin;
    private UUID lobbyId;

    private static SecurityContext contexte(UUID joueurId) {
        return new SecurityContext() {
            public Principal getUserPrincipal() { return joueurId::toString; }
            public boolean isUserInRole(String role) { return false; }
            public boolean isSecure() { return false; }
            public String getAuthenticationScheme() { return "Bearer"; }
        };
    }

    @BeforeEach
    void preparer() {
        service = new LobbyService(new InMemoryLobbyRepository(), joueurs, herosGateway, parties);
        aria = nouveauJoueur("Aria");
        bram = nouveauJoueur("Bram");
        thorin = nouveauHeros(aria, "Thorin");
        eldrin = nouveauHeros(bram, "Eldrin");
        ConsulterPartieUseCase consulter = new ConsulterPartieUseCase(parties, id -> {
            var h = herosConnus.get(id);
            return Optional.of(new HerosApercu(h.id(), h.nom(), h.proprietaireId(), 1, 10, 10));
        });
        ressource = new LobbyResource(service, consulter, new PartieResponseMapper());
        lobbyId = service.creerLobby(aria.getId()).id();
        service.rejoindreLobby(lobbyId, bram.getId());
        service.choisirHeros(lobbyId, aria.getId(), thorin);
        service.choisirHeros(lobbyId, bram.getId(), eldrin);
    }

    @Test
    void le_lancement_renvoie_201_location_et_la_partie_en_cours() {
        Response reponse = ressource.lancerPartie(lobbyId, contexte(aria.getId()));
        PartieResponse partie = (PartieResponse) reponse.getEntity();
        assertEquals(201, reponse.getStatus());
        assertEquals("/games/" + partie.id(), reponse.getLocation().toString());
        assertEquals(lobbyId.toString(), partie.lobbyId());
        assertEquals("FREE_FOR_ALL", partie.mode());
        assertEquals("IN_PROGRESS", partie.state());
        assertNull(partie.winnerHeroId());
    }

    @Test
    void la_partie_regroupe_exactement_les_heros_selectionnes_un_par_joueur_avec_tous_leurs_pv() {
        PartieResponse partie = (PartieResponse) ressource.lancerPartie(lobbyId, contexte(aria.getId())).getEntity();
        assertEquals(2, partie.heroes().size());
        assertEquals(thorin.toString(), partie.heroes().get(0).id());
        assertEquals(aria.getId().toString(), partie.heroes().get(0).playerId());
        assertEquals(eldrin.toString(), partie.heroes().get(1).id());
        assertEquals(bram.getId().toString(), partie.heroes().get(1).playerId());
        partie.heroes().forEach(h -> assertEquals(h.hitPoints().max(), h.hitPoints().current()));
    }
}