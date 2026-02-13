package com.routing.shipment.processors;

import com.routing.shipment.connectors.RestCarrierConnector;
import com.routing.shipment.transformers.UpsCarrierTransformer;
import org.springframework.stereotype.Component;

/**
 * Carrier processor for UPS.
 * Uses REST connector for delivery.
 */
@Component
public class UpsCarrierProcessor extends AbstractCarrierProcessor {
    
    public UpsCarrierProcessor(UpsCarrierTransformer transformer,
                               RestCarrierConnector connector) {
        super(transformer, connector);
    }
}