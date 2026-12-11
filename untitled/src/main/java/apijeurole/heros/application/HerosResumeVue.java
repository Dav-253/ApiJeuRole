package apijeurole.heros.application;

import java.util.UUID;

public record HerosResumeVue(UUID id, String nom, String espece, String classe, int niveau) {}
