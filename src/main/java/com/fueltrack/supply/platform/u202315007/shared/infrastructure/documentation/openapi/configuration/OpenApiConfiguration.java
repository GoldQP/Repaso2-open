package com.fueltrack.supply.platform.u202315007.shared.infrastructure.documentation.openapi.configuration;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configures the OpenAPI documentation for FuelTrack.
 *
 * @author Gonzalo
 */
@Configuration
public class OpenApiConfiguration {

    @Value("${spring.application.name}")
    private String applicationName;

    @Value("${documentation.application.description}")
    private String applicationDescription;

    @Value("${documentation.application.version}")
    private String applicationVersion;

    @Bean
    public OpenAPI fuelTrackOpenApi() {
        OpenAPI openApi = new OpenAPI();

        openApi.info(
                new Info()
                        .title(applicationName)
                        .description(applicationDescription)
                        .version(applicationVersion)
                        .contact(
                                new Contact()
                                        .name("Gonzalo")
                        )
                        .license(
                                new License()
                                        .name("Apache 2.0")
                                        .url(
                                                "https://www.apache.org/licenses/LICENSE-2.0.html"
                                        )
                        )
        );

        openApi.servers(
                List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description(
                                        "Local development environment"
                                )
                )
        );

        openApi.externalDocs(
                new ExternalDocumentation()
                        .description(
                                "FuelTrack API documentation"
                        )
        );

        return openApi;
    }
}