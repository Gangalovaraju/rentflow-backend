package com.rentflow.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "properties")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String tenantCode; // multi-tenant isolation

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private String address;

    private String city;
    private String state;
    private String zipCode;

    @Enumerated(EnumType.STRING)
    private PropertyType type; // APARTMENT, HOUSE, COMMERCIAL, VILLA

    private Integer totalUnits;
    private Integer availableUnits;

    @Column(precision = 12, scale = 2)
    private BigDecimal baseRent;

    @Enumerated(EnumType.STRING)
    private PropertyStatus status; // ACTIVE, INACTIVE, UNDER_MAINTENANCE

    private String imageUrl;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum PropertyType {
        APARTMENT, HOUSE, COMMERCIAL, VILLA, STUDIO
    }

    public enum PropertyStatus {
        ACTIVE, INACTIVE, UNDER_MAINTENANCE
    }
}
