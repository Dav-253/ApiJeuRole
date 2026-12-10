package apijeurole.heros.domain.equipement;

import apijeurole.heros.domain.caracteristique.TypeCaracteristique;

import java.util.Objects;

public record Arme(String id, String nom, De degats, TypeCaracteristique caracteristique) implements Equipement {
    public Arme {
        Objects.requireNonNull(id, "L'identifiant est obligatoire.");
        Objects.requireNonNull(nom, "Le nom est obligatoire.");
        Objects.requireNonNull(degats, "Le dé de dégâts est obligatoire.");
        Objects.requireNonNull(caracteristique, "La caractéristique est obligatoire.");
    }

    public static final Arme POINGS = new Arme("fists", "Poings", new De(1, 4), TypeCaracteristique.FORCE);

    @Override
    public TypeEquipement type() {
        return TypeEquipement.WEAPON;
    }
}
