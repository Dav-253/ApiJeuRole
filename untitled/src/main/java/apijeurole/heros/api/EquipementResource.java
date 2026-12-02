package apijeurole.heros.api;

import apijeurole.heros.application.EquipementService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/** E1 : GET /equipment — E2 : GET /equipment/{equipmentId}. Toutes les routes demandent un jeton (filtre). */
@Path("/equipment")
@Produces(MediaType.APPLICATION_JSON)
public class EquipementResource {

    private final EquipementService equipementService;

    public EquipementResource(EquipementService equipementService) {
        this.equipementService = equipementService;
    }

    @GET
    public List<EquipementResponse> consulterCatalogue() {
        return equipementService.consulterCatalogue().stream().map(EquipementResponse::de).toList();
    }

    /** Un identifiant absent du catalogue donne 404 EQUIPMENT_NOT_FOUND. */
    @GET
    @Path("{equipmentId}")
    public EquipementResponse consulter(@PathParam("equipmentId") String equipmentId) {
        return EquipementResponse.de(equipementService.consulter(equipmentId));
    }
}