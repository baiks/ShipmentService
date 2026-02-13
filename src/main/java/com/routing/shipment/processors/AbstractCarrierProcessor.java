package com.routing.shipment.processors;


import com.routing.shipment.connectors.CarrierConnector;
import com.routing.shipment.connectors.CarrierProcessor;
import com.routing.shipment.dtos.ShipmentRequest;
import com.routing.shipment.dtos.ShipmentResponse;
import com.routing.shipment.transformers.CarrierTransformer;
import lombok.extern.slf4j.Slf4j;

/**
 * Abstract base class for carrier processors.
 * Implements the template method pattern for shipment processing.
 * Concrete implementations provide transformer and connector.
 */
@Slf4j
public abstract class AbstractCarrierProcessor implements CarrierProcessor {
    
    protected final CarrierTransformer transformer;
    protected final CarrierConnector connector;
    
    protected AbstractCarrierProcessor(CarrierTransformer transformer, CarrierConnector connector) {
        this.transformer = transformer;
        this.connector = connector;
    }
    
    @Override
    public ShipmentResponse process(ShipmentRequest request) {
        log.info("Processing shipment {} for carrier {}", 
                request.getShipmentId(), getCarrierIdentifier());
        
        try {
            // Step 1: Validate request
            validateRequest(request);
            
            // Step 2: Transform to carrier format
            String transformedData = transformer.transform(request);
            log.debug("Shipment {} transformed successfully", request.getShipmentId());
            
            // Step 3: Send via appropriate connector
            String trackingNumber = connector.send(transformedData, request);
            log.info("Shipment {} processed successfully. Tracking: {}", 
                    request.getShipmentId(), trackingNumber);
            
            // Step 4: Build response
            return buildSuccessResponse(request, transformedData, trackingNumber);
            
        } catch (Exception e) {
            log.error("Failed to process shipment {} for carrier {}", 
                    request.getShipmentId(), getCarrierIdentifier(), e);
            return buildErrorResponse(request, e);
        }
    }
    
    @Override
    public String getCarrierIdentifier() {
        return transformer.getCarrierIdentifier();
    }
    
    /**
     * Validates the shipment request.
     * Subclasses can override for carrier-specific validation.
     */
    protected void validateRequest(ShipmentRequest request) {
        if (request.getShipmentId() == null || request.getShipmentId().isBlank()) {
            throw new IllegalArgumentException("Shipment ID is required");
        }
        if (request.getWeight() == null || request.getWeight() <= 0) {
            throw new IllegalArgumentException("Valid weight is required");
        }
    }
    
    private ShipmentResponse buildSuccessResponse(ShipmentRequest request,
                                                  String transformedData,
                                                  String trackingNumber) {
        return ShipmentResponse.builder()
                .shipmentId(request.getShipmentId())
                .carrier(getCarrierIdentifier())
                .status("SUCCESS")
                .message("Shipment processed successfully")
                .trackingNumber(trackingNumber)
                .transformedContent(transformedData)
                .deliveryChannel(connector.getChannelType())
                .build();
    }
    
    private ShipmentResponse buildErrorResponse(ShipmentRequest request, Exception e) {
        return ShipmentResponse.builder()
                .shipmentId(request.getShipmentId())
                .carrier(getCarrierIdentifier())
                .status("FAILED")
                .message("Failed to process shipment: " + e.getMessage())
                .deliveryChannel(connector.getChannelType())
                .build();
    }
}