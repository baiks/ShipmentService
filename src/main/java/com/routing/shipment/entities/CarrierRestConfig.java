package com.routing.shipment.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * REST API configuration for carriers
 */
@Entity
@Table(name = "carrier_rest_configs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarrierRestConfig {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "carrier_id", nullable = false)
    private Long carrierId;
    
    @Column(name = "config_name", nullable = false)
    private String configName;
    
    @Column(name = "base_url", nullable = false, length = 500)
    private String baseUrl;
    
    @Column(name = "shipment_endpoint", length = 500)
    private String shipmentEndpoint;
    
    @Column(name = "tracking_endpoint", length = 500)
    private String trackingEndpoint;
    
    @Column(name = "auth_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private AuthType authType;
    
    @Column(name = "api_key", length = 500)
    private String apiKey;
    
    @Column(name = "auth_username")
    private String authUsername;
    
    @Column(name = "auth_password")
    private String authPassword; // Should be encrypted in production!
    
    @Column(name = "bearer_token", length = 1000)
    private String bearerToken;
    
    @Column(name = "oauth_client_id", length = 500)
    private String oauthClientId;
    
    @Column(name = "oauth_client_secret", length = 500)
    private String oauthClientSecret;
    
    @Column(name = "oauth_token_url", length = 500)
    private String oauthTokenUrl;
    
    @Column(name = "custom_headers", columnDefinition = "TEXT")
    private String customHeaders; // JSON format
    
    @Column(name = "timeout_seconds")
    private Integer timeoutSeconds = 30;
    
    @Column(name = "retry_attempts")
    private Integer retryAttempts = 3;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum AuthType {
        API_KEY,
        BEARER_TOKEN,
        BASIC,
        OAUTH2,
        NONE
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