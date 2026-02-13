package com.routing.shipment.connectors;

import com.routing.shipment.dtos.ShipmentRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SftpCarrierConnectorTest {
    
    private SftpCarrierConnectorI connector;
    
    @BeforeEach
    void setUp() {
        connector = new SftpCarrierConnectorI();
    }
    
    @Test
    void testGetChannelType() {
        assertEquals("SFTP", connector.getChannelType());
    }
    
    @Test
    void testSend() {
        // Given
        String transformedData = "<?xml version=\"1.0\"?><shipment>data</shipment>";
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-NL-001")
                .carrier("POSTNL")
                .destination("Amsterdam")
                .origin("Rotterdam")
                .weight(3.0)
                .build();
        
        // When
        String trackingNumber = connector.send(transformedData, request);
        
        // Then
        assertNotNull(trackingNumber);
        assertTrue(trackingNumber.startsWith("SFTP-"));
        assertEquals(13, trackingNumber.length()); // SFTP- + 8 chars
    }
    
    @Test
    void testSendGeneratesUniqueTrackingNumbers() {
        // Given
        String transformedData = "<?xml version=\"1.0\"?><shipment>data</shipment>";
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-NL-001")
                .carrier("POSTNL")
                .destination("Amsterdam")
                .origin("Rotterdam")
                .weight(3.0)
                .build();
        
        // When
        String tracking1 = connector.send(transformedData, request);
        String tracking2 = connector.send(transformedData, request);
        
        // Then
        assertNotEquals(tracking1, tracking2);
    }
}