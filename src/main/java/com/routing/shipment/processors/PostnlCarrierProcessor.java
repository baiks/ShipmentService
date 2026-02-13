package com.routing.shipment.processors;

import com.routing.shipment.connectors.SftpCarrierConnector;
import com.routing.shipment.transformers.PostnlCarrierTransformer;
import org.springframework.stereotype.Component;

/**
 * Carrier processor for PostNL.
 * Uses SFTP connector for delivery.
 */
@Component
public class PostnlCarrierProcessor extends AbstractCarrierProcessor {
    
    public PostnlCarrierProcessor(PostnlCarrierTransformer transformer,
                                  SftpCarrierConnector connector) {
        super(transformer, connector);
    }
}