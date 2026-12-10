package apijeurole.heros.domain.equipement;

public sealed interface Equipement permits Arme, Armure, PotionSoin {
    String id();

    String nom();

    TypeEquipement type();
}
