package com.fueltrack.supply.platform.u202315007.supply.domain.model.events;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.FuelVolume;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Event raised after a fuel allocation obtains its generated identifier.
 *
 * @author Gonzalo
 */
public record FuelAllocationCreatedEvent(
        Long tankId,
        Long allocationId,
        FuelVolume requestedVolume,
        LocalDateTime requestedAt
) {

    public FuelAllocationCreatedEvent {
        if (tankId == null || tankId <= 0) {
            throw new IllegalArgumentException(
                    "Tank id must be positive"
            );
        }

        if (allocationId == null || allocationId <= 0) {
            throw new IllegalArgumentException(
                    "Allocation id must be positive"
            );
        }

        Objects.requireNonNull(
                requestedVolume,
                "Requested volume is required"
        );

        Objects.requireNonNull(
                requestedAt,
                "Requested date is required"
        );
    }
}