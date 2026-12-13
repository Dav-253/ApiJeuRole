package apijeurole.combat.application;

import java.util.UUID;

public record FuiteVue(UUID herosId, UUID partieId, boolean partieTerminee, UUID gagnantHerosId) {}
