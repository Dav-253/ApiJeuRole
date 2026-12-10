package apijeurole.combat.application;

import apijeurole.combat.api.AttackResponse;
import apijeurole.commun.domain.CategorieErreur;
import apijeurole.commun.domain.ErreurMetier;
import apijeurole.commun.util.LanceurDes;
import apijeurole.heros.application.HerosService;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.infrastructure.InMemoryCatalogueEquipement;
import apijeurole.heros.infrastructure.InMemoryHerosRepository;
import apijeurole.partie.domain.MembreGroupe;
import apijeurole.partie.domain.Partie;
import apijeurole.partie.infrastructure.InMemoryPartieRepository;
import apijeurole.partie.infrastructure.PartiePersistenceMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttaquerServiceTest {

    /** Dé truqué : renvoie les résultats donnés dans l'ordre et note les (nombre, faces) demandés. */
    static class DeTruque implements LanceurDes {
        final Deque<Integer> resultats = new ArrayDeque<>();
        final List<String> demandes = new ArrayList<>();

        void prevoir(int... valeurs) {
            for (int v : valeurs) {
                resultats.add(v);
            }
        }

        @Override
        public int lancer(int nbDes, int nbFaces) {
            demandes.add(nbDes + "d" + nbFaces);
            return resultats.removeFirst();
        }
    }

    private final DeTruque de = new DeTruque();
    private final InMemoryHerosRepository herosRepository = new InMemoryHerosRepository();
    private final InMemoryPartieRepository parties = new InMemoryPartieRepository(new PartiePersistenceMapper());
    private final InMemoryCatalogueEquipement catalogue = new InMemoryCatalogueEquipement();
    private HerosService herosService;
    private AttaquerService service;
    private final UUID aria = UUID.randomUUID();
    private final UUID bram = UUID.randomUUID();
    private final UUID cora = UUID.randomUUID();
    private Heros thorin; // Nain Guerrier, Force 16 (+3), 15 PV, mailles (CA 16)
    private Heros eldrin; // Elfe Rôdeur : 10 PV, cuir, Dextérité 16 (+3) -> CA 14
    private Partie partie;

    private static Map<TypeCaracteristique, Integer> scores(int fo, int de, int co) {
        Map<TypeCaracteristique, Integer> m = new EnumMap<>(TypeCaracteristique.class);
        m.put(TypeCaracteristique.FORCE, fo);
        m.put(TypeCaracteristique.DEXTERITE, de);
        m.put(TypeCaracteristique.CONSTITUTION, co);
        m.put(TypeCaracteristique.INTELLIGENCE, 10);
        m.put(TypeCaracteristique.SAGESSE, 10);
        m.put(TypeCaracteristique.CHARISME, 10);
        return m;
    }

    @BeforeEach
    void preparer() {
        herosService = new HerosService(herosRepository, catalogue);
        service = new AttaquerService(herosRepository, parties, catalogue, de);
        thorin = herosService.creerHeros(aria, "Thorin", "DWARF", "WARRIOR", scores(15, 12, 14));
        // Elfe : +2 Dextérité => 14 + 2 = 16 (+3) ; Constitution 10 (+0) => 10 PV de Rôdeur
        eldrin = herosService.creerHeros(bram, "Eldrin", "ELF", "RANGER", scores(10, 14, 10));
        partie = new Partie(UUID.randomUUID(), UUID.randomUUID(),
                List.of(new MembreGroupe(aria, thorin.getId()), new MembreGroupe(bram, eldrin.getId())));
        parties.save(partie);
    }

    private ErreurMetier erreur(Runnable action) {
        return assertThrows(ErreurMetier.class, action::run);
    }

    private AttaqueVue attaquer() {
        return service.attaquer(aria, thorin.getId(), eldrin.getId());
    }

    @Test
    void l_exemple_de_la_story_14_plus_3_plus_2_fait_19_contre_14_et_inflige_5_plus_3() {
        eldrin.subirDegats(4); // il ne lui reste que 6 points de vie
        de.prevoir(14, 5);
        AttaqueVue vue = attaquer();
        assertEquals(14, vue.jet());
        assertEquals(19, vue.totalAttaque());
        assertEquals(14, vue.classeArmureCible());
        assertEquals("HIT", vue.issue().name());
        assertEquals(8, vue.degats());
        assertEquals(0, vue.pvActuelsCible());
        assertEquals(10, vue.pvMaxCible());
        assertTrue(vue.cibleEliminee());
        assertEquals(300, vue.experienceGagnee());
        assertEquals("healing-potion", vue.objetGagne().id());
        assertTrue(vue.partieTerminee());
        assertEquals(List.of("1d20", "1d8"), de.demandes);
    }

    @Test
    void une_attaque_qui_ne_tue_pas_ne_donne_ni_experience_ni_objet_et_la_partie_continue() {
        de.prevoir(14, 2);
        AttaqueVue vue = attaquer();
        assertEquals(5, vue.degats());
        assertEquals(5, vue.pvActuelsCible());
        assertFalse(vue.cibleEliminee());
        assertEquals(0, vue.experienceGagnee());
        assertNull(vue.objetGagne());
        assertFalse(vue.partieTerminee());
        AttackResponse json = AttackResponse.de(vue);
        assertEquals("IN_PROGRESS", json.gameState());
        assertNull(json.itemGained());
        assertEquals("HIT", json.outcome());
    }

    @Test
    void un_total_inferieur_a_la_classe_d_armure_rate_sans_degats_mais_n_est_pas_une_erreur() {
        de.prevoir(8); // 8 + 3 + 2 = 13 < 14
        AttaqueVue vue = attaquer();
        assertEquals("MISS", vue.issue().name());
        assertEquals(0, vue.degats());
        assertEquals(10, eldrin.getPvActuel());
        assertEquals(List.of("1d20"), de.demandes); // aucun dé de dégâts
    }

    @Test
    void un_total_egal_a_la_classe_d_armure_touche() {
        de.prevoir(9, 1); // 9 + 3 + 2 = 14 = CA
        assertEquals("HIT", attaquer().issue().name());
    }

    @Test
    void un_1_au_de_rate_toujours_meme_avec_de_gros_bonus() {
        eldrin.subirDegats(0);
        de.prevoir(1);
        AttaqueVue vue = attaquer();
        assertEquals("CRITICAL_MISS", vue.issue().name());
        assertEquals(0, vue.degats());
        assertEquals(10, eldrin.getPvActuel());
    }

    @Test
    void un_20_au_de_touche_toujours_et_double_le_nombre_de_des_pas_le_bonus() {
        eldrin.recupererTousSesPv();
        de.prevoir(20, 9); // 2d8 = 9 ; + 3 = 12 > 10 PV
        AttaqueVue vue = attaquer();
        assertEquals("CRITICAL_HIT", vue.issue().name());
        assertEquals(12, vue.degats());
        assertEquals(List.of("1d20", "2d8"), de.demandes);
        assertEquals(0, vue.pvActuelsCible()); // jamais sous 0
    }

    @Test
    void un_20_touche_meme_si_le_total_est_sous_la_classe_d_armure() {
        // Thorin attaque avec une dague : 20 touche sans condition
        herosService.ajouterALInventaire(aria, thorin.getId(), "dagger");
        herosService.equiperArme(aria, thorin.getId(), "dagger");
        de.prevoir(20, 2);
        assertEquals("CRITICAL_HIT", attaquer().issue().name());
    }

    @Test
    void sans_arme_le_heros_se_bat_avec_ses_poings_1d4_plus_force() {
        herosService.retirerArme(aria, thorin.getId());
        de.prevoir(14, 3);
        AttaqueVue vue = attaquer();
        assertEquals(6, vue.degats()); // 3 + 3
        assertEquals(List.of("1d20", "1d4"), de.demandes);
    }

    @Test
    void une_arme_de_dexterite_utilise_le_modificateur_de_dexterite() {
        // Eldrin (arc, Dextérité 16 => +3) attaque Thorin (CA 16) : 13 + 3 + 2 = 18 >= 16
        de.prevoir(13, 4);
        AttaqueVue vue = service.attaquer(bram, eldrin.getId(), thorin.getId());
        assertEquals(18, vue.totalAttaque());
        assertEquals(16, vue.classeArmureCible());
        assertEquals(7, vue.degats()); // 1d8 = 4 + 3
        assertEquals(8, thorin.getPvActuel());
    }

    @Test
    void les_degats_negatifs_ne_soignent_pas_la_cible() {
        Heros faible = herosService.creerHeros(aria, "Faible", "HUMAN", "WARRIOR", scores(3, 10, 10)); // Force 4 : -3
        herosService.retirerArme(aria, faible.getId());
        Heros adverse = herosService.creerHeros(cora, "Cible", "HUMAN", "WARRIOR", scores(10, 10, 10));
        parties.save(new Partie(UUID.randomUUID(), UUID.randomUUID(),
                List.of(new MembreGroupe(aria, faible.getId()), new MembreGroupe(cora, adverse.getId()))));
        adverse.subirDegats(3);
        int avant = adverse.getPvActuel();
        de.prevoir(19, 1); // poings 1d4 = 1, moins 3 => 0
        AttaqueVue vue = service.attaquer(aria, faible.getId(), adverse.getId());
        assertEquals(0, vue.degats());
        assertEquals(avant, adverse.getPvActuel());
    }

    @Test
    void l_elimination_donne_300_xp_la_montee_de_niveau_et_la_potion_dans_l_inventaire() {
        eldrin.subirDegats(9);
        de.prevoir(15, 8);
        attaquer();
        assertEquals(300, thorin.getExperience());
        assertEquals(2, thorin.getNiveauActuel());
        assertEquals(24, thorin.getPvMax());
        assertEquals(3, thorin.getInventaire().size());
        assertEquals("healing-potion", thorin.getInventaire().get(2).id());
    }

    @Test
    void la_potion_est_perdue_quand_l_inventaire_est_plein() {
        for (int i = 0; i < 8; i++) {
            herosService.ajouterALInventaire(aria, thorin.getId(), "axe");
        }
        eldrin.subirDegats(9);
        de.prevoir(15, 8);
        AttaqueVue vue = attaquer();
        assertTrue(vue.cibleEliminee());
        assertEquals(300, vue.experienceGagnee());
        assertNull(vue.objetGagne());
        assertEquals(10, thorin.getInventaire().size());
        assertNull(AttackResponse.de(vue).itemGained());
    }

    @Test
    void la_partie_se_termine_quand_un_seul_heros_reste_debout_et_tous_recuperent_leurs_pv() {
        thorin.subirDegats(5);
        eldrin.subirDegats(9);
        de.prevoir(15, 8);
        AttaqueVue vue = attaquer();
        assertTrue(vue.partieTerminee());
        assertEquals(0, vue.pvActuelsCible()); // la réponse montre l'état juste après le coup
        Partie relue = parties.fetchById(partie.getId());
        assertTrue(relue.estTerminee());
        assertEquals(thorin.getId(), relue.getGagnantHerosId().orElseThrow());
        assertEquals(eldrin.getPvMax(), eldrin.getPvActuel());
        assertEquals(thorin.getPvMax(), thorin.getPvActuel());
        assertEquals(2, thorin.getNiveauActuel());
        assertEquals("FINISHED", AttackResponse.de(vue).gameState());
    }

    @Test
    void a_trois_la_partie_continue_apres_une_elimination() {
        Heros gimli = herosService.creerHeros(cora, "Gimli", "DWARF", "WARRIOR", scores(10, 10, 10));
        Partie trois = new Partie(UUID.randomUUID(), UUID.randomUUID(), List.of(
                new MembreGroupe(aria, thorin.getId()), new MembreGroupe(bram, eldrin.getId()),
                new MembreGroupe(cora, gimli.getId())));
        // Une partie par héros à la fois : on remplace la partie à deux par celle à trois.
        parties.save(new Partie(partie.getId(), partie.getLobbyId(), partie.getGroupe(),
                apijeurole.partie.domain.EtatPartie.TERMINEE, thorin.getId()));
        parties.save(trois);
        eldrin.subirDegats(9);
        de.prevoir(15, 8);
        AttaqueVue vue = attaquer();
        assertTrue(vue.cibleEliminee());
        assertFalse(vue.partieTerminee());
        assertEquals(0, eldrin.getPvActuel()); // reste éliminé jusqu'à la fin de la partie
        // Eldrin éliminé ne peut plus attaquer
        assertEquals("HERO_OUT_OF_COMBAT",
                erreur(() -> service.attaquer(bram, eldrin.getId(), thorin.getId())).getCode());
    }

    @Test
    void dans_une_partie_terminee_plus_aucune_attaque_n_est_possible() {
        partie.terminer(thorin.getId());
        parties.save(partie);
        assertEquals("HERO_NOT_IN_GAME", erreur(this::attaquer).getCode());
    }

    @Test
    void il_n_y_a_pas_de_tour_un_heros_peut_attaquer_plusieurs_fois_de_suite() {
        de.prevoir(14, 1, 14, 1); // deux coups de 1 + 3 = 4 dégâts
        attaquer();
        attaquer();
        assertEquals(2, eldrin.getPvActuel());
    }

    @Test
    void erreurs_de_validation() {
        // attaquant inexistant, attaquant d'un autre joueur, cible inexistante
        assertEquals("HERO_NOT_FOUND", erreur(() -> service.attaquer(aria, UUID.randomUUID(), eldrin.getId())).getCode());
        ErreurMetier interdit = erreur(() -> service.attaquer(bram, thorin.getId(), eldrin.getId()));
        assertEquals("FORBIDDEN", interdit.getCode());
        assertEquals(CategorieErreur.INTERDIT, interdit.getCategorie());
        ErreurMetier cible = erreur(() -> service.attaquer(aria, thorin.getId(), UUID.randomUUID()));
        assertEquals("TARGET_NOT_FOUND", cible.getCode());
        assertEquals(CategorieErreur.INTROUVABLE, cible.getCategorie());
        ErreurMetier soi = erreur(() -> service.attaquer(aria, thorin.getId(), thorin.getId()));
        assertEquals("INVALID_TARGET", soi.getCode());
        assertEquals(CategorieErreur.REGLE_REFUSEE, soi.getCategorie());
    }

    @Test
    void un_heros_hors_partie_ne_peut_ni_attaquer_ni_etre_attaque() {
        Heros libre = herosService.creerHeros(cora, "Libre", "HUMAN", "WARRIOR", scores(10, 10, 10));
        ErreurMetier sansPartie = erreur(() -> service.attaquer(cora, libre.getId(), thorin.getId()));
        assertEquals("HERO_NOT_IN_GAME", sansPartie.getCode());
        assertEquals(CategorieErreur.CONFLIT, sansPartie.getCategorie());
        assertEquals("TARGET_NOT_IN_SAME_GAME", erreur(() -> attaquerLibre(libre)).getCode());
    }

    private AttaqueVue attaquerLibre(Heros libre) {
        return service.attaquer(aria, thorin.getId(), libre.getId());
    }

    @Test
    void un_attaquant_ou_une_cible_a_0_point_de_vie_donne_un_conflit() {
        eldrin.subirDegats(100);
        assertEquals("TARGET_OUT_OF_COMBAT", erreur(this::attaquer).getCode());
        assertEquals("HERO_OUT_OF_COMBAT",
                erreur(() -> service.attaquer(bram, eldrin.getId(), thorin.getId())).getCode());
    }

    @Test
    void les_poings_et_le_bonus_de_maitrise_restent_a_2_aux_hauts_niveaux() {
        thorin.gagnerExperience(6500); // niveau 5
        de.prevoir(9, 1); // 9 + 3 + 2 = 14 : le niveau n'ajoute rien
        AttaqueVue vue = attaquer();
        assertEquals(14, vue.totalAttaque());
    }
}