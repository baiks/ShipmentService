package com.routing.shipment.connectors;


import com.routing.shipment.dtos.ShipmentRequest;

/**
 * Interface for carrier connectivity mechanisms (REST, SFTP, etc.).
 * Implementations handle the actual transmission of data to carriers.
 */
public interface CarrierConnector {
    
    /**
     * Sends the transformed shipment data to the carrier.
     * 
     * @param transformedData the carrier-specific formatted data
     * @param request the original shipment request for metadata
     * @return tracking number or confirmation identifier
     */
    String send(String transformedData, ShipmentRequest request);
    
    /**
     * Returns the delivery channel type (e.g., "REST", "SFTP").
     * 
     * @return delivery channel identifier
     */
    String getChannelType();
}