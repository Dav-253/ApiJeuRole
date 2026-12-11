package apijeurole.heros.application;

import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.equipement.Arme;
import apijeurole.heros.domain.equipement.Armure;
import apijeurole.heros.domain.equipement.CategorieArmure;
import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.domain.equipement.PotionSoin;
import apijeurole.heros.domain.equipement.TypeEquipement;
import apijeurole.heros.infrastructure.InMemoryCatalogueEquipement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CatalogueEquipementTest {
    private final InMemoryCatalogueEquipement catalogueDomaine = new InMemoryCatalogueEquipement();
    private EquipementService service;

    @BeforeEach
    void preparer() {
        service = new EquipementService(new InMemoryCatalogueEquipement());
    }

    @Test
    void le_catalogue_contient_six_armes_deux_armures_et_la_potion() {
        List<EquipementVue> catalogue = service.consulterCatalogue();
        assertEquals(9, catalogue.size());
        assertEquals(6, catalogue.stream().filter(e -> e.type().equals(TypeEquipement.WEAPON.name())).count());
        assertEquals(2, catalogue.stream().filter(e -> e.type().equals(TypeEquipement.ARMOR.name())).count());
        assertEquals(1, catalogue.stream().filter(e -> e.type().equals(TypeEquipement.POTION.name())).count());
    }

    @Test
    void les_poings_ne_font_pas_partie_du_catalogue() {
        assertEquals(0, service.consulterCatalogue().stream()
                .filter(e -> e.id().contains("fist") || e.nom().toLowerCase().contains("poing")).count());
    }

    @Test
    void une_arme_indique_son_de_de_degats_et_sa_caracteristique() {
        Arme dague = (Arme) trouver("dagger");
        assertEquals("Dague", dague.nom());
        assertEquals("1d4", dague.degats().toString());
        assertEquals(TypeCaracteristique.DEXTERITE, dague.caracteristique());
        Arme hache = (Arme) trouver("axe");
        assertEquals("1d10", hache.degats().toString());
        assertEquals(TypeCaracteristique.FORCE, hache.caracteristique());
    }

    @Test
    void une_armure_indique_sa_categorie_et_sa_classe_d_armure() {
        Armure cuir = (Armure) trouver("leather-armor");
        assertEquals(CategorieArmure.LIGHT, cuir.categorie());
        assertEquals(11, cuir.classeArmureBase());
        assertEquals(TypeCaracteristique.DEXTERITE, cuir.caracteristiqueAjoutee());
        assertEquals(13, cuir.classeArmure(2));

        Armure mailles = (Armure) trouver("chain-mail");
        assertEquals(CategorieArmure.HEAVY, mailles.categorie());
        assertEquals(16, mailles.classeArmureBase());
        assertNull(mailles.caracteristiqueAjoutee());
        assertEquals(16, mailles.classeArmure(2));
    }

    @Test
    void la_potion_de_soin_rend_2d4_plus_2() {
        PotionSoin potion = (PotionSoin) trouver("healing-potion");
        assertEquals("2d4 + 2", potion.soin());
        assertEquals(4, potion.lancerSoin((n, f) -> n));
        assertEquals(10, potion.lancerSoin((n, f) -> n * f));
    }

    @Test
    void les_neuf_identifiants_du_catalogue() {
        assertEquals(List.of("longsword", "axe", "mace", "dagger", "bow", "staff",
                        "leather-armor", "chain-mail", "healing-potion"),
                service.consulterCatalogue().stream().map(EquipementVue::id).toList());
    }

    private Equipement trouver(String id) {
        return catalogueDomaine.tous().stream().filter(e -> e.id().equals(id)).findFirst().orElseThrow();
    }
}
