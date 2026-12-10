package apijeurole.heros.api.dto;

import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.equipement.Arme;
import apijeurole.heros.domain.equipement.Armure;
import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.domain.equipement.PotionSoin;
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

    static EquipementResponse de(Equipement equipement) {
        return switch (equipement) {
            case Arme a -> new ArmeResponse(a.id(), a.nom(), a.type().name(), a.degats().toString(),
                    a.caracteristique().code());
            case Armure a -> new ArmureResponse(a.id(), a.nom(), a.type().name(), a.categorie().name(),
                    a.classeArmureBase(), codeOuNull(a.caracteristiqueAjoutee()));
            case PotionSoin p -> new PotionResponse(p.id(), p.nom(), p.type().name(), p.soin());
        };
    }

    private static String codeOuNull(TypeCaracteristique caracteristique) {
        return caracteristique == null ? null : caracteristique.code();
    }
}
