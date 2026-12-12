package com.fueltrack.supply.platform.u202315007.supply.application.internal.commandservices;

import com.fueltrack.supply.platform.u202315007.shared.application.result.ApplicationError;
import com.fueltrack.supply.platform.u202315007.shared.application.result.Result;
import com.fueltrack.supply.platform.u202315007.shared.infrastructure.events.DomainEventPublisher;
import com.fueltrack.supply.platform.u202315007.supply.application.commands.CreateFuelAllocationCommand;
import com.fueltrack.supply.platform.u202315007.supply.application.commandservices.FuelAllocationCommandService;
import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.FuelTankUnavailableException;
import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.FuelVolumeUnitMismatchException;
import com.fueltrack.supply.platform.u202315007.supply.domain.exceptions.InsufficientFuelVolumeException;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelAllocation;
import com.fueltrack.supply.platform.u202315007.supply.domain.model.aggregates.FuelTank;
import com.fueltrack.supply.platform.u202315007.supply.domain.repositories.FuelAllocationRepository;
import com.fueltrack.supply.platform.u202315007.supply.domain.repositories.FuelTankRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles the transactional registration of fuel allocations.
 *
 * @author Gonzalo
 */
@Service
@RequiredArgsConstructor
public class FuelAllocationCommandServiceImpl
        implements FuelAllocationCommandService {

    private final FuelTankRepository fuelTankRepository;
    private final FuelAllocationRepository fuelAllocationRepository;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    @Transactional
    public Result<FuelAllocation, ApplicationError> handle(
            CreateFuelAllocationCommand command
    ) {
        if (command == null) {
            return Result.failure(
                    ApplicationError.validationError(
                            "command",
                            "Command is required"
                    )
            );
        }

        FuelTank fuelTank = fuelTankRepository
                .findById(command.tankId())
                .orElse(null);

        if (fuelTank == null) {
            return Result.failure(
                    ApplicationError.notFound(
                            "FUEL_TANK",
                            String.valueOf(command.tankId())
                    )
            );
        }

        Result<FuelTank, ApplicationError> validationResult =
                validateTank(fuelTank, command);

        if (
                validationResult
                        instanceof Result.Failure<FuelTank, ApplicationError>
                        failure
        ) {
            return Result.failure(failure.error());
        }

        FuelAllocation fuelAllocation;

        try {
            fuelAllocation = new FuelAllocation(
                    command.tankId(),
                    command.customerCode(),
                    command.requestedVolume(),
                    command.requestedAt()
            );
        } catch (IllegalArgumentException exception) {
            return Result.failure(
                    ApplicationError.validationError(
                            "fuel allocation",
                            exception.getMessage()
                    )
            );
        }

        FuelAllocation savedAllocation =
                fuelAllocationRepository.save(fuelAllocation);

        savedAllocation.registerCreatedEvent();

        domainEventPublisher.publishAndClearEvents(
                savedAllocation
        );

        return Result.success(savedAllocation);
    }

    private Result<FuelTank, ApplicationError> validateTank(
            FuelTank fuelTank,
            CreateFuelAllocationCommand command
    ) {
        try {
            fuelTank.validateAllocation(
                    command.requestedVolume()
            );

            return Result.success(fuelTank);

        } catch (FuelTankUnavailableException exception) {
            return Result.failure(
                    ApplicationError.conflict(
                            "FUEL_TANK",
                            exception.getMessage()
                    )
            );

        } catch (FuelVolumeUnitMismatchException exception) {
            return Result.failure(
                    ApplicationError.conflict(
                            "FUEL_TANK",
                            exception.getMessage()
                    )
            );

        } catch (InsufficientFuelVolumeException exception) {
            return Result.failure(
                    ApplicationError.businessRuleViolation(
                            "AVAILABLE_VOLUME",
                            exception.getMessage()
                    )
            );

        } catch (IllegalArgumentException exception) {
            return Result.failure(
                    ApplicationError.validationError(
                            "requestedVolume",
                            exception.getMessage()
                    )
            );
        }
    }
}