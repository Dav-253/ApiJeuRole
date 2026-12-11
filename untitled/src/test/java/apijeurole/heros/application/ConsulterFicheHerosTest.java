package apijeurole.heros.application;

import apijeurole.commun.domain.CategorieErreur;
import apijeurole.commun.domain.ErreurMetier;
import apijeurole.commun.infrastructure.DesAleatoires;
import apijeurole.heros.api.dto.HeroSheetResponse;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.infrastructure.InMemoryCatalogueEquipement;
import apijeurole.heros.infrastructure.InMemoryHerosRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConsulterFicheHerosTest {
    private InMemoryHerosRepository repository;
    private HerosService service;
    private final UUID aria = UUID.randomUUID();
    private final UUID bram = UUID.randomUUID();
    private Heros thorin;

    private Heros entite(HerosVue vue) {
        return repository.trouverParId(vue.id()).orElseThrow();
    }

    @BeforeEach
    void preparer() {
        repository = new InMemoryHerosRepository();
        service = new HerosService(repository, new InMemoryCatalogueEquipement(), new DesAleatoires());
        Map<TypeCaracteristique, Integer> m = new EnumMap<>(TypeCaracteristique.class);
        m.put(TypeCaracteristique.FORCE, 15);
        m.put(TypeCaracteristique.DEXTERITE, 12);
        m.put(TypeCaracteristique.CONSTITUTION, 14);
        m.put(TypeCaracteristique.INTELLIGENCE, 8);
        m.put(TypeCaracteristique.SAGESSE, 10);
        m.put(TypeCaracteristique.CHARISME, 10);
        thorin = entite(service.creerHeros(aria, "Thorin", "DWARF", "WARRIOR", m));
    }

    @Test
    void le_proprietaire_consulte_la_fiche_complete() {
        HeroSheetResponse fiche = HeroSheetResponse.de(service.consulterHeros(aria, thorin.getId()));
        assertEquals(thorin.getId().toString(), fiche.id());
        assertEquals("Thorin", fiche.name());
        assertEquals(1, fiche.level());
        assertEquals(0, fiche.experience());
        assertEquals(16, fiche.abilities().constitution().score());
        assertEquals(15, fiche.hitPoints().max());
        assertEquals("longsword", fiche.weapon().id());
        assertEquals("chain-mail", fiche.armor().id());
        assertEquals(2, fiche.inventory().size());
    }

    @Test
    void la_fiche_reflete_l_etat_reel_du_heros() {
        assertEquals(15, service.consulterHeros(aria, thorin.getId()).pointsVie().actuels());
    }

    @Test
    void la_fiche_d_un_autre_joueur_donne_FORBIDDEN() {
        ErreurMetier erreur = assertThrows(ErreurMetier.class, () -> service.consulterHeros(bram, thorin.getId()));
        assertEquals("FORBIDDEN", erreur.getCode());
        assertEquals(CategorieErreur.INTERDIT, erreur.getCategorie());
    }

    @Test
    void un_heros_inexistant_donne_HERO_NOT_FOUND() {
        ErreurMetier erreur = assertThrows(ErreurMetier.class, () -> service.consulterHeros(aria, UUID.randomUUID()));
        assertEquals("HERO_NOT_FOUND", erreur.getCode());
        assertEquals(CategorieErreur.INTROUVABLE, erreur.getCategorie());
    }
}
