package com.example.platform.shared.infrastructure.persistence.jpa.configuration.strategy;

import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

/**
 * Uses snake case for database objects and plural names for tables.
 *
 * @author Your Full Name
 */
public class SnakeCaseWithPluralizedTablePhysicalNamingStrategy
        extends CamelCaseToUnderscoresNamingStrategy {

    @Override
    public Identifier toPhysicalTableName(
            Identifier logicalName,
            JdbcEnvironment jdbcEnvironment
    ) {
        Identifier snakeCase = super.toPhysicalTableName(logicalName, jdbcEnvironment);
        return Identifier.toIdentifier(pluralize(snakeCase.getText()), snakeCase.isQuoted());
    }

    private static String pluralize(String name) {
        if (name.endsWith("s")) {
            return name;
        }
        if (name.endsWith("ch") || name.endsWith("sh") || name.endsWith("x") || name.endsWith("z")) {
            return name + "es";
        }
        if (name.endsWith("y") && name.length() > 1 && !isVowel(name.charAt(name.length() - 2))) {
            return name.substring(0, name.length() - 1) + "ies";
        }
        return name + "s";
    }

    private static boolean isVowel(char value) {
        return "aeiou".indexOf(Character.toLowerCase(value)) >= 0;
    }
}

