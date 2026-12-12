package com.fueltrack.supply.platform.u202315007.shared.interfaces.rest.resources;

/**
 * REST representation of an API error.
 *
 * @author Gonzalo
 */
public record ErrorResource(
        int status,
        String message
) {
}
