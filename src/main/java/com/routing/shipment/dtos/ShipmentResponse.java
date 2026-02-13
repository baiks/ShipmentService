package com.routing.shipment.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents the response after processing a shipment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentResponse {
    
    private String shipmentId;
    private String carrier;
    private String status;
    private String message;
    private String trackingNumber;
    private String transformedContent;
    private String deliveryChannel;
}