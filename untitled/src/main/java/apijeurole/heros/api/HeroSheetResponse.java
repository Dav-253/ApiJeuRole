package apijeurole.heros.api;

import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.equipement.Equipement;
import jakarta.json.bind.annotation.JsonbNillable;

import java.util.List;

/** La fiche d'un héros (H1, H3, H7, H8, H10). {@code weapon} et {@code armor} valent null sans équipement. */
@JsonbNillable
public record HeroSheetResponse(
        String id,
        String playerId,
        String name,
        String species,
        String heroClass,
        int level,
        int experience,
        Abilities abilities,
        HitPoints hitPoints,
        EquipmentRef weapon,
        EquipmentRef armor,
        List<EquipmentRef> inventory) {

    public record Ability(int score, int modifier) {}

    public record Abilities(Ability strength, Ability dexterity, Ability constitution,
                            Ability intelligence, Ability wisdom, Ability charisma) {}

    public record HitPoints(int current, int max) {}

    public record EquipmentRef(String id, String name) {
        static EquipmentRef de(Equipement equipement) {
            return new EquipmentRef(equipement.id(), equipement.nom());
        }
    }

    public static HeroSheetResponse de(Heros heros) {
        return new HeroSheetResponse(
                heros.getId().toString(),
                heros.getProprietaireId().toString(),
                heros.getNom(),
                heros.getEspece().code(),
                heros.getClasseHeros().code(),
                heros.getNiveauActuel(),
                heros.getExperience(),
                new Abilities(
                        ability(heros, TypeCaracteristique.FORCE),
                        ability(heros, TypeCaracteristique.DEXTERITE),
                        ability(heros, TypeCaracteristique.CONSTITUTION),
                        ability(heros, TypeCaracteristique.INTELLIGENCE),
                        ability(heros, TypeCaracteristique.SAGESSE),
                        ability(heros, TypeCaracteristique.CHARISME)),
                new HitPoints(heros.getPvActuel(), heros.getPvMax()),
                heros.getArmeEquipee().map(EquipmentRef::de).orElse(null),
                heros.getArmureEquipee().map(EquipmentRef::de).orElse(null),
                heros.getInventaire().stream().map(EquipmentRef::de).toList());
    }

    private static Ability ability(Heros heros, TypeCaracteristique type) {
        return new Ability(heros.getCaracteristiques(type), heros.getModificateur(type));
    }
}