package com.routing.shipment.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * SFTP configuration for carriers
 */
@Entity
@Table(name = "carrier_sftp_configs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarrierSftpConfig {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "carrier_id", nullable = false)
    private Long carrierId;
    
    @Column(name = "config_name", nullable = false)
    private String configName;
    
    @Column(name = "host", nullable = false)
    private String host;
    
    @Column(name = "port", nullable = false)
    private Integer port = 22;
    
    @Column(name = "username", nullable = false)
    private String username;
    
    @Column(name = "password")
    private String password;
    
    @Column(name = "remote_path", length = 500)
    private String remotePath;
    
    @Column(name = "download_path", length = 500)
    private String downloadPath;
    
    @Column(name = "file_name_pattern")
    private String fileNamePattern;
    
    @Column(name = "connection_type", length = 50)
    @Enumerated(EnumType.STRING)
    private SftpConnectionType connectionType = SftpConnectionType.PASSWORD;
    
    @Column(name = "private_key_path", length = 500)
    private String privateKeyPath;
    
    @Column(name = "connection_timeout")
    private Integer connectionTimeout = 30000; // milliseconds
    
    @Column(name = "session_timeout")
    private Integer sessionTimeout = 60000; // milliseconds
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum SftpConnectionType {
        PASSWORD,
        PRIVATE_KEY,
        PASSWORD_AND_KEY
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