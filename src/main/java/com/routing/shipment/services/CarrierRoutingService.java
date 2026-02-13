package com.routing.shipment.services;

import com.routing.shipment.connectors.CarrierProcessor;
import com.routing.shipment.dtos.ShipmentRequest;
import com.routing.shipment.dtos.ShipmentResponse;
import com.routing.shipment.exceptions.CarrierNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service responsible for routing shipments to appropriate carrier processors.
 * Implements the Strategy pattern - processors are selected at runtime based on carrier.
 */
@Slf4j
@Service
public class CarrierRoutingService {

    private final Map<String, CarrierProcessor> processorRegistry;

    /**
     * Constructor injection of all available carrier processors.
     * Spring will automatically inject all beans implementing CarrierProcessor.
     */
    public CarrierRoutingService(List<CarrierProcessor> processors) {
        // Build a registry map for O(1) lookup by carrier identifier
        this.processorRegistry = processors.stream()
                .collect(Collectors.toMap(
                        processor -> processor.getCarrierIdentifier().toUpperCase(),
                        Function.identity()
                ));

        log.info("Initialized carrier routing service with {} processors: {}",
                processorRegistry.size(), processorRegistry.keySet());
    }

    /**
     * Routes and processes a shipment request.
     *
     * @param request the shipment request
     * @return shipment response with processing details
     * @throws CarrierNotFoundException if no processor is found for the carrier
     */
    public ShipmentResponse routeAndProcess(ShipmentRequest request) {
        log.info("Routing shipment {} to carrier {}",
                request.getShipmentId(), request.getCarrier());

        CarrierProcessor processor = getProcessorForCarrier(request.getCarrier());

        return processor.process(request);
    }

    /**
     * Retrieves the appropriate processor for a carrier.
     *
     * @param carrier the carrier identifier
     * @return the carrier processor
     * @throws CarrierNotFoundException if no processor exists for the carrier
     */
    private CarrierProcessor getProcessorForCarrier(String carrier) {
        String carrierKey = carrier.toUpperCase();
        CarrierProcessor processor = processorRegistry.get(carrierKey);

        if (processor == null) {
            log.error("No processor found for carrier: {}", carrier);
            throw new CarrierNotFoundException(
                    String.format("No processor configured for carrier: %s. Available carriers: %s",
                            carrier, processorRegistry.keySet())
            );
        }

        return processor;
    }

    /**
     * Returns all supported carrier identifiers.
     *
     * @return set of supported carriers
     */
    public java.util.Set<String> getSupportedCarriers() {
        return processorRegistry.keySet();
    }
}