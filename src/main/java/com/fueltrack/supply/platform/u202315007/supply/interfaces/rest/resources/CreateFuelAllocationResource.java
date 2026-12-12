package com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.resources;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

/**
 * Request resource for registering a fuel allocation.
 *
 * @author Gonzalo
 */
public record CreateFuelAllocationResource(

        @NotNull
        @Positive
        Long tankId,

        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}\\d{3}$")
        String customerCode,

        @NotNull
        @Valid
        FuelVolumeResource requestedVolume,

        @NotNull
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime requestedAt
) {
}