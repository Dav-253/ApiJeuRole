package apijeurole.heros.domain.equipement;

import apijeurole.heros.domain.caracteristique.TypeCaracteristique;

import java.util.Objects;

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

    public int classeArmure(int modificateurDeLaCaracteristiqueAjoutee) {
        return caracteristiqueAjoutee == null
                ? classeArmureBase
                : classeArmureBase + modificateurDeLaCaracteristiqueAjoutee;
    }
}
