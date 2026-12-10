package apijeurole.combat.application;

import apijeurole.combat.domain.IssueAttaque;

import java.util.UUID;

public record AttaqueVue(
        UUID attaquantId,
        UUID cibleId,
        int jet,
        int totalAttaque,
        int classeArmureCible,
        IssueAttaque issue,
        int degats,
        int pvActuelsCible,
        int pvMaxCible,
        boolean cibleEliminee,
        int experienceGagnee,
        ObjetGagne objetGagne,
        boolean partieTerminee) {

    public record ObjetGagne(String id, String nom) {}
}
