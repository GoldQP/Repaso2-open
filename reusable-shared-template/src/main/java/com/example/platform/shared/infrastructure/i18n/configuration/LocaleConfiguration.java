package com.example.platform.shared.infrastructure.i18n.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

/**
 * Selects the response language from Accept-Language.
 *
 * @author Your Full Name
 */
@Configuration
public class LocaleConfiguration {

    @Bean
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setDefaultLocale(Locale.forLanguageTag("en-US"));
        resolver.setSupportedLocales(List.of(
                Locale.forLanguageTag("en-US"),
                Locale.forLanguageTag("es-PE"),
                Locale.ENGLISH,
                Locale.forLanguageTag("es")
        ));
        return resolver;
    }
}

