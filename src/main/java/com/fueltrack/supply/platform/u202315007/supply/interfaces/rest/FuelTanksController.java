package com.fueltrack.supply.platform.u202315007.supply.interfaces.rest;

import com.fueltrack.supply.platform.u202315007.supply.application.queries.GetAllFuelTanksQuery;
import com.fueltrack.supply.platform.u202315007.supply.application.queryservices.FuelTankQueryService;
import com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.resources.FuelTankResource;
import com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.transform.FuelTankResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for fuel tank queries.
 *
 * @author Gonzalo
 */
@RestController
@RequestMapping("/api/v1/fuel-tanks")
@RequiredArgsConstructor
@Tag(
        name = "Fuel Tanks",
        description = "Fuel tank queries"
)
public class FuelTanksController {

    private final FuelTankQueryService
            fuelTankQueryService;

    @GetMapping
    @Operation(
            summary = "Get all fuel tanks",
            description = "Returns all tanks with their calculated status"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Fuel tanks retrieved successfully"
            )
    })
    public ResponseEntity<List<FuelTankResource>>
    getAllFuelTanks() {
        var query = new GetAllFuelTanksQuery();

        List<FuelTankResource> resources =
                fuelTankQueryService
                        .handle(query)
                        .stream()
                        .map(
                                FuelTankResourceFromEntityAssembler
                                        ::toResourceFromEntity
                        )
                        .toList();

        return ResponseEntity.ok(resources);
    }
}