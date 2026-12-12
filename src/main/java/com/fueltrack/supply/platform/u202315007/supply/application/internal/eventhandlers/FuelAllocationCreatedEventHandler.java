package com.fueltrack.supply.platform.u202315007.supply.application.internal.eventhandlers;

import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.FuelTankNotFoundException;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelTank;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.events.FuelAllocationCreatedEvent;
import com.fueltrack.supply.platform.u202315007.supply.domain.repositories.FuelTankRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Reserves the fuel tank when a fuel allocation is created.
 *
 * @author Gonzalo
 */
@Component
@RequiredArgsConstructor
public class FuelAllocationCreatedEventHandler {

    private final FuelTankRepository fuelTankRepository;

    @EventListener
    public void on(FuelAllocationCreatedEvent event) {
        FuelTank fuelTank = fuelTankRepository
                .findById(event.tankId())
                .orElseThrow(
                        () -> new FuelTankNotFoundException(
                                event.tankId()
                        )
                );

        if (
                Objects.equals(
                        fuelTank.getActiveAllocationId(),
                        event.allocationId()
                )
        ) {
            return;
        }

        fuelTank.allocate(
                event.allocationId(),
                event.requestedVolume()
        );

        fuelTankRepository.save(fuelTank);
    }
}