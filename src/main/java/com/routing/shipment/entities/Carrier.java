package com.routing.shipment.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Carrier entity - represents shipping carriers (DHL, UPS, PostNL, etc.)
 */
@Entity
@Table(name = "carriers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Carrier {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "carrier_code", nullable = false, unique = true, length = 50)
    private String carrierCode; // DHL, UPS, POSTNL, DPD, etc.
    
    @Column(name = "carrier_name", nullable = false)
    private String carrierName;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "connection_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private ConnectionType connectionType;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "priority")
    private Integer priority = 100; // Lower number = higher priority
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum ConnectionType {
        REST_API,
        SFTP
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}