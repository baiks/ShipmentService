package com.routing.shipment.services;

import com.routing.shipment.connectors.CarrierProcessor;
import com.routing.shipment.dtos.ShipmentRequest;
import com.routing.shipment.dtos.ShipmentResponse;
import com.routing.shipment.exceptions.CarrierNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarrierRoutingServiceTest {
    
    @Mock
    private CarrierProcessor upsProcessor;
    
    @Mock
    private CarrierProcessor dhlProcessor;
    
    @Mock
    private CarrierProcessor postnlProcessor;
    
    private CarrierRoutingService routingService;
    
    @BeforeEach
    void setUp() {
        when(upsProcessor.getCarrierIdentifier()).thenReturn("UPS");
        when(dhlProcessor.getCarrierIdentifier()).thenReturn("DHL");
        when(postnlProcessor.getCarrierIdentifier()).thenReturn("POSTNL");
        
        List<CarrierProcessor> processors = Arrays.asList(upsProcessor, dhlProcessor, postnlProcessor);
        routingService = new CarrierRoutingService(processors);
    }
    
    @Test
    void testGetSupportedCarriers() {
        // When
        Set<String> carriers = routingService.getSupportedCarriers();
        
        // Then
        assertEquals(3, carriers.size());
        assertTrue(carriers.contains("UPS"));
        assertTrue(carriers.contains("DHL"));
        assertTrue(carriers.contains("POSTNL"));
    }
    
    @Test
    void testRouteAndProcessWithUps() {
        // Given
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-001")
                .carrier("UPS")
                .destination("New York")
                .origin("Los Angeles")
                .weight(5.0)
                .build();
        
        ShipmentResponse expectedResponse = ShipmentResponse.builder()
                .shipmentId("SHP-001")
                .carrier("UPS")
                .status("SUCCESS")
                .build();
        
        when(upsProcessor.process(request)).thenReturn(expectedResponse);
        
        // When
        ShipmentResponse response = routingService.routeAndProcess(request);
        
        // Then
        assertNotNull(response);
        assertEquals("UPS", response.getCarrier());
        verify(upsProcessor, times(1)).process(request);
        verify(dhlProcessor, never()).process(any());
        verify(postnlProcessor, never()).process(any());
    }
    
    @Test
    void testRouteAndProcessWithPostnl() {
        // Given
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-NL-001")
                .carrier("POSTNL")
                .destination("Amsterdam")
                .origin("Rotterdam")
                .weight(3.0)
                .build();
        
        ShipmentResponse expectedResponse = ShipmentResponse.builder()
                .shipmentId("SHP-NL-001")
                .carrier("POSTNL")
                .status("SUCCESS")
                .build();
        
        when(postnlProcessor.process(request)).thenReturn(expectedResponse);
        
        // When
        ShipmentResponse response = routingService.routeAndProcess(request);
        
        // Then
        assertNotNull(response);
        assertEquals("POSTNL", response.getCarrier());
        verify(postnlProcessor, times(1)).process(request);
        verify(upsProcessor, never()).process(any());
        verify(dhlProcessor, never()).process(any());
    }
    
    @Test
    void testRouteAndProcessCaseInsensitive() {
        // Given
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-002")
                .carrier("ups") // lowercase
                .destination("Boston")
                .origin("Miami")
                .weight(2.0)
                .build();
        
        ShipmentResponse expectedResponse = ShipmentResponse.builder()
                .shipmentId("SHP-002")
                .carrier("UPS")
                .status("SUCCESS")
                .build();
        
        when(upsProcessor.process(request)).thenReturn(expectedResponse);
        
        // When
        ShipmentResponse response = routingService.routeAndProcess(request);
        
        // Then
        assertNotNull(response);
        verify(upsProcessor, times(1)).process(request);
    }
    
    @Test
    void testRouteAndProcessWithUnknownCarrier() {
        // Given
        ShipmentRequest request = ShipmentRequest.builder()
                .shipmentId("SHP-003")
                .carrier("FEDEX")
                .destination("Seattle")
                .origin("Portland")
                .weight(4.0)
                .build();
        
        // When & Then
        CarrierNotFoundException exception = assertThrows(
                CarrierNotFoundException.class,
                () -> routingService.routeAndProcess(request)
        );
        
        assertTrue(exception.getMessage().contains("FEDEX"));
        assertTrue(exception.getMessage().contains("Available carriers"));
    }
}