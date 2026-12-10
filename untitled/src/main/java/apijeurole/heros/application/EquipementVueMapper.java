package apijeurole.heros.application;

import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.equipement.Arme;
import apijeurole.heros.domain.equipement.Armure;
import apijeurole.heros.domain.equipement.Equipement;
import apijeurole.heros.domain.equipement.PotionSoin;

final class EquipementVueMapper {

    private EquipementVueMapper() {}

    static EquipementVue versVue(Equipement equipement) {
        return switch (equipement) {
            case Arme arme -> versVue(arme);
            case Armure armure -> versVue(armure);
            case PotionSoin potion -> versVue(potion);
        };
    }

    private static EquipementVue.ArmeVue versVue(Arme arme) {
        return new EquipementVue.ArmeVue(arme.id(), arme.nom(), arme.type().name(), arme.degats().toString(),
                arme.caracteristique().code());
    }

    private static EquipementVue.ArmureVue versVue(Armure armure) {
        return new EquipementVue.ArmureVue(armure.id(), armure.nom(), armure.type().name(),
                armure.categorie().name(), armure.classeArmureBase(), codeOuNull(armure.caracteristiqueAjoutee()));
    }

    private static EquipementVue.PotionVue versVue(PotionSoin potion) {
        return new EquipementVue.PotionVue(potion.id(), potion.nom(), potion.type().name(), potion.soin());
    }

    private static String codeOuNull(TypeCaracteristique caracteristique) {
        return caracteristique == null ? null : caracteristique.code();
    }
}
