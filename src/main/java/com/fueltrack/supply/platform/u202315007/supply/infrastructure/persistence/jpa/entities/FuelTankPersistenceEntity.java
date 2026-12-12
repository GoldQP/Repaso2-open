package com.fueltrack.supply.platform.u202315007.supply.infrastructure.persistence.jpa.entities;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.valueobjects.VolumeUnit;
import com.fueltrack.supply.platform.u202315007.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * JPA persistence entity for fuel tanks.
 *
 * @author Gonzalo
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "fuel_tanks",
        indexes = @Index(
                name = "idx_fuel_tanks_tank_code",
                columnList = "tank_code",
                unique = true
        )
)
public class FuelTankPersistenceEntity
        extends AuditableAbstractPersistenceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tank_code", nullable = false, unique = true, length = 9)
    private String tankCode;

    @Column(name = "location_code", nullable = false, length = 50)
    private String locationCode;

    @Column(
            name = "available_volume_amount",
            nullable = false,
            precision = 15,
            scale = 2
    )
    private BigDecimal availableVolumeAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "available_volume_unit", nullable = false, length = 2)
    private VolumeUnit availableVolumeUnit;

    @Column(name = "active_allocation_id")
    private Long activeAllocationId;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;
}
