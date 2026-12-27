package com.lexical.spark.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * One-time recovery for the original V10 content seed.
 *
 * MySQL records a failed migration in schema history even when its first INSERT
 * is rejected. V10 originally depended on a rating default that some legacy
 * schemas did not have. It is now fixed, so this narrowly removes only that
 * known failed history record and retries. Other migration failures stay
 * blocked and visible instead of being silently repaired.
 */
@Configuration
public class FlywayRecoveryConfig {
    private static final Logger log = LoggerFactory.getLogger(FlywayRecoveryConfig.class);
    private static final String RECOVERABLE_VERSION = "10";

    @Bean
    FlywayMigrationStrategy lexicalFlywayMigrationStrategy() {
        return flyway -> {
            if (hasKnownFailedV10(flyway)) {
                log.warn("Repairing only the known failed Flyway V10 story-seed migration before retrying it");
                flyway.repair();
            }
            flyway.migrate();
        };
    }

    private boolean hasKnownFailedV10(Flyway flyway) {
        for (MigrationInfo migration : flyway.info().all()) {
            if (migration.getVersion() != null
                    && RECOVERABLE_VERSION.equals(migration.getVersion().getVersion())
                    && migration.getState() == MigrationState.FAILED) {
                return true;
            }
        }
        return false;
    }
}
