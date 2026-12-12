package com.example.platform.shared.interfaces.rest.resources;

/**
 * Generic REST error contract.
 *
 * @author Your Full Name
 */
public record ErrorResource(int status, String message) {
}

