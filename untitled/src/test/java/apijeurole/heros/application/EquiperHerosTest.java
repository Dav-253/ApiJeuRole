package apijeurole.heros.application;

import apijeurole.commun.domain.CategorieErreur;
import apijeurole.commun.domain.ErreurMetier;
import apijeurole.commun.infrastructure.DesAleatoires;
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

class EquiperHerosTest {
    private InMemoryHerosRepository repository;
    private HerosService service;
    private final UUID aria = UUID.randomUUID();
    private final UUID bram = UUID.randomUUID();
    private Heros thorin;
    private Heros eldrin;

    private Heros entite(HerosVue vue) {
        return repository.trouverParId(vue.id()).orElseThrow();
    }

    @BeforeEach
    void preparer() {
        repository = new InMemoryHerosRepository();
        service = new HerosService(repository, new InMemoryCatalogueEquipement(), new DesAleatoires());
        Map<TypeCaracteristique, Integer> m = new EnumMap<>(TypeCaracteristique.class);
        for (TypeCaracteristique t : TypeCaracteristique.values()) {
            m.put(t, 12);
        }
        thorin = entite(service.creerHeros(aria, "Thorin", "DWARF", "WARRIOR", m));
        eldrin = entite(service.creerHeros(aria, "Eldrin", "ELF", "RANGER", m));
    }

    private ErreurMetier erreur(Runnable action) {
        return assertThrows(ErreurMetier.class, action::run);
    }

    @Test
    void equiper_une_arme_possedee_remplace_l_arme_portee_qui_reste_dans_l_inventaire() {
        service.ajouterALInventaire(aria, thorin.getId(), "dagger");
        Heros heros = entite(service.equiperArme(aria, thorin.getId(), "dagger"));
        assertEquals("dagger", heros.getArmeEquipee().orElseThrow().id());
        assertEquals(3, heros.getInventaire().size());
        assertEquals(1, heros.getInventaire().stream().filter(e -> e.id().equals("longsword")).count());
    }

    @Test
    void equiper_une_armure_change_la_classe_d_armure() {
        service.ajouterALInventaire(aria, thorin.getId(), "leather-armor");
        assertEquals(16, thorin.getClasseArmure());
        service.equiperArmure(aria, thorin.getId(), "leather-armor");

        assertEquals(12, thorin.getClasseArmure());
    }

    @Test
    void equiper_l_objet_deja_porte_ne_change_rien_et_n_est_pas_une_erreur() {
        Heros heros = entite(service.equiperArme(aria, thorin.getId(), "longsword"));
        assertEquals("longsword", heros.getArmeEquipee().orElseThrow().id());
        assertEquals(2, heros.getInventaire().size());
    }

    @Test
    void le_heros_doit_posseder_l_objet() {
        ErreurMetier e = erreur(() -> service.equiperArme(aria, thorin.getId(), "axe"));
        assertEquals("ITEM_NOT_IN_INVENTORY", e.getCode());
        assertEquals(CategorieErreur.CONFLIT, e.getCategorie());
        assertEquals("longsword", thorin.getArmeEquipee().orElseThrow().id());
    }

    @Test
    void la_classe_doit_pouvoir_utiliser_l_objet() {
        service.ajouterALInventaire(aria, thorin.getId(), "bow");
        ErreurMetier e = erreur(() -> service.equiperArme(aria, thorin.getId(), "bow"));
        assertEquals("EQUIPMENT_NOT_ALLOWED", e.getCode());
        assertEquals(CategorieErreur.REGLE_REFUSEE, e.getCategorie());

        service.ajouterALInventaire(aria, eldrin.getId(), "axe");
        assertEquals("EQUIPMENT_NOT_ALLOWED", erreur(() -> service.equiperArme(aria, eldrin.getId(), "axe")).getCode());
        service.ajouterALInventaire(aria, eldrin.getId(), "chain-mail");
        assertEquals("EQUIPMENT_NOT_ALLOWED",
                erreur(() -> service.equiperArmure(aria, eldrin.getId(), "chain-mail")).getCode());
    }

    @Test
    void le_rodeur_peut_utiliser_arc_dague_epee_longue_et_cuir() {
        for (String id : new String[]{"dagger", "longsword"}) {
            service.ajouterALInventaire(aria, eldrin.getId(), id);
            assertEquals(id, entite(service.equiperArme(aria, eldrin.getId(), id)).getArmeEquipee().orElseThrow().id());
        }
        assertEquals("bow", entite(service.equiperArme(aria, eldrin.getId(), "bow")).getArmeEquipee().orElseThrow().id());
        assertEquals("leather-armor",
                entite(service.equiperArmure(aria, eldrin.getId(), "leather-armor")).getArmureEquipee().orElseThrow().id());
    }

    @Test
    void le_guerrier_peut_utiliser_toutes_les_armes_sauf_l_arc() {
        for (String id : new String[]{"axe", "mace", "dagger", "staff"}) {
            service.ajouterALInventaire(aria, thorin.getId(), id);
            assertEquals(id, entite(service.equiperArme(aria, thorin.getId(), id)).getArmeEquipee().orElseThrow().id());
        }
    }

    @Test
    void une_arme_ne_se_porte_pas_comme_armure_ni_une_armure_comme_arme() {
        assertEquals("EQUIPMENT_NOT_ALLOWED", erreur(() -> service.equiperArmure(aria, thorin.getId(), "longsword")).getCode());
        assertEquals("EQUIPMENT_NOT_ALLOWED", erreur(() -> service.equiperArme(aria, thorin.getId(), "chain-mail")).getCode());
        service.ajouterALInventaire(aria, thorin.getId(), "healing-potion");
        assertEquals("EQUIPMENT_NOT_ALLOWED", erreur(() -> service.equiperArme(aria, thorin.getId(), "healing-potion")).getCode());
    }

    @Test
    void erreurs_de_heros_et_de_catalogue() {
        assertEquals("EQUIPMENT_NOT_FOUND", erreur(() -> service.equiperArme(aria, thorin.getId(), "excalibur")).getCode());
        assertEquals("FORBIDDEN", erreur(() -> service.equiperArme(bram, thorin.getId(), "longsword")).getCode());
        assertEquals("HERO_NOT_FOUND", erreur(() -> service.equiperArme(aria, UUID.randomUUID(), "longsword")).getCode());
    }
}
