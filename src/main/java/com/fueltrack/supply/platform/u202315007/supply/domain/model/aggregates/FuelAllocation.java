package com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.FuelVolume;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.enums.AllocationStatus;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.events.FuelAllocationCreatedEvent;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;

/**
 * Aggregate that represents a customer's request for fuel allocation.
 *
 * @author Gonzalo
 */
@Getter
public class FuelAllocation
        extends AbstractDomainAggregateRoot<FuelAllocation> {

    private static final String CUSTOMER_CODE_PATTERN =
            "^[A-Z]{3}\\d{3}$";

    private static final ZoneId LIMA_ZONE =
            ZoneId.of("America/Lima");

    private final Long id;
    private final Long tankId;
    private final String customerCode;
    private final FuelVolume requestedVolume;
    private final AllocationStatus allocationStatus;
    private final LocalDateTime requestedAt;

    public FuelAllocation(
            Long tankId,
            String customerCode,
            FuelVolume requestedVolume,
            LocalDateTime requestedAt
    ) {
        this(
                null,
                tankId,
                customerCode,
                requestedVolume,
                AllocationStatus.PENDING,
                requestedAt
        );
    }

    private FuelAllocation(
            Long id,
            Long tankId,
            String customerCode,
            FuelVolume requestedVolume,
            AllocationStatus allocationStatus,
            LocalDateTime requestedAt
    ) {
        this.id = validateOptionalId(id);
        this.tankId = validateTankId(tankId);
        this.customerCode =
                validateCustomerCode(customerCode);

        this.requestedVolume = Objects.requireNonNull(
                requestedVolume,
                "Requested volume is required"
        );

        if (requestedVolume.amount().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Requested volume must be greater than zero"
            );
        }

        this.allocationStatus = Objects.requireNonNull(
                allocationStatus,
                "Allocation status is required"
        );

        this.requestedAt =
                validateRequestedAt(requestedAt);
    }

    public static FuelAllocation reconstitute(
            Long id,
            Long tankId,
            String customerCode,
            FuelVolume requestedVolume,
            AllocationStatus allocationStatus,
            LocalDateTime requestedAt
    ) {
        if (id == null) {
            throw new IllegalArgumentException(
                    "Fuel allocation id is required"
            );
        }

        return new FuelAllocation(
                id,
                tankId,
                customerCode,
                requestedVolume,
                allocationStatus,
                requestedAt
        );
    }

    public void registerCreatedEvent() {
        if (id == null) {
            throw new IllegalStateException(
                    "The allocation must be persisted before publishing its event"
            );
        }

        registerDomainEvent(
                new FuelAllocationCreatedEvent(
                        tankId,
                        id,
                        requestedVolume,
                        requestedAt
                )
        );
    }

    private static Long validateOptionalId(Long id) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException(
                    "Identifier must be positive"
            );
        }

        return id;
    }

    private static Long validateTankId(Long tankId) {
        if (tankId == null || tankId <= 0) {
            throw new IllegalArgumentException(
                    "Tank id must be positive"
            );
        }

        return tankId;
    }

    private static String validateCustomerCode(
            String customerCode
    ) {
        if (
                customerCode == null ||
                        !customerCode.matches(CUSTOMER_CODE_PATTERN)
        ) {
            throw new IllegalArgumentException(
                    "Customer code must contain three uppercase letters and three digits"
            );
        }

        return customerCode;
    }

    private static LocalDateTime validateRequestedAt(
            LocalDateTime requestedAt
    ) {
        Objects.requireNonNull(
                requestedAt,
                "Requested date is required"
        );

        LocalDateTime now =
                LocalDateTime.now(LIMA_ZONE);

        if (requestedAt.isAfter(now)) {
            throw new IllegalArgumentException(
                    "Requested date cannot be in the future"
            );
        }

        return requestedAt;
    }
}