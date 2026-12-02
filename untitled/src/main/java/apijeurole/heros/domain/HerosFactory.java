package apijeurole.heros.domain;

import apijeurole.commun.domain.RequeteInvalideException;
import apijeurole.heros.domain.autre.Niveau;
import apijeurole.heros.domain.autre.Nom;
import apijeurole.heros.domain.autre.PointVie;
import apijeurole.heros.domain.caracteristique.Caracteristiques;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.caracteristique.ValeurCaracteristique;
import apijeurole.heros.domain.classe.ClasseHeros;
import apijeurole.heros.domain.equipement.Arme;
import apijeurole.heros.domain.equipement.Armure;
import apijeurole.heros.domain.equipement.CatalogueEquipement;
import apijeurole.heros.domain.espece.Espece;
import apijeurole.heros.domain.exception.NomDejaUtiliseException;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public class HerosFactory {

    /** Sert à vérifier l'unicité du nom dans tout le jeu (sans tenir compte des majuscules). */
    public interface NomRepository {
        boolean nomExiste(Nom nom);
    }

    private final NomRepository repository;
    private final CatalogueEquipement catalogue;

    public HerosFactory(NomRepository repository, CatalogueEquipement catalogue) {
        this.repository = repository;
        this.catalogue = catalogue;
    }

    public Heros creer(UUID proprietaireId, String nomSaisi, Espece espece, ClasseHeros classe,
                       Map<TypeCaracteristique, Integer> saisies) {

        Nom nom = new Nom(nomSaisi);
        if (repository.nomExiste(nom)) {
            throw new NomDejaUtiliseException("Ce nom est déjà utilisé.");
        }

        Map<TypeCaracteristique, ValeurCaracteristique> valeurs = new EnumMap<>(TypeCaracteristique.class);
        for (TypeCaracteristique type : TypeCaracteristique.values()) {
            Integer saisie = saisies.get(type);
            if (saisie == null) {
                throw new RequeteInvalideException("Caractéristique manquante : " + type.code());
            }
            valeurs.put(type, new ValeurCaracteristique(saisie));
        }

        // Le bonus d'espèce s'ajoute aux valeurs choisies, puis le plafond de 20 s'applique.
        Caracteristiques caracteristiques = new Caracteristiques(valeurs).appliquerBonusEspece(espece);

        // PV max = PV de base de la classe + modificateur de Constitution (après bonus d'espèce), minimum 1.
        int modCon = caracteristiques.getModificateur(TypeCaracteristique.CONSTITUTION);
        PointVie pv = PointVie.initial(classe, modCon);

        Heros heros = new Heros(proprietaireId, nom, espece, classe, caracteristiques, new Niveau(), pv);
        heros.recevoirEquipementDeDepart(
                (Arme) catalogue.trouver(classe.armeDeDepartId())
                        .orElseThrow(() -> new IllegalStateException("Arme de départ absente du catalogue.")),
                (Armure) catalogue.trouver(classe.armureDeDepartId())
                        .orElseThrow(() -> new IllegalStateException("Armure de départ absente du catalogue.")));
        return heros;
    }
}