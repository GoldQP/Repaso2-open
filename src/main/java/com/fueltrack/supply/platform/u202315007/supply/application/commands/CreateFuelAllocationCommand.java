package com.fueltrack.supply.platform.u202315007.supply.application.commands;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.FuelVolume;

import java.time.LocalDateTime;

/**
 * Command for registering a new fuel allocation.
 *
 * @author Gonzalo
 */
public record CreateFuelAllocationCommand(
        Long tankId,
        String customerCode,
        FuelVolume requestedVolume,
        LocalDateTime requestedAt
) {
}