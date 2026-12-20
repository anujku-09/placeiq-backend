package com.placeiq.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Enables Spring Data JPA auditing so {@code @CreatedDate} and {@code @LastModifiedDate}
 * fields on {@link com.placeiq.entity.BaseEntity} are maintained automatically on insert/update.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
