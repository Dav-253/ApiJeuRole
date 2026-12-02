package apijeurole.heros.application;

import apijeurole.heros.api.HeroSummaryResponse;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.infrastructure.InMemoryCatalogueEquipement;
import apijeurole.heros.infrastructure.InMemoryHerosRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ListerHerosTest {

    private InMemoryHerosRepository depot;
    private HerosService service;
    private final UUID aria = UUID.randomUUID();
    private final UUID bram = UUID.randomUUID();

    @BeforeEach
    void preparer() {
        depot = new InMemoryHerosRepository();
        service = new HerosService(depot, new InMemoryCatalogueEquipement());
    }

    private Heros creer(UUID joueur, String nom, String espece, String classe) {
        Map<TypeCaracteristique, Integer> m = new EnumMap<>(TypeCaracteristique.class);
        for (TypeCaracteristique t : TypeCaracteristique.values()) {
            m.put(t, 10);
        }
        return service.creerHeros(joueur, nom, espece, classe, m);
    }

    @Test
    void un_joueur_sans_heros_obtient_une_liste_vide() {
        assertEquals(0, service.listerHeros(aria).size());
    }

    @Test
    void la_liste_ne_montre_que_les_heros_du_joueur_du_plus_ancien_au_plus_recent() {
        creer(aria, "Thorin", "DWARF", "WARRIOR");
        creer(bram, "Eldrin", "ELF", "RANGER");
        creer(aria, "Jean Pierre", "HUMAN", "RANGER");
        creer(aria, "Aaron", "ORC", "WARRIOR");

        List<Heros> liste = service.listerHeros(aria);
        assertEquals(List.of("Thorin", "Jean Pierre", "Aaron"), liste.stream().map(Heros::getNom).toList());
        assertEquals(List.of("Eldrin"), service.listerHeros(bram).stream().map(Heros::getNom).toList());
    }

    @Test
    void l_ordre_reste_le_meme_apres_un_nouvel_enregistrement() {
        Heros premier = creer(aria, "Thorin", "DWARF", "WARRIOR");
        creer(aria, "Eldrin", "ELF", "RANGER");
        // le dépôt est réutilisé quand un héros change (blessure, potion...) : sa position ne change pas
        depot.sauvegarder(premier);
        assertEquals("Thorin", service.listerHeros(aria).get(0).getNom());
        assertEquals(premier.getId(), service.listerHeros(aria).get(0).getId());
    }

    @Test
    void chaque_heros_est_presente_par_nom_espece_classe_et_niveau() {
        creer(aria, "Thorin", "DWARF", "WARRIOR");
        HeroSummaryResponse r = HeroSummaryResponse.de(service.listerHeros(aria).get(0));
        assertEquals("Thorin", r.name());
        assertEquals("DWARF", r.species());
        assertEquals("WARRIOR", r.heroClass());
        assertEquals(1, r.level());
    }
}