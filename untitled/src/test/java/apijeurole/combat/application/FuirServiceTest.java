package apijeurole.combat.application;

import apijeurole.commun.domain.CategorieErreur;
import apijeurole.commun.domain.ErreurMetier;
import apijeurole.heros.domain.Heros;
import apijeurole.partie.domain.Partie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static apijeurole.combat.application.PartieDeTest.erreur;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FuirServiceTest {

    private final PartieDeTest contexte = new PartieDeTest();
    private final UUID aria = UUID.randomUUID();
    private final UUID bram = UUID.randomUUID();
    private final UUID cora = UUID.randomUUID();
    private FuirService service;
    private AttaquerService attaquerService;
    private Heros thorin;
    private Heros eldrin;
    private Heros brenna;
    private Partie partie;

    @BeforeEach
    void preparer() {
        service = new FuirService(contexte.herosRepository, contexte.parties);
        attaquerService = new AttaquerService(contexte.herosRepository, contexte.parties, contexte.catalogue, contexte.de);
        thorin = contexte.creerHeros(aria, "Thorin", "DWARF", "WARRIOR");
        eldrin = contexte.creerHeros(bram, "Eldrin", "ELF", "RANGER");
        brenna = contexte.creerHeros(cora, "Brenna", "HUMAN", "WARRIOR");
        partie = contexte.lancerPartie(thorin, eldrin, brenna);
    }

    private void verifier(ErreurMetier erreur, String code, CategorieErreur categorie) {
        assertEquals(code, erreur.getCode());
        assertEquals(categorie, erreur.getCategorie());
    }

    @Test
    void fuir_dans_une_partie_a_trois_laisse_la_partie_en_cours() {
        FuiteVue vue = service.fuir(aria, thorin.getId());

        assertEquals(thorin.getId(), vue.herosId());
        assertEquals(partie.getId(), vue.partieId());
        assertFalse(vue.partieTerminee());
        assertNull(vue.gagnantHerosId());
        assertTrue(thorin.aFui());
    }

    @Test
    void le_heros_qui_a_fui_garde_ses_pv_et_son_experience() {
        thorin.subirDegats(4);
        int pv = thorin.getPvActuel();
        int experience = thorin.getExperience();

        service.fuir(aria, thorin.getId());

        assertEquals(pv, thorin.getPvActuel());
        assertEquals(experience, thorin.getExperience());
    }

    @Test
    void un_heros_qui_a_fui_ne_peut_plus_attaquer() {
        service.fuir(aria, thorin.getId());

        ErreurMetier erreur = erreur(() -> attaquerService.attaquer(aria, thorin.getId(), eldrin.getId()));

        verifier(erreur, "HERO_OUT_OF_COMBAT", CategorieErreur.CONFLIT);
    }

    @Test
    void un_heros_qui_a_fui_ne_peut_plus_etre_cible() {
        service.fuir(aria, thorin.getId());

        ErreurMetier erreur = erreur(() -> attaquerService.attaquer(bram, eldrin.getId(), thorin.getId()));

        verifier(erreur, "TARGET_OUT_OF_COMBAT", CategorieErreur.CONFLIT);
    }

    @Test
    void fuir_deux_fois_est_refuse() {
        service.fuir(aria, thorin.getId());

        ErreurMetier erreur = erreur(() -> service.fuir(aria, thorin.getId()));

        verifier(erreur, "HERO_OUT_OF_COMBAT", CategorieErreur.CONFLIT);
    }

    @Test
    void quand_un_seul_heros_reste_actif_la_partie_se_termine_et_il_gagne() {
        service.fuir(aria, thorin.getId());

        FuiteVue vue = service.fuir(bram, eldrin.getId());

        assertTrue(vue.partieTerminee());
        assertEquals(brenna.getId(), vue.gagnantHerosId());
        assertTrue(contexte.partie(partie).estTerminee());
        assertEquals(brenna.getId(), contexte.partie(partie).getGagnantHerosId().orElseThrow());
    }

    @Test
    void a_la_fin_de_la_partie_les_heros_regagnent_leurs_pv_et_ne_sont_plus_en_fuite() {
        thorin.subirDegats(6);
        service.fuir(aria, thorin.getId());
        service.fuir(bram, eldrin.getId());

        assertEquals(thorin.getPvMax(), thorin.getPvActuel());
        assertFalse(thorin.aFui());
        assertFalse(eldrin.aFui());
    }

    @Test
    void dans_une_partie_a_deux_la_fuite_donne_la_victoire_a_l_autre() {
        Heros duo1 = contexte.creerHeros(UUID.randomUUID(), "Duo Un", "HUMAN", "WARRIOR");
        Heros duo2 = contexte.creerHeros(UUID.randomUUID(), "Duo Deux", "ORC", "WARRIOR");
        Partie duel = contexte.lancerPartie(duo1, duo2);

        FuiteVue vue = service.fuir(duo1.getProprietaireId(), duo1.getId());

        assertTrue(vue.partieTerminee());
        assertEquals(duo2.getId(), vue.gagnantHerosId());
        assertTrue(contexte.partie(duel).estTerminee());
    }

    @Test
    void le_heros_d_un_autre_joueur_est_interdit() {
        ErreurMetier erreur = erreur(() -> service.fuir(bram, thorin.getId()));

        verifier(erreur, "FORBIDDEN", CategorieErreur.INTERDIT);
    }

    @Test
    void un_heros_inconnu_est_introuvable() {
        ErreurMetier erreur = erreur(() -> service.fuir(aria, UUID.randomUUID()));

        verifier(erreur, "HERO_NOT_FOUND", CategorieErreur.INTROUVABLE);
    }

    @Test
    void un_heros_qui_n_est_pas_en_partie_ne_peut_pas_fuir() {
        Heros seul = contexte.creerHeros(aria, "Seul", "HUMAN", "RANGER");

        ErreurMetier erreur = erreur(() -> service.fuir(aria, seul.getId()));

        verifier(erreur, "HERO_NOT_IN_GAME", CategorieErreur.CONFLIT);
    }

    @Test
    void un_heros_elimine_ne_peut_pas_fuir() {
        thorin.subirDegats(thorin.getPvMax());

        ErreurMetier erreur = erreur(() -> service.fuir(aria, thorin.getId()));

        verifier(erreur, "HERO_OUT_OF_COMBAT", CategorieErreur.CONFLIT);
    }
}
