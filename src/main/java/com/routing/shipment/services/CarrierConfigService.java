package com.routing.shipment.services;


import com.routing.shipment.entities.Carrier;
import com.routing.shipment.entities.CarrierRestConfig;
import com.routing.shipment.entities.CarrierSftpConfig;

import java.util.List;
import java.util.Map;

/**
 * Service interface for managing carrier configurations
 */
public interface CarrierConfigService {
    
    // ==================== Carrier Management ====================
    
    /**
     * Create a new carrier
     */
    Carrier createCarrier(Carrier carrier);
    
    /**
     * Get all carriers
     */
    List<Carrier> getAllCarriers();
    
    /**
     * Get carrier by ID
     */
    Carrier getCarrierById(Long id);
    
    /**
     * Get carrier by code (DHL, UPS, etc.)
     */
    Carrier getCarrierByCode(String carrierCode);
    
    /**
     * Get all active carriers
     */
    List<Carrier> getActiveCarriers();
    
    /**
     * Update carrier
     */
    Carrier updateCarrier(Long id, Carrier carrier);
    
    /**
     * Delete carrier
     */
    void deleteCarrier(Long id);
    
    // ==================== REST Configuration Management ====================
    
    /**
     * Create REST API configuration
     */
    CarrierRestConfig createRestConfig(CarrierRestConfig config);
    
    /**
     * Get all REST configurations
     */
    List<CarrierRestConfig> getAllRestConfigs();
    
    /**
     * Get REST configuration by ID
     */
    CarrierRestConfig getRestConfigById(Long id);
    
    /**
     * Get REST configurations for a carrier
     */
    List<CarrierRestConfig> getRestConfigsByCarrierId(Long carrierId);
    
    /**
     * Update REST configuration
     */
    CarrierRestConfig updateRestConfig(Long id, CarrierRestConfig config);
    
    /**
     * Delete REST configuration
     */
    void deleteRestConfig(Long id);
    
    /**
     * Test REST API connection for a carrier
     */
    Map<String, Object> testRestConnection(String carrierCode);
    
    // ==================== SFTP Configuration Management ====================
    
    /**
     * Create SFTP configuration
     */
    CarrierSftpConfig createSftpConfig(CarrierSftpConfig config);
    
    /**
     * Get all SFTP configurations
     */
    List<CarrierSftpConfig> getAllSftpConfigs();
    
    /**
     * Get SFTP configuration by ID
     */
    CarrierSftpConfig getSftpConfigById(Long id);
    
    /**
     * Get SFTP configurations for a carrier
     */
    List<CarrierSftpConfig> getSftpConfigsByCarrierId(Long carrierId);
    
    /**
     * Update SFTP configuration
     */
    CarrierSftpConfig updateSftpConfig(Long id, CarrierSftpConfig config);
    
    /**
     * Delete SFTP configuration
     */
    void deleteSftpConfig(Long id);
    
    /**
     * Test SFTP connection for a carrier
     */
    Map<String, Object> testSftpConnection(String carrierCode);
    
    // ==================== Utility Methods ====================
    
    /**
     * Get carrier summary including configuration status
     */
    Map<String, Object> getCarrierSummary(String carrierCode);
}