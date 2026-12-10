package apijeurole.heros.domain;

import apijeurole.commun.infrastructure.DesAleatoires;
import apijeurole.heros.application.HerosService;
import apijeurole.heros.application.HerosVue;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.infrastructure.InMemoryCatalogueEquipement;
import apijeurole.heros.infrastructure.InMemoryHerosRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExperienceNiveauxTest {
    private InMemoryHerosRepository repository;
    private HerosService service;
    private final UUID joueur = UUID.randomUUID();

    private Heros entite(HerosVue vue) {
        return repository.trouverParId(vue.id()).orElseThrow();
    }

    @BeforeEach
    void preparer() {
        repository = new InMemoryHerosRepository();
        service = new HerosService(repository, new InMemoryCatalogueEquipement(), new DesAleatoires());
    }

    private Heros thorin() {
        Map<TypeCaracteristique, Integer> m = new EnumMap<>(TypeCaracteristique.class);
        m.put(TypeCaracteristique.FORCE, 15);
        m.put(TypeCaracteristique.DEXTERITE, 12);
        m.put(TypeCaracteristique.CONSTITUTION, 14);
        m.put(TypeCaracteristique.INTELLIGENCE, 8);
        m.put(TypeCaracteristique.SAGESSE, 10);
        m.put(TypeCaracteristique.CHARISME, 10);
        return entite(service.creerHeros(joueur, "Thorin", "DWARF", "WARRIOR", m));
    }

    private Heros heros(String nom, String espece, String classe, int constitution) {
        Map<TypeCaracteristique, Integer> m = new EnumMap<>(TypeCaracteristique.class);
        for (TypeCaracteristique t : TypeCaracteristique.values()) {
            m.put(t, 10);
        }
        m.put(TypeCaracteristique.CONSTITUTION, constitution);
        return entite(service.creerHeros(joueur, nom, espece, classe, m));
    }

    @Test
    void une_premiere_elimination_fait_passer_au_niveau_2_avec_24_pv() {
        Heros thorin = thorin();
        assertEquals(1, thorin.gagnerExperience(Heros.EXPERIENCE_PAR_ELIMINATION));
        assertEquals(2, thorin.getNiveauActuel());
        assertEquals(300, thorin.getExperience());
        assertEquals(24, thorin.getPvMax());
        assertEquals(24, thorin.getPvActuel());
    }

    @Test
    void les_seuils_sont_300_900_2700_et_6500() {
        Heros h = thorin();
        h.gagnerExperience(299);
        assertEquals(1, h.getNiveauActuel());
        h.gagnerExperience(1);
        assertEquals(2, h.getNiveauActuel());
        h.gagnerExperience(599);
        assertEquals(2, h.getNiveauActuel());
        h.gagnerExperience(1);
        assertEquals(3, h.getNiveauActuel());
        h.gagnerExperience(1800);
        assertEquals(4, h.getNiveauActuel());
        h.gagnerExperience(3800);
        assertEquals(5, h.getNiveauActuel());
    }

    @Test
    void le_niveau_5_est_le_maximum_et_l_experience_continue_de_s_accumuler() {
        Heros h = thorin();
        h.gagnerExperience(6500);
        assertEquals(5, h.getNiveauActuel());
        int pvMax = h.getPvMax();
        h.gagnerExperience(300);
        assertEquals(5, h.getNiveauActuel());
        assertEquals(6800, h.getExperience());
        assertEquals(pvMax, h.getPvMax());
    }

    @Test
    void plusieurs_niveaux_d_un_coup_donnent_les_pv_de_chaque_niveau() {
        Heros h = thorin();
        assertEquals(2, h.gagnerExperience(900));
        assertEquals(3, h.getNiveauActuel());
        assertEquals(15 + 9 * 2, h.getPvMax());
    }

    @Test
    void les_pv_actuels_augmentent_du_meme_montant_en_pleine_partie() {
        Heros h = thorin();
        h.subirDegats(10);
        h.gagnerExperience(300);
        assertEquals(24, h.getPvMax());
        assertEquals(14, h.getPvActuel());
    }

    @Test
    void le_gain_de_pv_a_un_minimum_de_1() {
        Heros h = heros("Faible", "ELF", "RANGER", 3);
        int avant = h.getPvMax();
        h.gagnerExperience(300);
        assertEquals(avant + 1, h.getPvMax());

        Heros g = heros("Solide", "HUMAN", "WARRIOR", 15);
        int avantG = g.getPvMax();
        g.gagnerExperience(300);
        assertEquals(avantG + 9, g.getPvMax());
    }

    @Test
    void l_experience_est_conservee_et_ne_diminue_jamais() {
        Heros h = thorin();
        h.gagnerExperience(300);
        h.subirDegats(100);
        h.recupererTousSesPv();
        assertEquals(300, h.getExperience());
        assertEquals(2, h.getNiveauActuel());
        assertEquals(h.getPvMax(), h.getPvActuel());
    }
}
