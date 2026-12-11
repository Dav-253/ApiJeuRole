package apijeurole.heros.domain.equipement;

import apijeurole.commun.domain.LanceurDes;

import java.util.Objects;

public record PotionSoin(String id, String nom, De de, int bonus) implements Equipement {
    public PotionSoin {
        Objects.requireNonNull(id, "L'identifiant est obligatoire.");
        Objects.requireNonNull(nom, "Le nom est obligatoire.");
        Objects.requireNonNull(de, "Le dé de soin est obligatoire.");
    }

    @Override
    public TypeEquipement type() {
        return TypeEquipement.POTION;
    }

    public int lancerSoin(LanceurDes lanceur) {
        return de.lancer(lanceur) + bonus;
    }

    public String soin() {
        return bonus == 0 ? de.toString() : de + " + " + bonus;
    }
}
