package com.routing.shipment.connectors;

import com.routing.shipment.dtos.ShipmentRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class RestCarrierConnectorTest {
    
    @Mock
    private RestTemplate restTemplate;
    
    private RestCarrierConnector connector;
    
    @BeforeEach
    void setUp() {
        connector = new RestCarrierConnector(restTemplate);
    }
    
    @Test
    void testGetChannelType() {
        assertEquals("REST", connector.getChannelType());
    }
    
    @Test
    void testSend() {
        // Given
        String transformedData = "{\"test\": \"data\"}";
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-001")
                .carrier("UPS")
                .destination("New York")
                .origin("Los Angeles")
                .weight(5.0)
                .build();
        
        // When
        String trackingNumber = connector.send(transformedData, request);
        
        // Then
        assertNotNull(trackingNumber);
        assertTrue(trackingNumber.startsWith("TRK-"));
        assertEquals(12, trackingNumber.length()); // TRK- + 8 chars
    }
    
    @Test
    void testSendGeneratesUniqueTrackingNumbers() {
        // Given
        String transformedData = "{\"test\": \"data\"}";
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-001")
                .carrier("UPS")
                .destination("New York")
                .origin("Los Angeles")
                .weight(5.0)
                .build();
        
        // When
        String tracking1 = connector.send(transformedData, request);
        String tracking2 = connector.send(transformedData, request);
        
        // Then
        assertNotEquals(tracking1, tracking2);
    }
}