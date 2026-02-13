package com.routing.shipment.connectors;

import com.jcraft.jsch.*;
import com.routing.shipment.dtos.ShipmentRequest;
import com.routing.shipment.entities.Carrier;
import com.routing.shipment.entities.CarrierSftpConfig;
import com.routing.shipment.repos.CarrierRepository;
import com.routing.shipment.repos.CarrierSftpConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * SFTP-based carrier connector implementation.
 * Uses database configurations for each carrier (PostNL, DPD, etc.)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SftpCarrierConnector implements CarrierConnector {
    
    private static final DateTimeFormatter FILE_TIMESTAMP_FORMAT = 
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    
    private final CarrierRepository carrierRepository;
    private final CarrierSftpConfigRepository sftpConfigRepository;
    
    @Override
    public String send(String transformedData, ShipmentRequest request) {
        log.info("Sending shipment {} via SFTP to carrier: {}", 
            request.getShipmentId(), request.getCarrier());
        
        try {
            // Get carrier configuration from database
            Carrier carrier = carrierRepository.findByCarrierCodeAndIsActiveTrue(
                request.getCarrier().toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException(
                    "Carrier not found or inactive: " + request.getCarrier()));
            
            // Get SFTP configuration for this carrier
            CarrierSftpConfig sftpConfig = sftpConfigRepository
                .findByCarrierIdAndIsActiveTrue(carrier.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                    "No active SFTP configuration found for carrier: " + request.getCarrier()));
            
            // Generate file name
            String fileName = generateFileName(request, sftpConfig);
            
            // Upload to SFTP
            String trackingNumber = uploadToSftp(transformedData, fileName, sftpConfig, request);
            
            log.info("Successfully sent shipment {} via SFTP to {}. File: {}, Tracking: {}", 
                    request.getShipmentId(), carrier.getCarrierName(), fileName, trackingNumber);
            
            return trackingNumber;
            
        } catch (Exception e) {
            log.error("Failed to send shipment {} via SFTP to carrier {}", 
                request.getShipmentId(), request.getCarrier(), e);
            throw new RuntimeException("SFTP transmission failed: " + e.getMessage(), e);
        }
    }
    
    @Override
    public String getChannelType() {
        return "SFTP";
    }
    
    /**
     * Upload file to SFTP server using database configuration
     */
    private String uploadToSftp(String content, String fileName, 
                               CarrierSftpConfig config, ShipmentRequest request) {
        Session session = null;
        ChannelSftp channelSftp = null;
        
        try {
            JSch jsch = new JSch();
            
            // Setup authentication based on connection type
            if (config.getConnectionType() == CarrierSftpConfig.SftpConnectionType.PRIVATE_KEY ||
                config.getConnectionType() == CarrierSftpConfig.SftpConnectionType.PASSWORD_AND_KEY) {
                if (config.getPrivateKeyPath() != null) {
                    jsch.addIdentity(config.getPrivateKeyPath());
                }
            }
            
            // Create session
            session = jsch.getSession(config.getUsername(), config.getHost(), config.getPort());
            
            // Set password if using password authentication
            if (config.getConnectionType() == CarrierSftpConfig.SftpConnectionType.PASSWORD ||
                config.getConnectionType() == CarrierSftpConfig.SftpConnectionType.PASSWORD_AND_KEY) {
                session.setPassword(config.getPassword());
            }
            
            // Session configuration
            session.setConfig("StrictHostKeyChecking", "no");
            session.setTimeout(config.getConnectionTimeout());
            
            // Connect
            log.debug("Connecting to SFTP server: {}:{}", config.getHost(), config.getPort());
            session.connect();
            
            // Open SFTP channel
            channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect(config.getSessionTimeout());
            
            // Change to remote directory if specified
            if (config.getRemotePath() != null && !config.getRemotePath().isEmpty()) {
                channelSftp.cd(config.getRemotePath());
                log.debug("Changed to remote directory: {}", config.getRemotePath());
            }
            
            // Upload file
            byte[] fileContent = content.getBytes(StandardCharsets.UTF_8);
            ByteArrayInputStream inputStream = new ByteArrayInputStream(fileContent);
            
            log.debug("Uploading {} bytes to {}", fileContent.length, fileName);
            channelSftp.put(inputStream, fileName);
            
            log.info("Successfully uploaded file to SFTP: {}", fileName);
            
            // Generate tracking number
            return "SFTP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
        } catch (JSchException e) {
            log.error("SFTP connection error: {}", e.getMessage(), e);
            throw new RuntimeException("SFTP connection failed: " + e.getMessage(), e);
        } catch (SftpException e) {
            log.error("SFTP file transfer error: {}", e.getMessage(), e);
            throw new RuntimeException("SFTP file transfer failed: " + e.getMessage(), e);
        } finally {
            // Cleanup connections
            if (channelSftp != null && channelSftp.isConnected()) {
                channelSftp.disconnect();
            }
            if (session != null && session.isConnected()) {
                session.disconnect();
            }
        }
    }
    
    /**
     * Generate file name using pattern from configuration
     */
    private String generateFileName(ShipmentRequest request, CarrierSftpConfig config) {
        String timestamp = LocalDateTime.now().format(FILE_TIMESTAMP_FORMAT);
        
        // Use pattern from config if available
        if (config.getFileNamePattern() != null && !config.getFileNamePattern().isEmpty()) {
            return config.getFileNamePattern()
                .replace("{shipmentId}", request.getShipmentId())
                .replace("{timestamp}", timestamp)
                .replace("{carrier}", request.getCarrier().toUpperCase());
        }
        
        // Default pattern
        return String.format("%s_%s_%s.xml", 
                request.getCarrier().toUpperCase(),
                request.getShipmentId(),
                timestamp);
    }
    
    /**
     * Test SFTP connection for a carrier
     */
    public boolean testConnection(String carrierCode) {
        try {
            Carrier carrier = carrierRepository.findByCarrierCodeAndIsActiveTrue(
                carrierCode.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException(
                    "Carrier not found: " + carrierCode));
            
            CarrierSftpConfig config = sftpConfigRepository
                .findByCarrierIdAndIsActiveTrue(carrier.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                    "No SFTP config found for carrier: " + carrierCode));
            
            return testSftpConnection(config);
            
        } catch (Exception e) {
            log.error("Connection test failed for carrier: {}", carrierCode, e);
            return false;
        }
    }
    
    /**
     * Test SFTP connection
     */
    private boolean testSftpConnection(CarrierSftpConfig config) {
        Session session = null;
        ChannelSftp channelSftp = null;
        
        try {
            JSch jsch = new JSch();
            
            if (config.getConnectionType() == CarrierSftpConfig.SftpConnectionType.PRIVATE_KEY ||
                config.getConnectionType() == CarrierSftpConfig.SftpConnectionType.PASSWORD_AND_KEY) {
                if (config.getPrivateKeyPath() != null) {
                    jsch.addIdentity(config.getPrivateKeyPath());
                }
            }
            
            session = jsch.getSession(config.getUsername(), config.getHost(), config.getPort());
            
            if (config.getConnectionType() == CarrierSftpConfig.SftpConnectionType.PASSWORD ||
                config.getConnectionType() == CarrierSftpConfig.SftpConnectionType.PASSWORD_AND_KEY) {
                session.setPassword(config.getPassword());
            }
            
            session.setConfig("StrictHostKeyChecking", "no");
            session.setTimeout(config.getConnectionTimeout());
            session.connect();
            
            channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect(config.getSessionTimeout());
            
            log.info("SFTP connection test successful for {}:{}", config.getHost(), config.getPort());
            return true;
            
        } catch (Exception e) {
            log.error("SFTP connection test failed: {}", e.getMessage());
            return false;
        } finally {
            if (channelSftp != null && channelSftp.isConnected()) {
                channelSftp.disconnect();
            }
            if (session != null && session.isConnected()) {
                session.disconnect();
            }
        }
    }
}