package apijeurole.heros.application;

import java.util.List;
import java.util.UUID;

public record HerosVue(
        UUID id,
        UUID proprietaireId,
        String nom,
        String espece,
        String classe,
        int niveau,
        int experience,
        CaracteristiquesVue caracteristiques,
        PointsVieVue pointsVie,
        EquipementResume arme,
        EquipementResume armure,
        List<EquipementResume> inventaire) {

    public record CaracteristiqueVue(int score, int modificateur) {}

    public record CaracteristiquesVue(CaracteristiqueVue force, CaracteristiqueVue dexterite,
                                      CaracteristiqueVue constitution, CaracteristiqueVue intelligence,
                                      CaracteristiqueVue sagesse, CaracteristiqueVue charisme) {}

    public record PointsVieVue(int actuels, int max) {}

    public record EquipementResume(String id, String nom) {}
}
