package com.routing.shipment.transformers;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.routing.shipment.dtos.ShipmentRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

class UpsCarrierTransformerTest {
    
    private UpsCarrierTransformer transformer;
    private ObjectMapper objectMapper;
    
    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        transformer = new UpsCarrierTransformer(objectMapper);
    }
    
    @Test
    void testGetCarrierIdentifier() {
        assertEquals("UPS", transformer.getCarrierIdentifier());
    }
    
    @Test
    void testTransform() throws Exception {
        // Given
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-001")
                .carrier("UPS")
                .destination("New York, NY")
                .origin("Los Angeles, CA")
                .weight(5.5)
                .customerName("John Doe")
                .specialInstructions("Handle with care")
                .build();
        
        // When
        String result = transformer.transform(request);
        
        // Then
        assertNotNull(result);
        JsonNode json = objectMapper.readTree(result);
        
        assertTrue(json.has("UPSShipment"));
        JsonNode shipment = json.get("UPSShipment");
        
        assertEquals("SHP-001", shipment.get("ShipmentNumber").asText());
        assertEquals("UPS_GROUND", shipment.get("Service").asText());
        assertEquals("New York, NY", shipment.get("ShipTo").get("Address").asText());
        assertEquals("John Doe", shipment.get("ShipTo").get("n").asText());
        assertEquals(5.5, shipment.get("Package").get("Weight").get("Value").asDouble());
        assertEquals("Handle with care", shipment.get("Package").get("SpecialInstructions").asText());
    }
    
    @Test
    void testTransformWithoutSpecialInstructions() throws Exception {
        // Given
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-002")
                .carrier("UPS")
                .destination("Boston, MA")
                .origin("Chicago, IL")
                .weight(2.0)
                .customerName("Jane Smith")
                .build();
        
        // When
        String result = transformer.transform(request);
        
        // Then
        assertNotNull(result);
        JsonNode json = objectMapper.readTree(result);
        JsonNode shipment = json.get("UPSShipment");
        
        assertFalse(shipment.get("Package").has("SpecialInstructions"));
    }
}