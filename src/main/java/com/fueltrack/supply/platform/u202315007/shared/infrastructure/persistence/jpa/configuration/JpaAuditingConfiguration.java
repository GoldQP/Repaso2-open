package com.fueltrack.supply.platform.u202315007.shared.infrastructure.persistence.jpa.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Enables automatic persistence auditing.
 *
 * @author Gonzalo
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfiguration {
}