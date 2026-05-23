package com.smartmeeting.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Enables JPA Auditing so {@code @CreatedDate} / {@code @LastModifiedDate}
 * fields on entities are populated automatically.
 */
@Configuration
@EnableJpaAuditing
@EnableJpaRepositories(basePackages = "com.smartmeeting.repository")
@EnableTransactionManagement
public class JpaConfig {
}
