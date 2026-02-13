package com.routing.shipment.transformers;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.routing.shipment.dtos.ShipmentRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


import java.util.HashMap;
import java.util.Map;

/**
 * Transformer for UPS carrier.
 * Converts generic shipment data to UPS-specific JSON format.
 */
@Slf4j
@Component
public class UpsCarrierTransformer implements CarrierTransformer {
    
    private final ObjectMapper objectMapper;
    
    public UpsCarrierTransformer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
    
    @Override
    public String transform(ShipmentRequest request) {
        log.debug("Transforming shipment {} to UPS format", request.getShipmentId());
        
        try {
            Map<String, Object> upsFormat = new HashMap<>();
            
            // UPS-specific structure
            Map<String, Object> shipment = new HashMap<>();
            shipment.put("ShipmentNumber", request.getShipmentId());
            shipment.put("Service", "UPS_GROUND");
            
            // Shipper information
            Map<String, String> shipper = new HashMap<>();
            shipper.put("Name", "Logistics Company");
            shipper.put("Address", request.getOrigin());
            shipment.put("Shipper", shipper);
            
            // Recipient information
            Map<String, String> recipient = new HashMap<>();
            recipient.put("Name", request.getCustomerName());
            recipient.put("Address", request.getDestination());
            shipment.put("ShipTo", recipient);
            
            // Package information
            Map<String, Object> packageInfo = new HashMap<>();
            packageInfo.put("Weight", Map.of("Value", request.getWeight(), "Unit", "KG"));
            packageInfo.put("Description", "Standard Package");
            if (request.getSpecialInstructions() != null) {
                packageInfo.put("SpecialInstructions", request.getSpecialInstructions());
            }
            shipment.put("Package", packageInfo);
            
            upsFormat.put("UPSShipment", shipment);
            
            return objectMapper.writeValueAsString(upsFormat);
            
        } catch (Exception e) {
            log.error("Failed to transform shipment to UPS format", e);
            throw new RuntimeException("UPS transformation failed", e);
        }
    }
    
    @Override
    public String getCarrierIdentifier() {
        return "UPS";
    }
}