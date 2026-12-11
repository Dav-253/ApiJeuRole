package apijeurole.heros.api;

import apijeurole.heros.api.dto.EquipementResponse;
import apijeurole.heros.application.EquipementService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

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

    @GET
    @Path("{equipmentId}")
    public EquipementResponse consulter(@PathParam("equipmentId") String equipmentId) {
        return EquipementResponse.de(equipementService.consulter(equipmentId));
    }
}
