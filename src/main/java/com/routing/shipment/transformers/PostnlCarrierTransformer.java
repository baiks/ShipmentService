package com.routing.shipment.transformers;


import com.routing.shipment.dtos.ShipmentRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Transformer for PostNL carrier.
 * Converts generic shipment data to PostNL-specific XML format.
 */
@Slf4j
@Component
public class PostnlCarrierTransformer implements CarrierTransformer {
    
    private static final DateTimeFormatter XML_TIMESTAMP_FORMAT = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    
    @Override
    public String transform(ShipmentRequest request) {
        log.debug("Transforming shipment {} to PostNL XML format", request.getShipmentId());
        
        try {
            StringBuilder xml = new StringBuilder();
            xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            xml.append("<PostNLShipment>\n");
            xml.append("  <Header>\n");
            xml.append("    <MessageID>").append(request.getShipmentId()).append("</MessageID>\n");
            xml.append("    <Timestamp>").append(LocalDateTime.now().format(XML_TIMESTAMP_FORMAT)).append("</Timestamp>\n");
            xml.append("    <Version>2.0</Version>\n");
            xml.append("  </Header>\n");
            xml.append("  <Shipment>\n");
            xml.append("    <ShipmentID>").append(request.getShipmentId()).append("</ShipmentID>\n");
            xml.append("    <ProductCode>3085</ProductCode>\n"); // PostNL standard delivery
            xml.append("    <Sender>\n");
            xml.append("      <Name>Logistics Company</Name>\n");
            xml.append("      <Address>").append(escapeXml(request.getOrigin())).append("</Address>\n");
            xml.append("    </Sender>\n");
            xml.append("    <Receiver>\n");
            xml.append("      <Name>").append(escapeXml(request.getCustomerName())).append("</Name>\n");
            xml.append("      <Address>").append(escapeXml(request.getDestination())).append("</Address>\n");
            xml.append("    </Receiver>\n");
            xml.append("    <Parcel>\n");
            xml.append("      <Weight>").append(request.getWeight()).append("</Weight>\n");
            xml.append("      <WeightUnit>KG</WeightUnit>\n");
            if (request.getSpecialInstructions() != null) {
                xml.append("      <Remark>").append(escapeXml(request.getSpecialInstructions())).append("</Remark>\n");
            }
            xml.append("    </Parcel>\n");
            xml.append("  </Shipment>\n");
            xml.append("</PostNLShipment>");
            
            return xml.toString();
            
        } catch (Exception e) {
            log.error("Failed to transform shipment to PostNL format", e);
            throw new RuntimeException("PostNL transformation failed", e);
        }
    }
    
    @Override
    public String getCarrierIdentifier() {
        return "POSTNL";
    }
    
    private String escapeXml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&apos;");
    }
}