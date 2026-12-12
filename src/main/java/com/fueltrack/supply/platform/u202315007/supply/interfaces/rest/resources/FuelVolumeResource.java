package com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.resources;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.VolumeUnit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * REST representation of a fuel volume.
 *
 * @author Gonzalo
 */
public record FuelVolumeResource(

        @NotNull
        @DecimalMin(
                value = "0.0",
                inclusive = false
        )
        BigDecimal amount,

        @NotNull
        VolumeUnit unit
) {
}