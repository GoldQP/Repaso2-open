package com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.entities;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.VolumeUnit;
import com.fueltrack.supply.platform.u202315007.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.enums.AllocationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * JPA persistence entity for fuel allocations.
 *
 * @author Gonzalo
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "fuel_allocations",
        indexes = @Index(
                name = "idx_fuel_allocations_tank_id",
                columnList = "tank_id"
        )
)
public class FuelAllocationPersistenceEntity
        extends AuditableAbstractPersistenceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tank_id", nullable = false)
    private Long tankId;

    @Column(name = "customer_code", nullable = false, length = 6)
    private String customerCode;

    @Column(
            name = "requested_volume_amount",
            nullable = false,
            precision = 15,
            scale = 2
    )
    private BigDecimal requestedVolumeAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "requested_volume_unit", nullable = false, length = 2)
    private VolumeUnit requestedVolumeUnit;

    @Enumerated(EnumType.STRING)
    @Column(name = "allocation_status", nullable = false, length = 20)
    private AllocationStatus allocationStatus;

    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;
}
