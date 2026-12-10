package apijeurole.heros.application;

import apijeurole.commun.domain.CategorieErreur;
import apijeurole.commun.domain.ErreurMetier;
import apijeurole.heros.api.EquipementResource;
import apijeurole.heros.api.dto.EquipementResponse;
import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.infrastructure.InMemoryCatalogueEquipement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsulterEquipementTest {
    private EquipementService service;
    private EquipementResource ressource;

    @BeforeEach
    void preparer() {
        service = new EquipementService(new InMemoryCatalogueEquipement());
        ressource = new EquipementResource(service);
    }

    @Test
    void le_detail_montre_les_memes_informations_que_le_catalogue() {
        Equipement mailles = service.consulter("chain-mail");
        assertEquals("Armure de mailles", mailles.nom());
        assertEquals("ARMOR", mailles.type().name());

        EquipementResponse.ArmureResponse reponse = (EquipementResponse.ArmureResponse) ressource.consulter("chain-mail");
        assertEquals("chain-mail", reponse.id());
        assertEquals("Armure de mailles", reponse.name());
        assertEquals("HEAVY", reponse.category());
        assertEquals(16, reponse.baseArmorClass());
        assertNull(reponse.ability());
    }

    @Test
    void le_detail_d_une_arme_donne_son_de_et_sa_caracteristique() {
        EquipementResponse.ArmeResponse epee = (EquipementResponse.ArmeResponse) ressource.consulter("longsword");
        assertEquals("WEAPON", epee.type());
        assertEquals("1d8", epee.damageDie());
        assertEquals("STRENGTH", epee.ability());
    }

    @Test
    void le_detail_d_une_potion_donne_le_soin() {
        EquipementResponse.PotionResponse potion = (EquipementResponse.PotionResponse) ressource.consulter("healing-potion");
        assertEquals("2d4 + 2", potion.healing());
    }

    @Test
    void la_liste_et_le_detail_sont_identiques_pour_un_meme_equipement() {
        EquipementResponse dansLaListe = ressource.consulterCatalogue().stream()
                .filter(r -> r instanceof EquipementResponse.ArmureResponse a && a.id().equals("leather-armor"))
                .findFirst().orElseThrow();
        assertEquals(dansLaListe, ressource.consulter("leather-armor"));
        assertTrue(dansLaListe instanceof EquipementResponse.ArmureResponse);
    }

    @Test
    void un_identifiant_inconnu_donne_EQUIPMENT_NOT_FOUND() {
        ErreurMetier erreur = assertThrows(ErreurMetier.class, () -> ressource.consulter("excalibur"));
        assertEquals("EQUIPMENT_NOT_FOUND", erreur.getCode());
        assertEquals(CategorieErreur.INTROUVABLE, erreur.getCategorie());
    }
}
