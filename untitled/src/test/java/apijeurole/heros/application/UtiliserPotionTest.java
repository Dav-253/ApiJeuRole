package apijeurole.heros.application;

import apijeurole.commun.domain.CategorieErreur;
import apijeurole.commun.domain.ErreurMetier;
import apijeurole.commun.util.LanceurDes;
import apijeurole.heros.api.ItemUseResponse;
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

class UtiliserPotionTest {

    /** Dé truqué : chaque dé lancé vaut {@code valeurParDe}. 2d4 -> 2 x valeur. */
    private int valeurParDe = 2;
    private final LanceurDes de = (nombre, faces) -> nombre * valeurParDe;

    private HerosService service;
    private final UUID aria = UUID.randomUUID();
    private final UUID bram = UUID.randomUUID();
    private Heros thorin; // 15 PV

    @BeforeEach
    void preparer() {
        service = new HerosService(new InMemoryHerosRepository(), new InMemoryCatalogueEquipement(), de);
        Map<TypeCaracteristique, Integer> m = new EnumMap<>(TypeCaracteristique.class);
        m.put(TypeCaracteristique.FORCE, 15);
        m.put(TypeCaracteristique.DEXTERITE, 12);
        m.put(TypeCaracteristique.CONSTITUTION, 14);
        m.put(TypeCaracteristique.INTELLIGENCE, 8);
        m.put(TypeCaracteristique.SAGESSE, 10);
        m.put(TypeCaracteristique.CHARISME, 10);
        thorin = service.creerHeros(aria, "Thorin", "DWARF", "WARRIOR", m);
        service.ajouterALInventaire(aria, thorin.getId(), "healing-potion");
    }

    private ErreurMetier erreur(Runnable action) {
        return assertThrows(ErreurMetier.class, action::run);
    }

    @Test
    void la_potion_rend_2d4_plus_2_et_l_exemple_de_la_story_donne_6_soignes() {
        thorin.subirDegats(8); // 7 / 15
        valeurParDe = 2;       // 2d4 = 4, + 2 = 6
        ItemUseResponse r = ItemUseResponse.de(service.utiliserObjet(aria, thorin.getId(), "healing-potion"));
        assertEquals("healing-potion", r.equipmentId());
        assertEquals(6, r.healed());
        assertEquals(13, r.hitPoints().current());
        assertEquals(15, r.hitPoints().max());
    }

    @Test
    void le_soin_va_de_4_a_10() {
        thorin.subirDegats(14); // 1 / 15
        valeurParDe = 1;        // minimum : 2 + 2 = 4
        assertEquals(4, service.utiliserObjet(aria, thorin.getId(), "healing-potion").soigne());
        service.ajouterALInventaire(aria, thorin.getId(), "healing-potion");
        thorin.subirDegats(4); // 5 -> 1 PV
        valeurParDe = 4;        // maximum : 8 + 2 = 10
        assertEquals(10, service.utiliserObjet(aria, thorin.getId(), "healing-potion").soigne());
    }

    @Test
    void le_soin_ne_depasse_jamais_le_maximum_et_le_joueur_voit_ce_qui_a_vraiment_ete_recupere() {
        thorin.subirDegats(3); // 12 / 15
        valeurParDe = 4;       // 10 de soin, mais 3 seulement possibles
        ItemUseResponse r = ItemUseResponse.de(service.utiliserObjet(aria, thorin.getId(), "healing-potion"));
        assertEquals(3, r.healed());
        assertEquals(15, r.hitPoints().current());
    }

    @Test
    void la_potion_disparait_meme_si_une_partie_du_soin_est_perdue() {
        service.utiliserObjet(aria, thorin.getId(), "healing-potion"); // héros en pleine forme : 0 récupéré
        assertEquals(2, thorin.getInventaire().size());
        assertEquals(0, thorin.getInventaire().stream().filter(e -> e.id().equals("healing-potion")).count());
    }

    @Test
    void un_seul_exemplaire_est_consomme() {
        service.ajouterALInventaire(aria, thorin.getId(), "healing-potion");
        service.utiliserObjet(aria, thorin.getId(), "healing-potion");
        assertEquals(1, thorin.getInventaire().stream().filter(e -> e.id().equals("healing-potion")).count());
    }

    @Test
    void sans_potion_dans_l_inventaire_c_est_un_conflit() {
        service.utiliserObjet(aria, thorin.getId(), "healing-potion");
        ErreurMetier e = erreur(() -> service.utiliserObjet(aria, thorin.getId(), "healing-potion"));
        assertEquals("ITEM_NOT_IN_INVENTORY", e.getCode());
        assertEquals(CategorieErreur.CONFLIT, e.getCategorie());
    }

    @Test
    void une_arme_ou_une_armure_ne_s_utilise_pas() {
        ErreurMetier e = erreur(() -> service.utiliserObjet(aria, thorin.getId(), "longsword"));
        assertEquals("ITEM_NOT_USABLE", e.getCode());
        assertEquals(CategorieErreur.REGLE_REFUSEE, e.getCategorie());
        assertEquals("ITEM_NOT_USABLE", erreur(() -> service.utiliserObjet(aria, thorin.getId(), "chain-mail")).getCode());
        assertEquals(3, thorin.getInventaire().size());
    }

    @Test
    void un_heros_elimine_ne_peut_pas_boire_et_garde_sa_potion() {
        thorin.subirDegats(100);
        ErreurMetier e = erreur(() -> service.utiliserObjet(aria, thorin.getId(), "healing-potion"));
        assertEquals("HERO_OUT_OF_COMBAT", e.getCode());
        assertEquals(CategorieErreur.CONFLIT, e.getCategorie());
        assertEquals(0, thorin.getPvActuel());
        assertEquals(3, thorin.getInventaire().size());
    }

    @Test
    void un_heros_blesse_mais_debout_peut_boire_en_pleine_partie() {
        thorin.subirDegats(14); // 1 PV : encore debout
        valeurParDe = 2;
        assertEquals(6, service.utiliserObjet(aria, thorin.getId(), "healing-potion").soigne());
    }

    @Test
    void erreurs_de_heros_et_de_catalogue() {
        assertEquals("FORBIDDEN", erreur(() -> service.utiliserObjet(bram, thorin.getId(), "healing-potion")).getCode());
        assertEquals("HERO_NOT_FOUND", erreur(() -> service.utiliserObjet(aria, UUID.randomUUID(), "healing-potion")).getCode());
        assertEquals("EQUIPMENT_NOT_FOUND", erreur(() -> service.utiliserObjet(aria, thorin.getId(), "elixir")).getCode());
    }
}