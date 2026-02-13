package com.routing.shipment.transformers;


import com.routing.shipment.dtos.ShipmentRequest;

/**
 * Interface for transforming generic shipment data into carrier-specific format.
 * Each carrier implementation provides its own transformation logic.
 */
public interface CarrierTransformer {
    
    /**
     * Transforms the generic shipment request into carrier-specific format.
     * 
     * @param request the generic shipment request
     * @return JSON or XML string in carrier-specific format
     */
    String transform(ShipmentRequest request);
    
    /**
     * Returns the carrier identifier this transformer handles.
     * 
     * @return carrier identifier (e.g., "UPS", "DHL", "POSTNL")
     */
    String getCarrierIdentifier();
}