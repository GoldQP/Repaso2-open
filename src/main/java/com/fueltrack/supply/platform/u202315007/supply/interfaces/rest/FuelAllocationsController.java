package com.fueltrack.supply.platform.u202315007.supply.interfaces.rest;

import com.fueltrack.supply.platform.u202315007.shared.application.result.ApplicationError;
import com.fueltrack.supply.platform.u202315007.shared.application.result.Result;
import com.fueltrack.supply.platform.u202315007.shared.interfaces.rest.transform.ResponseEntityAssembler;
import com.fueltrack.supply.platform.u202315007.supply.application.commandservices.FuelAllocationCommandService;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelAllocation;
import com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.resources.CreateFuelAllocationResource;
import com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.transform.CreateFuelAllocationCommandFromResourceAssembler;
import com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.transform.FuelAllocationResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for fuel allocation operations.
 *
 * @author Gonzalo
 */
@RestController
@RequestMapping("/api/v1/fuel-allocations")
@RequiredArgsConstructor
@Tag(
        name = "Fuel Allocations",
        description = "Fuel allocation management"
)
public class FuelAllocationsController {

    private final FuelAllocationCommandService
            fuelAllocationCommandService;

    @PostMapping
    @Operation(
            summary = "Create a fuel allocation",
            description = "Registers a pending allocation and reserves its fuel tank"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Fuel allocation created"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Fuel tank not found"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Tank unavailable, unit mismatch or concurrency conflict"
            ),
            @ApiResponse(
                    responseCode = "422",
                    description = "Insufficient available volume"
            )
    })
    public ResponseEntity<?> createFuelAllocation(
            @Valid
            @RequestBody
            CreateFuelAllocationResource resource
    ) {
        var command =
                CreateFuelAllocationCommandFromResourceAssembler
                        .toCommandFromResource(resource);

        Result<FuelAllocation, ApplicationError> result =
                fuelAllocationCommandService.handle(command);

        return ResponseEntityAssembler
                .toResponseEntityFromResult(
                        result,
                        FuelAllocationResourceFromEntityAssembler
                                ::toResourceFromEntity,
                        HttpStatus.CREATED
                );
    }
}