package apijeurole.combat.application;

import apijeurole.combat.domain.IssueAttaque;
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

class GardeServiceTest {

    private final PartieDeTest contexte = new PartieDeTest();
    private final UUID aria = UUID.randomUUID();
    private final UUID bram = UUID.randomUUID();
    private final UUID cora = UUID.randomUUID();
    private GardeService service;
    private AttaquerService attaquerService;
    private FuirService fuirService;
    private Heros thorin;
    private Heros eldrin;
    private Heros brenna;

    @BeforeEach
    void preparer() {
        service = new GardeService(contexte.herosRepository, contexte.parties);
        fuirService = new FuirService(contexte.herosRepository, contexte.parties);
        attaquerService = new AttaquerService(contexte.herosRepository, contexte.parties, contexte.catalogue, contexte.de);
        thorin = contexte.creerHeros(aria, "Thorin", "DWARF", "WARRIOR");
        eldrin = contexte.creerHeros(bram, "Eldrin", "ELF", "RANGER");
        brenna = contexte.creerHeros(cora, "Brenna", "HUMAN", "WARRIOR");
        contexte.lancerPartie(thorin, eldrin, brenna);
    }

    private void verifier(ErreurMetier erreur, String code, CategorieErreur categorie) {
        assertEquals(code, erreur.getCode());
        assertEquals(categorie, erreur.getCategorie());
    }

    private AttaqueVue thorinAttaqueEldrin() {
        return attaquerService.attaquer(aria, thorin.getId(), eldrin.getId());
    }

    @Test
    void se_mettre_en_garde_ajoute_deux_a_la_classe_d_armure() {
        int base = eldrin.getClasseArmure();

        GardeVue vue = service.seMettreEnGarde(bram, eldrin.getId());

        assertEquals(eldrin.getId(), vue.herosId());
        assertTrue(vue.enGarde());
        assertEquals(base + 2, vue.classeArmure());
        assertTrue(eldrin.estEnGarde());
    }

    @Test
    void la_garde_fait_rater_une_attaque_qui_aurait_touche() {
        int base = eldrin.getClasseArmure();
        service.seMettreEnGarde(bram, eldrin.getId());
        contexte.de.prevoir(base - 4);

        AttaqueVue vue = thorinAttaqueEldrin();

        assertEquals(base + 2, vue.classeArmureCible());
        assertEquals(IssueAttaque.MISS, vue.issue());
    }

    @Test
    void la_garde_est_consommee_par_la_premiere_attaque_meme_ratee() {
        int base = eldrin.getClasseArmure();
        service.seMettreEnGarde(bram, eldrin.getId());
        contexte.de.prevoir(base - 4);
        thorinAttaqueEldrin();
        contexte.de.prevoir(base - 4, 3);

        AttaqueVue vue = thorinAttaqueEldrin();

        assertFalse(eldrin.estEnGarde());
        assertEquals(base, vue.classeArmureCible());
        assertEquals(IssueAttaque.HIT, vue.issue());
    }

    @Test
    void un_20_naturel_touche_meme_contre_un_heros_en_garde() {
        service.seMettreEnGarde(bram, eldrin.getId());
        contexte.de.prevoir(20, 4);

        AttaqueVue vue = thorinAttaqueEldrin();

        assertEquals(IssueAttaque.CRITICAL_HIT, vue.issue());
        assertFalse(eldrin.estEnGarde());
    }

    @Test
    void un_heros_qui_attaque_perd_sa_garde() {
        service.seMettreEnGarde(aria, thorin.getId());
        contexte.de.prevoir(1);

        thorinAttaqueEldrin();

        assertFalse(thorin.estEnGarde());
    }

    @Test
    void se_mettre_en_garde_deux_fois_est_refuse() {
        service.seMettreEnGarde(bram, eldrin.getId());

        ErreurMetier erreur = erreur(() -> service.seMettreEnGarde(bram, eldrin.getId()));

        verifier(erreur, "ALREADY_GUARDING", CategorieErreur.CONFLIT);
    }

    @Test
    void la_garde_est_remise_a_zero_a_la_fin_de_la_partie() {
        service.seMettreEnGarde(aria, thorin.getId());
        fuirService.fuir(bram, eldrin.getId());

        fuirService.fuir(cora, brenna.getId());

        assertFalse(thorin.estEnGarde());
    }

    @Test
    void un_heros_qui_a_fui_ne_peut_pas_se_mettre_en_garde() {
        fuirService.fuir(bram, eldrin.getId());

        ErreurMetier erreur = erreur(() -> service.seMettreEnGarde(bram, eldrin.getId()));

        verifier(erreur, "HERO_OUT_OF_COMBAT", CategorieErreur.CONFLIT);
    }

    @Test
    void un_heros_elimine_ne_peut_pas_se_mettre_en_garde() {
        eldrin.subirDegats(eldrin.getPvMax());

        ErreurMetier erreur = erreur(() -> service.seMettreEnGarde(bram, eldrin.getId()));

        verifier(erreur, "HERO_OUT_OF_COMBAT", CategorieErreur.CONFLIT);
    }

    @Test
    void un_heros_hors_partie_ne_peut_pas_se_mettre_en_garde() {
        Heros seul = contexte.creerHeros(aria, "Seul", "HUMAN", "RANGER");

        ErreurMetier erreur = erreur(() -> service.seMettreEnGarde(aria, seul.getId()));

        verifier(erreur, "HERO_NOT_IN_GAME", CategorieErreur.CONFLIT);
    }

    @Test
    void le_heros_d_un_autre_joueur_est_interdit() {
        ErreurMetier erreur = erreur(() -> service.seMettreEnGarde(aria, eldrin.getId()));

        verifier(erreur, "FORBIDDEN", CategorieErreur.INTERDIT);
    }

    @Test
    void un_heros_inconnu_est_introuvable() {
        ErreurMetier erreur = erreur(() -> service.seMettreEnGarde(aria, UUID.randomUUID()));

        verifier(erreur, "HERO_NOT_FOUND", CategorieErreur.INTROUVABLE);
    }
}
