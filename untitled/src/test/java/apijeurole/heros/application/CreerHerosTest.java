package apijeurole.heros.application;

import apijeurole.commun.domain.ErreurMetier;
import apijeurole.heros.api.HeroSheetResponse;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreerHerosTest {

    private InMemoryHerosRepository repository;
    private HerosService service;
    private final UUID joueur = UUID.randomUUID();

    @BeforeEach
    void preparer() {
        repository = new InMemoryHerosRepository();
        service = new HerosService(repository, new InMemoryCatalogueEquipement());
    }

    private static Map<TypeCaracteristique, Integer> scores(int fo, int de, int co, int in, int sa, int ch) {
        Map<TypeCaracteristique, Integer> m = new EnumMap<>(TypeCaracteristique.class);
        m.put(TypeCaracteristique.FORCE, fo);
        m.put(TypeCaracteristique.DEXTERITE, de);
        m.put(TypeCaracteristique.CONSTITUTION, co);
        m.put(TypeCaracteristique.INTELLIGENCE, in);
        m.put(TypeCaracteristique.SAGESSE, sa);
        m.put(TypeCaracteristique.CHARISME, ch);
        return m;
    }

    private Heros thorin() {
        return service.creerHeros(joueur, "Thorin", "DWARF", "WARRIOR", scores(15, 12, 14, 8, 10, 10));
    }

    private static String code(Runnable action) {
        return assertThrows(ErreurMetier.class, action::run).getCode();
    }

    @Test
    void thorin_le_nain_guerrier_correspond_a_l_exemple_de_la_story() {
        HeroSheetResponse fiche = HeroSheetResponse.de(thorin());
        assertEquals("Thorin", fiche.name());
        assertEquals("DWARF", fiche.species());
        assertEquals("WARRIOR", fiche.heroClass());
        assertEquals(joueur.toString(), fiche.playerId());
        assertEquals(1, fiche.level());
        assertEquals(0, fiche.experience());
        assertEquals(16, fiche.abilities().strength().score());
        assertEquals(3, fiche.abilities().strength().modifier());
        assertEquals(12, fiche.abilities().dexterity().score());
        assertEquals(1, fiche.abilities().dexterity().modifier());
        assertEquals(16, fiche.abilities().constitution().score());
        assertEquals(-1, fiche.abilities().intelligence().modifier());
        assertEquals(0, fiche.abilities().wisdom().modifier());
        assertEquals(15, fiche.hitPoints().current());
        assertEquals(15, fiche.hitPoints().max());
    }

    @Test
    void l_equipement_de_depart_du_guerrier_est_equipe_et_range_dans_l_inventaire() {
        HeroSheetResponse fiche = HeroSheetResponse.de(thorin());
        assertEquals("longsword", fiche.weapon().id());
        assertEquals("Épée longue", fiche.weapon().name());
        assertEquals("chain-mail", fiche.armor().id());
        assertEquals(List.of("longsword", "chain-mail"), fiche.inventory().stream().map(r -> r.id()).toList());
    }

    @Test
    void l_equipement_de_depart_du_rodeur_est_un_arc_et_une_armure_de_cuir() {
        Heros rodeur = service.creerHeros(joueur, "Jean Pierre", "HUMAN", "RANGER", scores(10, 14, 12, 10, 10, 10));
        assertEquals("bow", rodeur.getArmeEquipee().orElseThrow().id());
        assertEquals("leather-armor", rodeur.getArmureEquipee().orElseThrow().id());
        assertEquals(2, rodeur.getInventaire().size());
        // Rôdeur : 10 de base + modificateur de Constitution (12 + 1 d'humain = 13 -> +1)
        assertEquals(11, rodeur.getPvMax());
        // Cuir : 11 + modificateur de Dextérité (14 + 1 = 15 -> +2)
        assertEquals(13, rodeur.getClasseArmure());
    }

    @Test
    void les_mailles_donnent_16_sans_modificateur_de_dexterite() {
        assertEquals(16, thorin().getClasseArmure());
    }

    @Test
    void les_noms_valides_sont_acceptes_y_compris_accentues_et_avec_espace() {
        for (String nom : List.of("Jean Pierre", "Éowyn", "Al", "Ab")) {
            assertEquals(nom, service.creerHeros(joueur, nom, "HUMAN", "WARRIOR", scores(10, 10, 10, 10, 10, 10)).getNom());
        }
    }

    @Test
    void les_noms_invalides_donnent_INVALID_HERO_NAME_et_ne_creent_rien() {
        for (String nom : List.of("Mage123", "Thorin!", " Thorin", "Thorin ", "A", "Jean  Pierre", "",
                "A".repeat(31))) {
            assertEquals("INVALID_HERO_NAME",
                    code(() -> service.creerHeros(joueur, nom, "HUMAN", "WARRIOR", scores(10, 10, 10, 10, 10, 10))),
                    nom);
        }
        assertEquals(0, repository.trouverParProprietaire(joueur).size());
    }

    @Test
    void un_nom_de_30_caracteres_est_accepte() {
        service.creerHeros(joueur, "A".repeat(30), "HUMAN", "WARRIOR", scores(10, 10, 10, 10, 10, 10));
    }

    @Test
    void le_nom_est_unique_dans_tout_le_jeu_sans_tenir_compte_des_majuscules() {
        thorin();
        UUID autreJoueur = UUID.randomUUID();
        assertEquals("HERO_NAME_TAKEN", code(() ->
                service.creerHeros(autreJoueur, "thorin", "ORC", "WARRIOR", scores(10, 10, 10, 10, 10, 10))));
        assertEquals(0, repository.trouverParProprietaire(autreJoueur).size());
    }

    @Test
    void une_caracteristique_hors_de_3_a_18_donne_INVALID_ABILITY_SCORE() {
        assertEquals("INVALID_ABILITY_SCORE", code(() ->
                service.creerHeros(joueur, "Aria", "HUMAN", "WARRIOR", scores(19, 10, 10, 10, 10, 10))));
        assertEquals("INVALID_ABILITY_SCORE", code(() ->
                service.creerHeros(joueur, "Aria", "HUMAN", "WARRIOR", scores(10, 2, 10, 10, 10, 10))));
        assertFalse(repository.nomExiste(new apijeurole.heros.domain.autre.Nom("Aria")));
    }

    @Test
    void les_bornes_3_et_18_sont_acceptees_et_le_total_n_est_pas_limite() {
        Heros h = service.creerHeros(joueur, "Gimli", "HUMAN", "WARRIOR", scores(18, 18, 18, 18, 18, 18));
        assertEquals(19, h.getCaracteristiques(TypeCaracteristique.FORCE));
        service.creerHeros(joueur, "Frodon", "HUMAN", "WARRIOR", scores(3, 3, 3, 3, 3, 3));
    }

    @Test
    void une_caracteristique_ne_depasse_jamais_20() {
        Heros h = service.creerHeros(joueur, "Gror", "ORC", "WARRIOR", scores(18, 10, 18, 10, 10, 10));
        assertEquals(20, h.getCaracteristiques(TypeCaracteristique.FORCE));
        Heros h2 = service.creerHeros(joueur, "Hamm", "DWARF", "WARRIOR", scores(18, 10, 18, 10, 10, 10));
        assertEquals(20, h2.getCaracteristiques(TypeCaracteristique.CONSTITUTION));
    }

    @Test
    void la_penalite_de_l_orc_peut_descendre_l_intelligence_a_2() {
        Heros orc = service.creerHeros(joueur, "Urk", "ORC", "WARRIOR", scores(10, 10, 10, 3, 10, 10));
        assertEquals(2, orc.getCaracteristiques(TypeCaracteristique.INTELLIGENCE));
        assertEquals(-4, orc.getModificateur(TypeCaracteristique.INTELLIGENCE));
    }

    @Test
    void les_modificateurs_arrondissent_vers_le_bas() {
        Heros h = service.creerHeros(joueur, "Nora", "HUMAN", "WARRIOR", scores(15, 8, 3, 10, 10, 10));
        // Humain : +1 partout -> 16, 9, 4, 11, 11, 11
        assertEquals(3, h.getModificateur(TypeCaracteristique.FORCE));          // 16 -> +3
        assertEquals(-1, h.getModificateur(TypeCaracteristique.DEXTERITE));     // 9 -> -1
        assertEquals(-3, h.getModificateur(TypeCaracteristique.CONSTITUTION));  // 4 -> -3
        assertEquals(0, h.getModificateur(TypeCaracteristique.INTELLIGENCE));   // 11 -> 0
        Heros orc = service.creerHeros(joueur, "Urka", "ORC", "WARRIOR", scores(10, 10, 10, 3, 10, 10));
        assertEquals(-4, orc.getModificateur(TypeCaracteristique.INTELLIGENCE)); // 2 -> -4
    }

    @Test
    void les_pv_maximum_ne_descendent_jamais_sous_1() {
        // Rôdeur : 10 de base ; avec 3 en Constitution + 0 d'espèce (elfe : aucun bonus de Constitution) -> mod -4 -> 6
        Heros elfe = service.creerHeros(joueur, "Faible", "ELF", "RANGER", scores(10, 10, 3, 10, 10, 10));
        assertEquals(6, elfe.getPvMax());
        assertEquals(elfe.getPvMax(), elfe.getPvActuel());
    }

    @Test
    void le_modificateur_de_constitution_est_calcule_apres_le_bonus_d_espece() {
        // Nain : 14 + 2 = 16 -> +3 ; PV = 12 + 3 = 15 (et non 12 + 2 = 14 avec 14 -> +2)
        assertEquals(15, thorin().getPvMax());
    }

    @Test
    void espece_ou_classe_inconnue_donne_INVALID_REQUEST() {
        assertEquals("INVALID_REQUEST", code(() ->
                service.creerHeros(joueur, "Aria", "HOBBIT", "WARRIOR", scores(10, 10, 10, 10, 10, 10))));
        assertEquals("INVALID_REQUEST", code(() ->
                service.creerHeros(joueur, "Aria", "HUMAN", "MAGE", scores(10, 10, 10, 10, 10, 10))));
    }

    @Test
    void une_caracteristique_absente_donne_INVALID_REQUEST() {
        Map<TypeCaracteristique, Integer> incomplet = scores(10, 10, 10, 10, 10, 10);
        incomplet.remove(TypeCaracteristique.SAGESSE);
        assertEquals("INVALID_REQUEST", code(() -> service.creerHeros(joueur, "Aria", "HUMAN", "WARRIOR", incomplet)));
    }

    @Test
    void un_joueur_peut_creer_autant_de_heros_qu_il_veut() {
        for (int i = 0; i < 6; i++) {
            service.creerHeros(joueur, "Heros ".concat("x".repeat(i + 1)), "HUMAN", "WARRIOR",
                    scores(10, 10, 10, 10, 10, 10));
        }
        assertEquals(6, repository.trouverParProprietaire(joueur).size());
    }
}