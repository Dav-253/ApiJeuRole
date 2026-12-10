package apijeurole.heros.domain;

import apijeurole.commun.domain.RequeteInvalideException;
import apijeurole.heros.domain.caracteristique.Caracteristiques;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.caracteristique.ValeurCaracteristique;
import apijeurole.heros.domain.classe.ClasseHeros;
import apijeurole.heros.domain.equipement.Arme;
import apijeurole.heros.domain.equipement.Armure;
import apijeurole.heros.domain.equipement.CatalogueEquipement;
import apijeurole.heros.domain.espece.Espece;
import apijeurole.heros.domain.exception.NomDejaUtiliseException;
import apijeurole.heros.domain.valeur.Niveau;
import apijeurole.heros.domain.valeur.Nom;
import apijeurole.heros.domain.valeur.PointVie;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public class HerosFactory {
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

        Caracteristiques caracteristiques = new Caracteristiques(valeurs).appliquerBonusEspece(espece);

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
