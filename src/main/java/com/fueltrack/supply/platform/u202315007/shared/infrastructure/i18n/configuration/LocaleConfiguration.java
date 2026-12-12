package com.fueltrack.supply.platform.u202315007.shared.infrastructure.i18n.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

/**
 * Resolves the response language from the Accept-Language header.
 *
 * @author Gonzalo
 */
@Configuration
public class LocaleConfiguration {

    private static final Locale ENGLISH_US =
            Locale.forLanguageTag("en-US");

    private static final Locale SPANISH_PERU =
            Locale.forLanguageTag("es-PE");

    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver =
                new AcceptHeaderLocaleResolver();

        resolver.setDefaultLocale(ENGLISH_US);

        resolver.setSupportedLocales(
                List.of(
                        ENGLISH_US,
                        SPANISH_PERU,
                        Locale.ENGLISH,
                        Locale.forLanguageTag("es")
                )
        );

        return resolver;
    }
}