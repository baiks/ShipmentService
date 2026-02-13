package com.routing.shipment.transformers;


import com.routing.shipment.dtos.ShipmentRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

/**
 * Transformer for DHL carrier.
 * Converts generic shipment data to DHL-specific JSON format.
 */
@Slf4j
@Component
public class DhlCarrierTransformer implements CarrierTransformer {
    
    private final ObjectMapper objectMapper;
    
    public DhlCarrierTransformer(tools.jackson.databind.ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
    
    @Override
    public String transform(ShipmentRequest request) {
        log.debug("Transforming shipment {} to DHL format", request.getShipmentId());
        
        try {
            Map<String, Object> dhlFormat = new HashMap<>();
            
            // DHL-specific structure
            dhlFormat.put("shipmentId", request.getShipmentId());
            dhlFormat.put("productCode", "DHL_EXPRESS");
            
            // Sender details
            Map<String, String> sender = new HashMap<>();
            sender.put("companyName", "Logistics Company");
            sender.put("addressLine", request.getOrigin());
            dhlFormat.put("sender", sender);
            
            // Receiver details
            Map<String, String> receiver = new HashMap<>();
            receiver.put("name", request.getCustomerName());
            receiver.put("addressLine", request.getDestination());
            dhlFormat.put("receiver", receiver);
            
            // Parcel details
            Map<String, Object> parcel = new HashMap<>();
            parcel.put("weight", request.getWeight());
            parcel.put("weightUnit", "KG");
            parcel.put("contents", "General Goods");
            if (request.getSpecialInstructions() != null) {
                parcel.put("instructions", request.getSpecialInstructions());
            }
            dhlFormat.put("parcel", parcel);
            
            return objectMapper.writeValueAsString(dhlFormat);
            
        } catch (Exception e) {
            log.error("Failed to transform shipment to DHL format", e);
            throw new RuntimeException("DHL transformation failed", e);
        }
    }
    
    @Override
    public String getCarrierIdentifier() {
        return "DHL";
    }
}