package com.example.platform.shared.infrastructure.events;

import com.example.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Publishes registered domain events synchronously.
 *
 * @author Your Full Name
 */
@Component
@RequiredArgsConstructor
public class DomainEventPublisher {

    private final ApplicationEventPublisher publisher;

    public <T extends AbstractDomainAggregateRoot<T>> void publishAndClearEvents(T aggregate) {
        aggregate.domainEvents().forEach(publisher::publishEvent);
        aggregate.clearDomainEvents();
    }
}

