package apijeurole.heros.domain.equipement;

import apijeurole.heros.domain.caracteristique.TypeCaracteristique;

import java.util.Objects;

/** Une arme : un dé de dégâts et la caractéristique dont le modificateur s'ajoute à l'attaque et aux dégâts. */
public record Arme(String id, String nom, De degats, TypeCaracteristique caracteristique) implements Equipement {

    public Arme {
        Objects.requireNonNull(id, "L'identifiant est obligatoire.");
        Objects.requireNonNull(nom, "Le nom est obligatoire.");
        Objects.requireNonNull(degats, "Le dé de dégâts est obligatoire.");
        Objects.requireNonNull(caracteristique, "La caractéristique est obligatoire.");
    }

    @Override
    public TypeEquipement type() {
        return TypeEquipement.WEAPON;
    }
}