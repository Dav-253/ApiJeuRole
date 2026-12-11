package apijeurole.heros.application;

import apijeurole.commun.domain.ErreurMetier;
import apijeurole.commun.infrastructure.DesAleatoires;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.infrastructure.InMemoryCatalogueEquipement;
import apijeurole.heros.infrastructure.InMemoryHerosRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AjouterInventaireTest {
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
        for (TypeCaracteristique t : TypeCaracteristique.values()) {
            m.put(t, 12);
        }
        thorin = entite(service.creerHeros(aria, "Thorin", "DWARF", "WARRIOR", m));
    }

    private static String code(Runnable action) {
        return assertThrows(ErreurMetier.class, action::run).getCode();
    }

    @Test
    void l_objet_est_ajoute_sans_etre_equipe() {
        Heros heros = entite(service.ajouterALInventaire(aria, thorin.getId(), "axe"));
        assertEquals(List.of("longsword", "chain-mail", "axe"), heros.getInventaire().stream().map(Equipement::id).toList());
        assertEquals("longsword", heros.getArmeEquipee().orElseThrow().id());
    }

    @Test
    void on_peut_ajouter_une_arme_une_armure_ou_une_potion() {
        service.ajouterALInventaire(aria, thorin.getId(), "dagger");
        service.ajouterALInventaire(aria, thorin.getId(), "leather-armor");
        service.ajouterALInventaire(aria, thorin.getId(), "healing-potion");
        assertEquals(5, thorin.getInventaire().size());
    }

    @Test
    void un_heros_peut_posseder_plusieurs_exemplaires_et_un_equipement_interdit_a_sa_classe() {
        service.ajouterALInventaire(aria, thorin.getId(), "healing-potion");
        service.ajouterALInventaire(aria, thorin.getId(), "healing-potion");
        service.ajouterALInventaire(aria, thorin.getId(), "bow");
        assertEquals(2, thorin.getInventaire().stream().filter(e -> e.id().equals("healing-potion")).count());
        assertEquals(5, thorin.getInventaire().size());
    }

    @Test
    void un_inventaire_de_10_objets_est_plein_et_l_equipement_porte_compte() {
        for (int i = 0; i < 8; i++) {
            service.ajouterALInventaire(aria, thorin.getId(), "healing-potion");
        }
        assertEquals(10, thorin.getInventaire().size());
        assertEquals("INVENTORY_FULL", code(() -> service.ajouterALInventaire(aria, thorin.getId(), "axe")));
        assertEquals(10, thorin.getInventaire().size());
    }

    @Test
    void un_equipement_absent_du_catalogue_donne_EQUIPMENT_NOT_FOUND() {
        assertEquals("EQUIPMENT_NOT_FOUND", code(() -> service.ajouterALInventaire(aria, thorin.getId(), "excalibur")));
    }

    @Test
    void le_heros_d_un_autre_joueur_donne_FORBIDDEN_et_un_heros_inconnu_HERO_NOT_FOUND() {
        assertEquals("FORBIDDEN", code(() -> service.ajouterALInventaire(bram, thorin.getId(), "axe")));
        assertEquals("HERO_NOT_FOUND", code(() -> service.ajouterALInventaire(aria, UUID.randomUUID(), "axe")));
        assertEquals(2, thorin.getInventaire().size());
    }
}
