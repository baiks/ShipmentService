package com.routing.shipment.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.routing.shipment.dtos.ShipmentRequest;
import com.routing.shipment.dtos.ShipmentResponse;
import com.routing.shipment.services.CarrierRoutingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShipmentController.class)
class ShipmentControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private CarrierRoutingService routingService;
    
    @Test
    void testCreateShipment() throws Exception {
        // Given
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-001")
                .carrier("UPS")
                .destination("New York, NY")
                .origin("Los Angeles, CA")
                .weight(5.0)
                .customerName("John Doe")
                .build();
        
        ShipmentResponse response = ShipmentResponse.builder()
                .shipmentId("SHP-001")
                .carrier("UPS")
                .status("SUCCESS")
                .trackingNumber("TRK-12345678")
                .deliveryChannel("REST")
                .message("Shipment processed successfully")
                .build();
        
        when(routingService.routeAndProcess(any(ShipmentRequest.class))).thenReturn(response);
        
        // When & Then
        mockMvc.perform(post("/api/shipments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shipmentId").value("SHP-001"))
                .andExpect(jsonPath("$.carrier").value("UPS"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.trackingNumber").value("TRK-12345678"))
                .andExpect(jsonPath("$.deliveryChannel").value("REST"));
    }
    
    @Test
    void testCreateShipmentValidationFailure() throws Exception {
        // Given - missing required fields
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-002")
                .build();
        
        // When & Then
        mockMvc.perform(post("/api/shipments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }
    
    @Test
    void testGetSupportedCarriers() throws Exception {
        // Given
        when(routingService.getSupportedCarriers()).thenReturn(Set.of("UPS", "DHL", "POSTNL"));
        
        // When & Then
        mockMvc.perform(get("/api/shipments/carriers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(3))
                .andExpect(jsonPath("$.supportedCarriers").isArray());
    }
    
    @Test
    void testHealthCheck() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/shipments/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Shipment Routing Service"));
    }
}