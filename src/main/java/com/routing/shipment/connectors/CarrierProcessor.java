package com.routing.shipment.connectors;


import com.routing.shipment.dtos.ShipmentRequest;
import com.routing.shipment.dtos.ShipmentResponse;

/**
 * Main interface for carrier processing.
 * Combines transformation and connectivity for complete carrier integration.
 */
public interface CarrierProcessor {
    
    /**
     * Processes a shipment request for a specific carrier.
     * This includes transformation and transmission.
     * 
     * @param request the shipment request
     * @return shipment response with processing details
     */
    ShipmentResponse process(ShipmentRequest request);
    
    /**
     * Returns the carrier identifier this processor handles.
     * 
     * @return carrier identifier
     */
    String getCarrierIdentifier();
    
    /**
     * Indicates if this processor can handle the given carrier.
     * 
     * @param carrier the carrier identifier
     * @return true if this processor can handle the carrier
     */
    default boolean supports(String carrier) {
        return getCarrierIdentifier().equalsIgnoreCase(carrier);
    }
}