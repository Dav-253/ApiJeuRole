package apijeurole.partie.api;

import apijeurole.partie.api.dto.PartieResponse;
import apijeurole.partie.application.PartieOutput;

public class PartieResponseMapper {
    public PartieResponse toResponse(PartieOutput partie) {
        return new PartieResponse(
                partie.id().toString(),
                partie.lobbyId().toString(),
                PartieResponse.MODE_CHACUN_POUR_SOI,
                partie.terminee() ? "FINISHED" : "IN_PROGRESS",
                partie.gagnantHerosId() == null ? null : partie.gagnantHerosId().toString(),
                partie.heros().stream()
                        .map(h -> new PartieResponse.HeroResponse(h.id().toString(), h.nom(), h.joueurId().toString(),
                                h.niveau(), new PartieResponse.HitPoints(h.pvActuel(), h.pvMax())))
                        .toList());
    }
}
