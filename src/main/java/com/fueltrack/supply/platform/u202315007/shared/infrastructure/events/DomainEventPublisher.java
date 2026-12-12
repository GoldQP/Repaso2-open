package com.fueltrack.supply.platform.u202315007.shared.infrastructure.events;

import com.fueltrack.supply.platform.u202315007.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Publishes and clears events registered by domain aggregates.
 *
 * @author Gonzalo
 */
@Component
@RequiredArgsConstructor
public class DomainEventPublisher {

    private final ApplicationEventPublisher
            applicationEventPublisher;

    public <
            T extends AbstractDomainAggregateRoot<T>
            > void publishAndClearEvents(T aggregate) {

        if (aggregate == null) {
            return;
        }

        aggregate
                .domainEvents()
                .forEach(
                        applicationEventPublisher::publishEvent
                );

        aggregate.clearDomainEvents();
    }
}