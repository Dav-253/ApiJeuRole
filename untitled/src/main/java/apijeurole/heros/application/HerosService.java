package apijeurole.heros.application;

import apijeurole.commun.domain.ActionInterditeException;
import apijeurole.commun.domain.LanceurDes;
import apijeurole.commun.domain.RequeteInvalideException;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.HerosFactory;
import apijeurole.heros.domain.HerosRepository;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.classe.ClasseHeros;
import apijeurole.heros.domain.equipement.CatalogueEquipement;
import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.domain.espece.EspecesEnum;
import apijeurole.heros.domain.exception.EquipementIntrouvableException;
import apijeurole.heros.domain.exception.HerosIntrouvableException;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class HerosService {

    private final HerosRepository herosRepository;
    private final HerosFactory herosFactory;
    private final CatalogueEquipement catalogue;
    private final LanceurDes lanceur;

    public HerosService(HerosRepository herosRepository, CatalogueEquipement catalogue, LanceurDes lanceur) {
        this.herosRepository = herosRepository;
        this.catalogue = catalogue;
        this.lanceur = lanceur;
        this.herosFactory = new HerosFactory(herosRepository, catalogue);
    }

    public HerosVue creerHeros(UUID joueurId, CreerHerosCommande commande) {
        return creerHeros(joueurId, commande.nom(), commande.espece(), commande.classe(), caracteristiques(commande));
    }

    public HerosVue creerHeros(UUID joueurId, String nom, String espece, String classe,
                               Map<TypeCaracteristique, Integer> caracteristiques) {
        EspecesEnum especeChoisie = EspecesEnum.depuisCode(espece)
                .orElseThrow(() -> new RequeteInvalideException("Espèce inconnue : " + espece));
        ClasseHeros classeChoisie = ClasseHeros.depuisCode(classe)
                .orElseThrow(() -> new RequeteInvalideException("Classe inconnue : " + classe));
        Heros heros = herosFactory.creer(joueurId, nom, especeChoisie, classeChoisie, caracteristiques);
        herosRepository.sauvegarder(heros);
        return HerosVueMapper.versVue(heros);
    }

    public HerosVue consulterHeros(UUID joueurId, UUID herosId) {
        return HerosVueMapper.versVue(trouverDuJoueur(joueurId, herosId));
    }

    public List<HerosResumeVue> listerHeros(UUID joueurId) {
        return herosRepository.trouverParProprietaire(joueurId).stream().map(HerosVueMapper::versResume).toList();
    }

    public HerosVue ajouterALInventaire(UUID joueurId, UUID herosId, String equipementId) {
        return modifierAvecEquipement(joueurId, herosId, equipementId, Heros::ajouterALInventaire);
    }

    public HerosVue equiperArme(UUID joueurId, UUID herosId, String equipementId) {
        return modifierAvecEquipement(joueurId, herosId, equipementId, Heros::equiperArme);
    }

    public HerosVue equiperArmure(UUID joueurId, UUID herosId, String equipementId) {
        return modifierAvecEquipement(joueurId, herosId, equipementId, Heros::equiperArmure);
    }

    public HerosVue retirerArme(UUID joueurId, UUID herosId) {
        return modifier(joueurId, herosId, Heros::retirerArme);
    }

    public HerosVue retirerArmure(UUID joueurId, UUID herosId) {
        return modifier(joueurId, herosId, Heros::retirerArmure);
    }

    public UtilisationObjet utiliserObjet(UUID joueurId, UUID herosId, String equipementId) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        Equipement equipement = equipementDuCatalogue(equipementId);
        int soigne = heros.utiliser(equipement, lanceur);
        herosRepository.sauvegarder(heros);
        return new UtilisationObjet(equipement.id(), soigne, heros.getPvActuel(), heros.getPvMax());
    }

    private static Map<TypeCaracteristique, Integer> caracteristiques(CreerHerosCommande commande) {
        Map<TypeCaracteristique, Integer> valeurs = new EnumMap<>(TypeCaracteristique.class);
        valeurs.put(TypeCaracteristique.FORCE, commande.force());
        valeurs.put(TypeCaracteristique.DEXTERITE, commande.dexterite());
        valeurs.put(TypeCaracteristique.CONSTITUTION, commande.constitution());
        valeurs.put(TypeCaracteristique.INTELLIGENCE, commande.intelligence());
        valeurs.put(TypeCaracteristique.SAGESSE, commande.sagesse());
        valeurs.put(TypeCaracteristique.CHARISME, commande.charisme());
        return valeurs;
    }

    private HerosVue modifier(UUID joueurId, UUID herosId, Consumer<Heros> modification) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        modification.accept(heros);
        herosRepository.sauvegarder(heros);
        return HerosVueMapper.versVue(heros);
    }

    private HerosVue modifierAvecEquipement(UUID joueurId, UUID herosId, String equipementId,
                                            BiConsumer<Heros, Equipement> modification) {
        return modifier(joueurId, herosId,
                heros -> modification.accept(heros, equipementDuCatalogue(equipementId)));
    }

    private Heros trouverDuJoueur(UUID joueurId, UUID herosId) {
        Heros heros = herosRepository.trouverParId(herosId).orElseThrow(() -> new HerosIntrouvableException(herosId));
        if (!heros.getProprietaireId().equals(joueurId)) {
            throw new ActionInterditeException("Ce héros appartient à un autre joueur.");
        }
        return heros;
    }

    private Equipement equipementDuCatalogue(String equipementId) {
        return catalogue.trouver(equipementId).orElseThrow(() -> new EquipementIntrouvableException(equipementId));
    }
}
