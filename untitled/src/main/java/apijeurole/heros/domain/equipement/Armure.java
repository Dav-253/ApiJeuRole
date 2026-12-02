package apijeurole.heros.domain.equipement;

import apijeurole.heros.domain.caracteristique.TypeCaracteristique;

import java.util.Objects;

/**
 * Une armure. {@code caracteristiqueAjoutee} est la caractéristique dont le modificateur s'ajoute à la
 * classe d'armure de base ; elle vaut null quand rien ne s'ajoute (mailles).
 */
public record Armure(String id, String nom, CategorieArmure categorie, int classeArmureBase,
                     TypeCaracteristique caracteristiqueAjoutee) implements Equipement {

    public Armure {
        Objects.requireNonNull(id, "L'identifiant est obligatoire.");
        Objects.requireNonNull(nom, "Le nom est obligatoire.");
        Objects.requireNonNull(categorie, "La catégorie est obligatoire.");
    }

    @Override
    public TypeEquipement type() {
        return TypeEquipement.ARMOR;
    }

    /** Classe d'armure donnée par cette armure à un héros dont les modificateurs sont fournis. */
    public int classeArmure(int modificateurDeLaCaracteristiqueAjoutee) {
        return caracteristiqueAjoutee == null
                ? classeArmureBase
                : classeArmureBase + modificateurDeLaCaracteristiqueAjoutee;
    }
}