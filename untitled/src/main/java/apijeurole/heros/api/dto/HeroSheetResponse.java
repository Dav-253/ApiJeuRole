package apijeurole.heros.api.dto;

import apijeurole.heros.application.HerosVue;
import jakarta.json.bind.annotation.JsonbNillable;

import java.util.List;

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

    public record Ability(int score, int modifier) {
        static Ability de(HerosVue.CaracteristiqueVue vue) {
            return new Ability(vue.score(), vue.modificateur());
        }
    }

    public record Abilities(Ability strength, Ability dexterity, Ability constitution,
                            Ability intelligence, Ability wisdom, Ability charisma) {
        static Abilities de(HerosVue.CaracteristiquesVue vue) {
            return new Abilities(Ability.de(vue.force()), Ability.de(vue.dexterite()),
                    Ability.de(vue.constitution()), Ability.de(vue.intelligence()),
                    Ability.de(vue.sagesse()), Ability.de(vue.charisme()));
        }
    }

    public record HitPoints(int current, int max) {}

    public record EquipmentRef(String id, String name) {
        static EquipmentRef de(HerosVue.EquipementResume vue) {
            return vue == null ? null : new EquipmentRef(vue.id(), vue.nom());
        }
    }

    public static HeroSheetResponse de(HerosVue vue) {
        return new HeroSheetResponse(
                vue.id().toString(),
                vue.proprietaireId().toString(),
                vue.nom(),
                vue.espece(),
                vue.classe(),
                vue.niveau(),
                vue.experience(),
                Abilities.de(vue.caracteristiques()),
                new HitPoints(vue.pointsVie().actuels(), vue.pointsVie().max()),
                EquipmentRef.de(vue.arme()),
                EquipmentRef.de(vue.armure()),
                vue.inventaire().stream().map(EquipmentRef::de).toList());
    }
}
