package apijeurole.heros.api.dto;

import apijeurole.heros.application.EquipementVue;
import jakarta.json.bind.annotation.JsonbNillable;

public sealed interface EquipementResponse {

    @JsonbNillable
    record ArmeResponse(String id, String name, String type, String damageDie, String ability)
            implements EquipementResponse {}

    @JsonbNillable
    record ArmureResponse(String id, String name, String type, String category, int baseArmorClass, String ability)
            implements EquipementResponse {}

    @JsonbNillable
    record PotionResponse(String id, String name, String type, String healing) implements EquipementResponse {}

    static EquipementResponse de(EquipementVue vue) {
        return switch (vue) {
            case EquipementVue.ArmeVue a -> new ArmeResponse(a.id(), a.nom(), a.type(), a.degats(), a.caracteristique());
            case EquipementVue.ArmureVue a -> new ArmureResponse(a.id(), a.nom(), a.type(), a.categorie(),
                    a.classeArmureBase(), a.caracteristique());
            case EquipementVue.PotionVue p -> new PotionResponse(p.id(), p.nom(), p.type(), p.soin());
        };
    }
}
