package apijeurole.heros.domain.equipement;

/** Un équipement du catalogue du jeu. Partout ailleurs, il est désigné par son identifiant. */
public sealed interface Equipement permits Arme, Armure, PotionSoin {

    String id();

    String nom();

    TypeEquipement type();
}