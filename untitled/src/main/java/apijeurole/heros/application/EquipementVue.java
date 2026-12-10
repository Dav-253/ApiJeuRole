package apijeurole.heros.application;

public sealed interface EquipementVue {

    String id();

    String nom();

    String type();

    record ArmeVue(String id, String nom, String type, String degats, String caracteristique)
            implements EquipementVue {}

    record ArmureVue(String id, String nom, String type, String categorie, int classeArmureBase,
                     String caracteristique) implements EquipementVue {}

    record PotionVue(String id, String nom, String type, String soin) implements EquipementVue {}
}
