package com.routing.shipment.controllers;


import com.routing.shipment.dtos.ShipmentRequest;
import com.routing.shipment.dtos.ShipmentResponse;
import com.routing.shipment.services.CarrierRoutingService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

/**
 * REST controller for shipment operations.
 */
@Slf4j
@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {
    
    private final CarrierRoutingService routingService;
    
    public ShipmentController(CarrierRoutingService routingService) {
        this.routingService = routingService;
    }
    
    /**
     * Process a shipment request.
     * 
     * @param request the shipment request
     * @return shipment response with processing details
     */
    @PostMapping
    public ResponseEntity<ShipmentResponse> createShipment(@Valid @RequestBody ShipmentRequest request) {
        log.info("Received shipment request for carrier: {}", request.getCarrier());
        
        ShipmentResponse response = routingService.routeAndProcess(request);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get list of supported carriers.
     * 
     * @return set of carrier identifiers
     */
    @GetMapping("/carriers")
    public ResponseEntity<Map<String, Object>> getSupportedCarriers() {
        Set<String> carriers = routingService.getSupportedCarriers();
        
        return ResponseEntity.ok(Map.of(
                "supportedCarriers", carriers,
                "count", carriers.size()
        ));
    }
    
    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Shipment Routing Service"
        ));
    }
}