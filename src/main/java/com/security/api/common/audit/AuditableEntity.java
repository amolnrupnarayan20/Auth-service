package com.security.api.common.audit;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Optional;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditableEntity {

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    protected String createdBy;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    protected LocalDateTime createdAt;

    @LastModifiedBy
    @Column(name = "modified_by")
    protected String modifiedBy;

    @LastModifiedDate
    @Column(name = "modified_at")
    protected LocalDateTime modifiedAt;


    /**
     * Embedded auditing config class that
     * enables JPA auditing and provides AuditorAware bean
     */
    @Configuration
    @EnableJpaAuditing(auditorAwareRef = "auditorAware")
    public static class AuditingConfiguration {
        @Bean(name = "auditorAware")
        public AuditorAware<String> auditorAware() {
            return () -> {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                return (auth != null && auth.isAuthenticated())
                        ? Optional.of(auth.getName())
                        : Optional.of("system");
            };
        }
    }
}