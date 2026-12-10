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

    /** Dés aléatoires (production). */
    public HerosService(HerosRepository herosRepository, CatalogueEquipement catalogue) {
        this(herosRepository, catalogue, new DesAleatoires());
    }

    /** Les dés passent par un port : les tests y branchent un dé dont le résultat est connu. */
    public HerosService(HerosRepository herosRepository, CatalogueEquipement catalogue, LanceurDes lanceur) {
        this.herosRepository = herosRepository;
        this.catalogue = catalogue;
        this.lanceur = lanceur;
        this.herosFactory = new HerosFactory(herosRepository, catalogue);
    }

    /** H1 : le héros appartient au joueur connecté ; une création refusée ne crée rien. */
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

    /** H3 : la fiche complète, réservée au propriétaire. */
    public Heros consulterHeros(UUID joueurId, UUID herosId) {
        return trouverDuJoueur(joueurId, herosId);
    }

    /** HERO_NOT_FOUND (404) si le héros n'existe pas, FORBIDDEN (403) s'il appartient à un autre joueur. */
    Heros trouverDuJoueur(UUID joueurId, UUID herosId) {
        Heros heros = herosRepository.trouverParId(herosId).orElseThrow(() -> new HerosIntrouvableException(herosId));
        if (!heros.getProprietaireId().equals(joueurId)) {
            throw new ActionInterditeException("Ce héros appartient à un autre joueur.");
        }
        return heros;
    }

    /**
     * H10 : ajoute un exemplaire d'un équipement du catalogue à l'inventaire, à tout moment (même en partie).
     * Le héros peut posséder un équipement que sa classe ne peut pas utiliser.
     */
    public Heros ajouterALInventaire(UUID joueurId, UUID herosId, String equipementId) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        heros.ajouterALInventaire(equipementDuCatalogue(equipementId));
        herosRepository.sauvegarder(heros);
        return heros;
    }

    /**
     * H6 : le héros boit une potion de soin (2d4 + 2) de son inventaire. Même en pleine partie s'il est debout.
     *
     * @return le résultat : les points de vie récupérés et l'état du héros
     */
    public UtilisationObjet utiliserObjet(UUID joueurId, UUID herosId, String equipementId) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        Equipement equipement = equipementDuCatalogue(equipementId);
        int soigne = heros.utiliser(equipement, lanceur);
        herosRepository.sauvegarder(heros);
        return new UtilisationObjet(equipement.id(), soigne, heros.getPvActuel(), heros.getPvMax());
    }

    /** Résultat de H6 : {@code soigne} est la quantité réellement récupérée, surplus exclu. */
    public record UtilisationObjet(String equipementId, int soigne, int pvActuel, int pvMax) {}

    /** H7 : équipe une arme de l'inventaire (remplace l'arme portée, qui reste dans l'inventaire). */
    public Heros equiperArme(UUID joueurId, UUID herosId, String equipementId) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        heros.equiperArme(equipementDuCatalogue(equipementId));
        herosRepository.sauvegarder(heros);
        return heros;
    }

    /** H7 : équipe une armure de l'inventaire. */
    public Heros equiperArmure(UUID joueurId, UUID herosId, String equipementId) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        heros.equiperArmure(equipementDuCatalogue(equipementId));
        herosRepository.sauvegarder(heros);
        return heros;
    }

    /** H8 : retire l'arme portée (elle reste dans l'inventaire). */
    public Heros retirerArme(UUID joueurId, UUID herosId) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        heros.retirerArme();
        herosRepository.sauvegarder(heros);
        return heros;
    }

    /** H8 : retire l'armure portée (elle reste dans l'inventaire). */
    public Heros retirerArmure(UUID joueurId, UUID herosId) {
        Heros heros = trouverDuJoueur(joueurId, herosId);
        heros.retirerArmure();
        herosRepository.sauvegarder(heros);
        return heros;
    }

    private Equipement equipementDuCatalogue(String equipementId) {
        return catalogue.trouver(equipementId).orElseThrow(() -> new EquipementIntrouvableException(equipementId));
    }

    /** H2 : seulement les héros du joueur connecté, du plus ancien au plus récent ; liste vide sans héros. */
    public List<Heros> listerHeros(UUID joueurId) {
        return herosRepository.trouverParProprietaire(joueurId);
    }
}