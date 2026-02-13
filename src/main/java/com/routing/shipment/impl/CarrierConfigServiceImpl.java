package com.routing.shipment.impl;

import com.routing.shipment.connectors.RestCarrierConnector;
import com.routing.shipment.connectors.SftpCarrierConnector;
import com.routing.shipment.entities.Carrier;
import com.routing.shipment.entities.CarrierRestConfig;
import com.routing.shipment.entities.CarrierSftpConfig;
import com.routing.shipment.repos.CarrierRepository;
import com.routing.shipment.repos.CarrierRestConfigRepository;
import com.routing.shipment.repos.CarrierSftpConfigRepository;
import com.routing.shipment.services.CarrierConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service implementation for managing carrier configurations
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CarrierConfigServiceImpl implements CarrierConfigService {

    private final CarrierRepository carrierRepository;
    private final CarrierRestConfigRepository restConfigRepository;
    private final CarrierSftpConfigRepository sftpConfigRepository;
    private final RestCarrierConnector restCarrierConnector;
    private final SftpCarrierConnector sftpCarrierConnector;

    // ==================== Carrier Management ====================

    @Override
    public Carrier createCarrier(Carrier carrier) {
        log.info("Creating carrier: {}", carrier.getCarrierCode());
        
        // Validate carrier code is unique
        if (carrierRepository.findByCarrierCode(carrier.getCarrierCode()).isPresent()) {
            throw new IllegalArgumentException(
                "Carrier with code " + carrier.getCarrierCode() + " already exists");
        }
        
        return carrierRepository.save(carrier);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Carrier> getAllCarriers() {
        log.debug("Fetching all carriers");
        return carrierRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Carrier getCarrierById(Long id) {
        log.debug("Fetching carrier by ID: {}", id);
        return carrierRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Carrier not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Carrier getCarrierByCode(String carrierCode) {
        log.debug("Fetching carrier by code: {}", carrierCode);
        return carrierRepository.findByCarrierCode(carrierCode.toUpperCase())
            .orElseThrow(() -> new IllegalArgumentException(
                "Carrier not found with code: " + carrierCode));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Carrier> getActiveCarriers() {
        log.debug("Fetching active carriers");
        return carrierRepository.findByIsActiveTrue();
    }

    @Override
    public Carrier updateCarrier(Long id, Carrier carrier) {
        log.info("Updating carrier ID: {}", id);
        
        Carrier existingCarrier = getCarrierById(id);
        
        // Update fields
        existingCarrier.setCarrierCode(carrier.getCarrierCode());
        existingCarrier.setCarrierName(carrier.getCarrierName());
        existingCarrier.setDescription(carrier.getDescription());
        existingCarrier.setConnectionType(carrier.getConnectionType());
        existingCarrier.setIsActive(carrier.getIsActive());
        existingCarrier.setPriority(carrier.getPriority());
        
        return carrierRepository.save(existingCarrier);
    }

    @Override
    public void deleteCarrier(Long id) {
        log.info("Deleting carrier ID: {}", id);
        
        if (!carrierRepository.existsById(id)) {
            throw new IllegalArgumentException("Carrier not found with ID: " + id);
        }
        
        carrierRepository.deleteById(id);
    }

    // ==================== REST Configuration Management ====================

    @Override
    public CarrierRestConfig createRestConfig(CarrierRestConfig config) {
        log.info("Creating REST config for carrier ID: {}", config.getCarrierId());
        
        // Validate carrier exists
        carrierRepository.findById(config.getCarrierId())
            .orElseThrow(() -> new IllegalArgumentException(
                "Carrier not found with ID: " + config.getCarrierId()));
        
        return restConfigRepository.save(config);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarrierRestConfig> getAllRestConfigs() {
        log.debug("Fetching all REST configurations");
        return restConfigRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public CarrierRestConfig getRestConfigById(Long id) {
        log.debug("Fetching REST config by ID: {}", id);
        return restConfigRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "REST configuration not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarrierRestConfig> getRestConfigsByCarrierId(Long carrierId) {
        log.debug("Fetching REST configs for carrier ID: {}", carrierId);
        
        // Validate carrier exists
        carrierRepository.findById(carrierId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Carrier not found with ID: " + carrierId));
        
        return restConfigRepository.findByCarrierId(carrierId);
    }

    @Override
    public CarrierRestConfig updateRestConfig(Long id, CarrierRestConfig config) {
        log.info("Updating REST config ID: {}", id);
        
        CarrierRestConfig existingConfig = getRestConfigById(id);
        
        // Update fields
        existingConfig.setCarrierId(config.getCarrierId());
        existingConfig.setConfigName(config.getConfigName());
        existingConfig.setBaseUrl(config.getBaseUrl());
        existingConfig.setShipmentEndpoint(config.getShipmentEndpoint());
        existingConfig.setTrackingEndpoint(config.getTrackingEndpoint());
        existingConfig.setAuthType(config.getAuthType());
        existingConfig.setApiKey(config.getApiKey());
        existingConfig.setAuthUsername(config.getAuthUsername());
        existingConfig.setAuthPassword(config.getAuthPassword());
        existingConfig.setBearerToken(config.getBearerToken());
        existingConfig.setOauthClientId(config.getOauthClientId());
        existingConfig.setOauthClientSecret(config.getOauthClientSecret());
        existingConfig.setOauthTokenUrl(config.getOauthTokenUrl());
        existingConfig.setCustomHeaders(config.getCustomHeaders());
        existingConfig.setTimeoutSeconds(config.getTimeoutSeconds());
        existingConfig.setRetryAttempts(config.getRetryAttempts());
        existingConfig.setIsActive(config.getIsActive());
        
        return restConfigRepository.save(existingConfig);
    }

    @Override
    public void deleteRestConfig(Long id) {
        log.info("Deleting REST config ID: {}", id);
        
        if (!restConfigRepository.existsById(id)) {
            throw new IllegalArgumentException("REST configuration not found with ID: " + id);
        }
        
        restConfigRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> testRestConnection(String carrierCode) {
        log.info("Testing REST connection for carrier: {}", carrierCode);
        
        Map<String, Object> result = new HashMap<>();
        result.put("carrierCode", carrierCode.toUpperCase());
        
        try {
            boolean success = restCarrierConnector.testConnection(carrierCode);
            result.put("success", success);
            result.put("message", success ? "Connection successful" : "Connection failed");
            result.put("connectionType", "REST_API");
            
        } catch (Exception e) {
            log.error("REST connection test failed for carrier: {}", carrierCode, e);
            result.put("success", false);
            result.put("message", "Connection test error: " + e.getMessage());
            result.put("error", e.getMessage());
        }
        
        return result;
    }

    // ==================== SFTP Configuration Management ====================

    @Override
    public CarrierSftpConfig createSftpConfig(CarrierSftpConfig config) {
        log.info("Creating SFTP config for carrier ID: {}", config.getCarrierId());
        
        // Validate carrier exists
        carrierRepository.findById(config.getCarrierId())
            .orElseThrow(() -> new IllegalArgumentException(
                "Carrier not found with ID: " + config.getCarrierId()));
        
        return sftpConfigRepository.save(config);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarrierSftpConfig> getAllSftpConfigs() {
        log.debug("Fetching all SFTP configurations");
        return sftpConfigRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public CarrierSftpConfig getSftpConfigById(Long id) {
        log.debug("Fetching SFTP config by ID: {}", id);
        return sftpConfigRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "SFTP configuration not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarrierSftpConfig> getSftpConfigsByCarrierId(Long carrierId) {
        log.debug("Fetching SFTP configs for carrier ID: {}", carrierId);
        
        // Validate carrier exists
        carrierRepository.findById(carrierId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Carrier not found with ID: " + carrierId));
        
        return sftpConfigRepository.findByCarrierId(carrierId);
    }

    @Override
    public CarrierSftpConfig updateSftpConfig(Long id, CarrierSftpConfig config) {
        log.info("Updating SFTP config ID: {}", id);
        
        CarrierSftpConfig existingConfig = getSftpConfigById(id);
        
        // Update fields
        existingConfig.setCarrierId(config.getCarrierId());
        existingConfig.setConfigName(config.getConfigName());
        existingConfig.setHost(config.getHost());
        existingConfig.setPort(config.getPort());
        existingConfig.setUsername(config.getUsername());
        existingConfig.setPassword(config.getPassword());
        existingConfig.setRemotePath(config.getRemotePath());
        existingConfig.setDownloadPath(config.getDownloadPath());
        existingConfig.setFileNamePattern(config.getFileNamePattern());
        existingConfig.setConnectionType(config.getConnectionType());
        existingConfig.setPrivateKeyPath(config.getPrivateKeyPath());
        existingConfig.setConnectionTimeout(config.getConnectionTimeout());
        existingConfig.setSessionTimeout(config.getSessionTimeout());
        existingConfig.setIsActive(config.getIsActive());
        
        return sftpConfigRepository.save(existingConfig);
    }

    @Override
    public void deleteSftpConfig(Long id) {
        log.info("Deleting SFTP config ID: {}", id);
        
        if (!sftpConfigRepository.existsById(id)) {
            throw new IllegalArgumentException("SFTP configuration not found with ID: " + id);
        }
        
        sftpConfigRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> testSftpConnection(String carrierCode) {
        log.info("Testing SFTP connection for carrier: {}", carrierCode);
        
        Map<String, Object> result = new HashMap<>();
        result.put("carrierCode", carrierCode.toUpperCase());
        
        try {
            boolean success = sftpCarrierConnector.testConnection(carrierCode);
            result.put("success", success);
            result.put("message", success ? "Connection successful" : "Connection failed");
            result.put("connectionType", "SFTP");
            
        } catch (Exception e) {
            log.error("SFTP connection test failed for carrier: {}", carrierCode, e);
            result.put("success", false);
            result.put("message", "Connection test error: " + e.getMessage());
            result.put("error", e.getMessage());
        }
        
        return result;
    }

    // ==================== Utility Methods ====================

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCarrierSummary(String carrierCode) {
        log.debug("Getting carrier summary for: {}", carrierCode);
        
        Carrier carrier = getCarrierByCode(carrierCode);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("carrier", carrier);
        
        // Check for REST configuration
        boolean hasRestConfig = restConfigRepository
            .findByCarrierIdAndIsActiveTrue(carrier.getId())
            .isPresent();
        summary.put("hasRestConfig", hasRestConfig);
        
        // Check for SFTP configuration
        boolean hasSftpConfig = sftpConfigRepository
            .findByCarrierIdAndIsActiveTrue(carrier.getId())
            .isPresent();
        summary.put("hasSftpConfig", hasSftpConfig);
        
        // Add configuration count
        long restConfigCount = restConfigRepository.findByCarrierId(carrier.getId()).size();
        long sftpConfigCount = sftpConfigRepository.findByCarrierId(carrier.getId()).size();
        summary.put("restConfigCount", restConfigCount);
        summary.put("sftpConfigCount", sftpConfigCount);
        
        // Check if carrier is properly configured
        boolean isConfigured = (carrier.getConnectionType() == Carrier.ConnectionType.REST_API && hasRestConfig) ||
                              (carrier.getConnectionType() == Carrier.ConnectionType.SFTP && hasSftpConfig);
        summary.put("isConfigured", isConfigured);
        
        return summary;
    }
}