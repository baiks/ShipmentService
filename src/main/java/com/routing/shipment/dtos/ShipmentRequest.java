package com.routing.shipment.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents an incoming shipment request.
 * Contains minimal data that will be transformed based on carrier requirements.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentRequest {
    
    @NotBlank(message = "Shipment ID is required")
    private String shipmentId;
    
    @NotBlank(message = "Carrier identifier is required")
    private String carrier;
    
    @NotBlank(message = "Destination is required")
    private String destination;
    
    @Positive(message = "Weight must be positive")
    @NotNull(message = "Weight is required")
    private Double weight;
    
    @NotBlank(message = "Origin is required")
    private String origin;
    
    private String customerName;
    
    private String specialInstructions;
}