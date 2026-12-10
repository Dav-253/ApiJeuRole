package apijeurole.heros.application;

import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.HerosFactory;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.classe.ClasseHeros;
import apijeurole.heros.domain.equipement.CatalogueEquipement;
import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.domain.exception.EquipementIntrouvableException;
import apijeurole.heros.domain.espece.EspecesEnum;
import apijeurole.commun.domain.ActionInterditeException;
import apijeurole.commun.domain.RequeteInvalideException;
import apijeurole.commun.util.DesAleatoires;
import apijeurole.commun.util.LanceurDes;
import apijeurole.heros.domain.exception.HerosIntrouvableException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class HerosService {
    private final HerosRepository herosRepository;
    private final HerosFactory herosFactory;
    private final CatalogueEquipement catalogue;
    private final LanceurDes lanceur;

    public HerosService(HerosRepository herosRepository, CatalogueEquipement catalogue) {
        this(herosRepository, catalogue, new DesAleatoires());
    }

    public HerosService(HerosRepository herosRepository, CatalogueEquipement catalogue, LanceurDes lanceur) {
        this.herosRepository = herosRepository;
        this.catalogue = catalogue;
        this.lanceur = lanceur;
        this.herosFactory = new HerosFactory(herosRepository, catalogue);
    }

    public Heros creerHeros(UUID joueurId, String nom, String espece, String classe,
                            Map<TypeCaracteristique, Integer> caracteristiques) {
        EspecesEnum especeChoisie = EspecesEnum.depuisCode(espece)
                .orElseThrow(() -> new RequeteInvalideException("Espèce inconnue : " + espece));
        ClasseHeros classeChoisie = ClasseHeros.depuisCode(classe)
                .orElseThrow(() -> new RequeteInvalideException("Classe inconnue : " + classe));

        Heros heros = herosFactory.creer(joueurId, nom, especeChoisie, classeChoisie, caracteristiques);
        herosRepository.sauvegarder(heros);
        return heros;
    }

    public Heros consulterHeros(UUID joueurId, UUID herosId) {
        return trouverDuJoueur(joueurId, herosId);
    }

    Heros trouverDuJoueur(UUID joueurId, UUID herosId) {
        Heros heros = herosRepository.trouverParId(herosId).orElseThrow(() -> new HerosIntrouvableException(herosId));
        if (!heros.getProprietaireId().equals(joueurId)) {
            throw new ActionInterditeException("Ce héros appartient à un autre joueur.");
        }
        return heros;
    }

    public Heros ajouterALInventaire(UUID joueurId, UUID herosId, String equipementId) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        heros.ajouterALInventaire(equipementDuCatalogue(equipementId));
        herosRepository.sauvegarder(heros);
        return heros;
    }

    public UtilisationObjet utiliserObjet(UUID joueurId, UUID herosId, String equipementId) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        Equipement equipement = equipementDuCatalogue(equipementId);
        int soigne = heros.utiliser(equipement, lanceur);
        herosRepository.sauvegarder(heros);
        return new UtilisationObjet(equipement.id(), soigne, heros.getPvActuel(), heros.getPvMax());
    }

    public record UtilisationObjet(String equipementId, int soigne, int pvActuel, int pvMax) {}

    public Heros equiperArme(UUID joueurId, UUID herosId, String equipementId) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        heros.equiperArme(equipementDuCatalogue(equipementId));
        herosRepository.sauvegarder(heros);
        return heros;
    }

    public Heros equiperArmure(UUID joueurId, UUID herosId, String equipementId) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        heros.equiperArmure(equipementDuCatalogue(equipementId));
        herosRepository.sauvegarder(heros);
        return heros;
    }

    public Heros retirerArme(UUID joueurId, UUID herosId) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        heros.retirerArme();
        herosRepository.sauvegarder(heros);
        return heros;
    }

    public Heros retirerArmure(UUID joueurId, UUID herosId) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        heros.retirerArmure();
        herosRepository.sauvegarder(heros);
        return heros;
    }

    private Equipement equipementDuCatalogue(String equipementId) {
        return catalogue.trouver(equipementId).orElseThrow(() -> new EquipementIntrouvableException(equipementId));
    }

    public List<Heros> listerHeros(UUID joueurId) {
        return herosRepository.trouverParProprietaire(joueurId);
    }
}
