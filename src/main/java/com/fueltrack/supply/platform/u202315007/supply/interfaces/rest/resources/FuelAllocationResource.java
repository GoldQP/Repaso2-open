package com.fueltrack.supply.platform.u202315007.supply.interfaces.rest.resources;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.enums.AllocationStatus;

import java.time.LocalDateTime;

/**
 * REST representation of a fuel allocation.
 *
 * @author Gonzalo
 */
public record FuelAllocationResource(
        Long id,
        Long tankId,
        String customerCode,
        FuelVolumeResource requestedVolume,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime requestedAt,

        AllocationStatus allocationStatus
) {
}
