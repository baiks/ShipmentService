package com.routing.shipment.transformers;


import com.routing.shipment.dtos.ShipmentRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PostnlCarrierTransformerTest {
    
    private PostnlCarrierTransformer transformer;
    
    @BeforeEach
    void setUp() {
        transformer = new PostnlCarrierTransformer();
    }
    
    @Test
    void testGetCarrierIdentifier() {
        assertEquals("POSTNL", transformer.getCarrierIdentifier());
    }
    
    @Test
    void testTransform() {
        // Given
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-NL-001")
                .carrier("POSTNL")
                .destination("Amsterdam, Netherlands")
                .origin("Rotterdam, Netherlands")
                .weight(3.2)
                .customerName("Jan de Vries")
                .specialInstructions("Deliver before 5 PM")
                .build();
        
        // When
        String result = transformer.transform(request);
        
        // Then
        assertNotNull(result);
        assertTrue(result.contains("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"));
        assertTrue(result.contains("<PostNLShipment>"));
        assertTrue(result.contains("<ShipmentID>SHP-NL-001</ShipmentID>"));
        assertTrue(result.contains("<ProductCode>3085</ProductCode>"));
        assertTrue(result.contains("<Address>Amsterdam, Netherlands</Address>"));
        assertTrue(result.contains("<Weight>3.2</Weight>"));
        assertTrue(result.contains("<Remark>Deliver before 5 PM</Remark>"));
        assertTrue(result.contains("</PostNLShipment>"));
    }
    
    @Test
    void testTransformEscapesXmlCharacters() {
        // Given
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-NL-002")
                .carrier("POSTNL")
                .destination("Utrecht <Test>")
                .origin("Den Haag & More")
                .weight(1.5)
                .customerName("Test & Company")
                .build();
        
        // When
        String result = transformer.transform(request);
        
        // Then
        assertNotNull(result);
        assertTrue(result.contains("Utrecht &lt;Test&gt;"));
        assertTrue(result.contains("Den Haag &amp; More"));
        assertTrue(result.contains("Test &amp; Company"));
    }
}