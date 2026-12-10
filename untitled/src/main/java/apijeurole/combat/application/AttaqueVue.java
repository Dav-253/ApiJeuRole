package apijeurole.combat.application;

import apijeurole.combat.domain.IssueAttaque;
import apijeurole.heros.domain.equipement.Equipement;

import java.util.UUID;

/** Tout ce que le joueur apprend d'une attaque (H9). {@code objetGagne} est null sans potion gagnée. */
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
        Equipement objetGagne,
        boolean partieTerminee) {}