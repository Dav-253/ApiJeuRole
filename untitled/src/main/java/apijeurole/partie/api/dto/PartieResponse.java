package apijeurole.partie.api.dto;

import jakarta.json.bind.annotation.JsonbNillable;

import java.util.List;

/**
 * Représentation d'une partie (P1, P2). {@code winnerHeroId} vaut null (et reste présent) tant que la partie
 * est en cours. Seuls le nom, le joueur, le niveau et les points de vie d'un héros sont montrés.
 */
@JsonbNillable
public record PartieResponse(
        String id,
        String lobbyId,
        String mode,
        String state,
        String winnerHeroId,
        List<HeroResponse> heroes) {

    public static final String MODE_CHACUN_POUR_SOI = "FREE_FOR_ALL";

    public record HeroResponse(String id, String name, String playerId, int level, HitPoints hitPoints) {}

    public record HitPoints(int current, int max) {}
}
