package apijeurole.partie.application;

import java.util.UUID;

/** {@code joueurId} est le joueur connecté : seuls les joueurs de la partie peuvent la consulter. */
public record ConsulterPartieQuery(UUID partieId, UUID joueurId) {}
