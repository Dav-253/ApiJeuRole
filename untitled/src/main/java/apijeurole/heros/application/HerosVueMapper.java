package apijeurole.heros.application;

import apijeurole.heros.application.HerosVue.CaracteristiqueVue;
import apijeurole.heros.application.HerosVue.CaracteristiquesVue;
import apijeurole.heros.application.HerosVue.EquipementResume;
import apijeurole.heros.application.HerosVue.PointsVieVue;
import apijeurole.heros.domain.Heros;
import apijeurole.heros.domain.caracteristique.TypeCaracteristique;
import apijeurole.heros.domain.equipement.Equipement;

final class HerosVueMapper {

    private HerosVueMapper() {}

    static HerosVue versVue(Heros heros) {
        return new HerosVue(
                heros.getId(),
                heros.getProprietaireId(),
                heros.getNom(),
                heros.getEspece().code(),
                heros.getClasseHeros().code(),
                heros.getNiveauActuel(),
                heros.getExperience(),
                caracteristiques(heros),
                new PointsVieVue(heros.getPvActuel(), heros.getPvMax()),
                heros.getArmeEquipee().map(HerosVueMapper::resume).orElse(null),
                heros.getArmureEquipee().map(HerosVueMapper::resume).orElse(null),
                heros.getInventaire().stream().map(HerosVueMapper::resume).toList());
    }

    static HerosResumeVue versResume(Heros heros) {
        return new HerosResumeVue(heros.getId(), heros.getNom(), heros.getEspece().code(),
                heros.getClasseHeros().code(), heros.getNiveauActuel());
    }

    private static CaracteristiquesVue caracteristiques(Heros heros) {
        return new CaracteristiquesVue(
                caracteristique(heros, TypeCaracteristique.FORCE),
                caracteristique(heros, TypeCaracteristique.DEXTERITE),
                caracteristique(heros, TypeCaracteristique.CONSTITUTION),
                caracteristique(heros, TypeCaracteristique.INTELLIGENCE),
                caracteristique(heros, TypeCaracteristique.SAGESSE),
                caracteristique(heros, TypeCaracteristique.CHARISME));
    }

    private static CaracteristiqueVue caracteristique(Heros heros, TypeCaracteristique type) {
        return new CaracteristiqueVue(heros.getCaracteristiques(type), heros.getModificateur(type));
    }

    private static EquipementResume resume(Equipement equipement) {
        return new EquipementResume(equipement.id(), equipement.nom());
    }
}
