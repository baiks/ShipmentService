package com.routing.shipment.processors;

import com.routing.shipment.connectors.RestCarrierConnector;
import com.routing.shipment.transformers.DhlCarrierTransformer;
import org.springframework.stereotype.Component;

/**
 * Carrier processor for DHL.
 * Uses REST connector for delivery.
 */
@Component
public class DhlCarrierProcessor extends AbstractCarrierProcessor {
    
    public DhlCarrierProcessor(DhlCarrierTransformer transformer,
                               RestCarrierConnector connector) {
        super(transformer, connector);
    }
}