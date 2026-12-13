package apijeurole.combat.application;

import apijeurole.combat.domain.IssueAttaque;
import apijeurole.combat.domain.ResolveurAttaque;
import apijeurole.commun.domain.CategorieErreur;
import apijeurole.commun.domain.ErreurMetier;
import apijeurole.heros.domain.Heros;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static apijeurole.combat.application.PartieDeTest.erreur;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TirPrecisTest {

    private final PartieDeTest contexte = new PartieDeTest();
    private final UUID aria = UUID.randomUUID();
    private final UUID bram = UUID.randomUUID();
    private final UUID cora = UUID.randomUUID();
    private AttaquerService service;
    private FuirService fuirService;
    private Heros thorin;
    private Heros eldrin;
    private Heros brenna;

    @BeforeEach
    void preparer() {
        service = new AttaquerService(contexte.herosRepository, contexte.parties, contexte.catalogue, contexte.de);
        fuirService = new FuirService(contexte.herosRepository, contexte.parties);
        thorin = contexte.creerHeros(aria, "Thorin", "DWARF", "WARRIOR");
        eldrin = contexte.creerHeros(bram, "Eldrin", "ELF", "RANGER");
        brenna = contexte.creerHeros(cora, "Brenna", "HUMAN", "WARRIOR");
        contexte.lancerPartie(thorin, eldrin, brenna);
    }

    private void verifier(ErreurMetier erreur, String code, CategorieErreur categorie) {
        assertEquals(code, erreur.getCode());
        assertEquals(categorie, erreur.getCategorie());
    }

    private AttaqueVue tirerSur(Heros cible) {
        return service.tirerPrecis(bram, eldrin.getId(), cible.getId());
    }

    private int bonusFixeDuRodeur() {
        int modificateur = eldrin.getModificateur(eldrin.getArmeDeCombat().caracteristique());
        return modificateur + ResolveurAttaque.BONUS_MAITRISE;
    }

    @Test
    void le_tir_precis_ajoute_cinq_au_total_d_attaque() {
        int bonusFixe = bonusFixeDuRodeur();
        contexte.de.prevoir(10, 1);

        AttaqueVue vue = tirerSur(thorin);

        assertEquals(10 + bonusFixe + 5, vue.totalAttaque());
    }

    @Test
    void le_tir_precis_touche_la_ou_une_attaque_normale_aurait_rate() {
        int bonusFixe = bonusFixeDuRodeur();
        int jet = thorin.getClasseArmure() - bonusFixe - 1;
        contexte.de.prevoir(jet);
        assertEquals(IssueAttaque.MISS, service.attaquer(bram, eldrin.getId(), thorin.getId()).issue());
        contexte.de.prevoir(jet, 3);

        AttaqueVue vue = tirerSur(thorin);

        assertEquals(IssueAttaque.HIT, vue.issue());
        assertTrue(vue.degats() > 0);
    }

    @Test
    void un_1_naturel_rate_meme_avec_le_bonus() {
        contexte.de.prevoir(1);

        assertEquals(IssueAttaque.CRITICAL_MISS, tirerSur(thorin).issue());
    }

    @Test
    void un_20_naturel_est_un_coup_critique() {
        contexte.de.prevoir(20, 4);

        assertEquals(IssueAttaque.CRITICAL_HIT, tirerSur(thorin).issue());
    }

    @Test
    void le_tir_precis_est_utilisable_une_seule_fois_par_partie() {
        contexte.de.prevoir(20, 4);
        tirerSur(thorin);

        ErreurMetier erreur = erreur(() -> tirerSur(brenna));

        verifier(erreur, "ABILITY_ALREADY_USED", CategorieErreur.CONFLIT);
    }

    @Test
    void un_tir_precis_rate_consomme_quand_meme_la_capacite() {
        contexte.de.prevoir(1);
        tirerSur(thorin);

        ErreurMetier erreur = erreur(() -> tirerSur(thorin));

        verifier(erreur, "ABILITY_ALREADY_USED", CategorieErreur.CONFLIT);
    }

    @Test
    void la_capacite_est_reinitialisee_a_la_fin_de_la_partie() {
        contexte.de.prevoir(1);
        tirerSur(thorin);

        fuirService.fuir(aria, thorin.getId());
        fuirService.fuir(cora, brenna.getId());

        assertFalse(eldrin.tirPrecisUtilise());
    }

    @Test
    void un_non_rodeur_ne_peut_pas_tirer_avec_precision() {
        ErreurMetier erreur = erreur(() -> service.tirerPrecis(aria, thorin.getId(), eldrin.getId()));

        verifier(erreur, "CLASS_NOT_ALLOWED", CategorieErreur.REGLE_REFUSEE);
    }

    @Test
    void une_validation_echouee_ne_consomme_pas_la_capacite() {
        fuirService.fuir(aria, thorin.getId());

        ErreurMetier erreur = erreur(() -> tirerSur(thorin));

        verifier(erreur, "TARGET_OUT_OF_COMBAT", CategorieErreur.CONFLIT);
        assertFalse(eldrin.tirPrecisUtilise());
    }

    @Test
    void eliminer_une_cible_avec_un_tir_precis_donne_l_experience() {
        thorin.subirDegats(thorin.getPvMax() - 1);
        contexte.herosRepository.sauvegarder(thorin);
        contexte.de.prevoir(20, 6);

        AttaqueVue vue = tirerSur(thorin);

        assertTrue(vue.cibleEliminee());
        assertEquals(Heros.EXPERIENCE_PAR_ELIMINATION, vue.experienceGagnee());
        assertFalse(vue.partieTerminee());
    }

    @Test
    void un_tir_precis_sur_soi_meme_est_refuse() {
        ErreurMetier erreur = erreur(() -> tirerSur(eldrin));

        verifier(erreur, "INVALID_TARGET", CategorieErreur.REGLE_REFUSEE);
    }

    @Test
    void un_rodeur_qui_a_fui_ne_peut_pas_tirer() {
        fuirService.fuir(bram, eldrin.getId());

        ErreurMetier erreur = erreur(() -> tirerSur(thorin));

        verifier(erreur, "HERO_OUT_OF_COMBAT", CategorieErreur.CONFLIT);
    }

    @Test
    void le_heros_d_un_autre_joueur_est_interdit() {
        ErreurMetier erreur = erreur(() -> service.tirerPrecis(aria, eldrin.getId(), thorin.getId()));

        verifier(erreur, "FORBIDDEN", CategorieErreur.INTERDIT);
    }
}
