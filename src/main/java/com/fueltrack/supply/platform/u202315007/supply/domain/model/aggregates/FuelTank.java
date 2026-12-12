package com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.FuelVolume;
import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.FuelTankUnavailableException;
import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.FuelVolumeUnitMismatchException;
import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.InsufficientFuelVolumeException;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.enums.TankStatus;
import lombok.Getter;

import java.util.Objects;

/**
 * Aggregate that represents a fuel tank and controls its allocation.
 *
 * @author Gonzalo
 */
@Getter
public class FuelTank {

    private static final String TANK_CODE_PATTERN = "^FT-\\d{6}$";

    private final Long id;
    private final String tankCode;
    private final String locationCode;

    private FuelVolume availableVolume;
    private Long activeAllocationId;

    public FuelTank(
            String tankCode,
            String locationCode,
            FuelVolume availableVolume
    ) {
        this(
                null,
                tankCode,
                locationCode,
                availableVolume,
                null
        );
    }

    private FuelTank(
            Long id,
            String tankCode,
            String locationCode,
            FuelVolume availableVolume,
            Long activeAllocationId
    ) {
        this.id = validateOptionalId(id);
        this.tankCode = validateTankCode(tankCode);
        this.locationCode = validateLocationCode(locationCode);

        this.availableVolume = Objects.requireNonNull(
                availableVolume,
                "Available volume is required"
        );

        this.activeAllocationId =
                validateOptionalId(activeAllocationId);
    }

    public static FuelTank reconstitute(
            Long id,
            String tankCode,
            String locationCode,
            FuelVolume availableVolume,
            Long activeAllocationId
    ) {
        if (id == null) {
            throw new IllegalArgumentException(
                    "Fuel tank id is required"
            );
        }

        return new FuelTank(
                id,
                tankCode,
                locationCode,
                availableVolume,
                activeAllocationId
        );
    }

    public TankStatus calculateStatus() {
        boolean hasAvailableVolume =
                availableVolume.amount().signum() > 0;

        return hasAvailableVolume && activeAllocationId == null
                ? TankStatus.AVAILABLE
                : TankStatus.UNAVAILABLE;
    }

    public boolean isEligibleForAllocation() {
        return calculateStatus() == TankStatus.AVAILABLE;
    }

    public void validateAllocation(
            FuelVolume requestedVolume
    ) {
        Objects.requireNonNull(
                requestedVolume,
                "Requested volume is required"
        );

        if (!isEligibleForAllocation()) {
            throw new FuelTankUnavailableException(id);
        }

        if (
                availableVolume.unit() !=
                        requestedVolume.unit()
        ) {
            throw new FuelVolumeUnitMismatchException(
                    availableVolume.unit().name(),
                    requestedVolume.unit().name()
            );
        }

        if (
                requestedVolume.amount()
                        .compareTo(availableVolume.amount()) > 0
        ) {
            throw new InsufficientFuelVolumeException(
                    requestedVolume.amount(),
                    availableVolume.amount()
            );
        }
    }

    public void allocate(
            Long allocationId,
            FuelVolume requestedVolume
    ) {
        if (allocationId == null || allocationId <= 0) {
            throw new IllegalArgumentException(
                    "Allocation id must be positive"
            );
        }

        validateAllocation(requestedVolume);

        availableVolume =
                availableVolume.subtract(requestedVolume);

        activeAllocationId = allocationId;
    }

    private static Long validateOptionalId(Long id) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException(
                    "Identifier must be positive"
            );
        }

        return id;
    }

    private static String validateTankCode(
            String tankCode
    ) {
        if (
                tankCode == null ||
                        !tankCode.matches(TANK_CODE_PATTERN)
        ) {
            throw new IllegalArgumentException(
                    "Tank code must follow the format FT-XXXXXX"
            );
        }

        return tankCode;
    }

    private static String validateLocationCode(
            String locationCode
    ) {
        if (
                locationCode == null ||
                        locationCode.isBlank()
        ) {
            throw new IllegalArgumentException(
                    "Location code is required"
            );
        }

        return locationCode;
    }
}