package apijeurole.heros.application;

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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RetirerEquipementTest {
    private HerosService service;
    private final UUID aria = UUID.randomUUID();
    private final UUID bram = UUID.randomUUID();
    private Heros thorin;

    @BeforeEach
    void preparer() {
        service = new HerosService(new InMemoryHerosRepository(), new InMemoryCatalogueEquipement(), new DesAleatoires());
        Map<TypeCaracteristique, Integer> m = new EnumMap<>(TypeCaracteristique.class);
        for (TypeCaracteristique t : TypeCaracteristique.values()) {
            m.put(t, 14);
        }
        thorin = service.creerHeros(aria, "Thorin", "HUMAN", "WARRIOR", m);
    }

    @Test
    void l_arme_retiree_reste_dans_l_inventaire() {
        Heros heros = service.retirerArme(aria, thorin.getId());
        assertTrue(heros.getArmeEquipee().isEmpty());
        assertEquals(2, heros.getInventaire().size());
        assertNull(HeroSheetResponse.de(heros).weapon());
    }

    @Test
    void l_armure_retiree_reste_dans_l_inventaire_et_la_classe_d_armure_devient_10_plus_dexterite() {
        assertEquals(16, thorin.getClasseArmure());
        Heros heros = service.retirerArmure(aria, thorin.getId());
        assertTrue(heros.getArmureEquipee().isEmpty());
        assertEquals(2, heros.getInventaire().size());

        assertEquals(12, heros.getClasseArmure());
        assertNull(HeroSheetResponse.de(heros).armor());
    }

    @Test
    void retirer_ce_qui_n_est_pas_porte_ne_change_rien_et_n_est_pas_une_erreur() {
        service.retirerArme(aria, thorin.getId());
        Heros heros = service.retirerArme(aria, thorin.getId());
        assertTrue(heros.getArmeEquipee().isEmpty());
        service.retirerArmure(aria, thorin.getId());
        assertTrue(service.retirerArmure(aria, thorin.getId()).getArmureEquipee().isEmpty());
        assertEquals(2, heros.getInventaire().size());
    }

    @Test
    void on_peut_reequiper_l_objet_retire() {
        service.retirerArme(aria, thorin.getId());
        assertEquals("longsword",
                service.equiperArme(aria, thorin.getId(), "longsword").getArmeEquipee().orElseThrow().id());
    }

    @Test
    void erreurs_FORBIDDEN_et_HERO_NOT_FOUND() {
        assertEquals("FORBIDDEN",
                assertThrows(ErreurMetier.class, () -> service.retirerArme(bram, thorin.getId())).getCode());
        assertEquals("FORBIDDEN",
                assertThrows(ErreurMetier.class, () -> service.retirerArmure(bram, thorin.getId())).getCode());
        assertEquals("HERO_NOT_FOUND",
                assertThrows(ErreurMetier.class, () -> service.retirerArme(aria, UUID.randomUUID())).getCode());
        assertTrue(thorin.getArmeEquipee().isPresent());
    }
}
