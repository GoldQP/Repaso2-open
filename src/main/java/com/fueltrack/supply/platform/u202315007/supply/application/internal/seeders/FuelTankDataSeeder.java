package com.fueltrack.supply.platform.u202315007.supply.application.internal.seeders;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.FuelVolume;
import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.VolumeUnit;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelTank;
import com.fueltrack.supply.platform.u202315007.supply.domain.repositories.FuelTankRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Creates the initial fuel tanks when the database is empty.
 *
 * @author Gonzalo
 */
@Component
@RequiredArgsConstructor
public class FuelTankDataSeeder {

    private final FuelTankRepository fuelTankRepository;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedFuelTanks() {
        if (fuelTankRepository.count() > 0) {
            return;
        }

        saveTank(
                "FT-530001",
                "LIM01",
                "15000",
                VolumeUnit.L
        );

        saveTank(
                "FT-530002",
                "LIM02",
                "42.5",
                VolumeUnit.M3
        );

        saveTank(
                "FT-530003",
                "LIM03",
                "0",
                VolumeUnit.L
        );

        saveTank(
                "FT-530004",
                "LIM04",
                "7850.75",
                VolumeUnit.L
        );
    }

    private void saveTank(
            String tankCode,
            String locationCode,
            String amount,
            VolumeUnit unit
    ) {
        FuelVolume volume = new FuelVolume(
                new BigDecimal(amount),
                unit
        );

        FuelTank fuelTank = new FuelTank(
                tankCode,
                locationCode,
                volume
        );

        fuelTankRepository.save(fuelTank);
    }
}