package com.routing.shipment.exceptions;

/**
 * Exception thrown when no processor is found for a requested carrier.
 */
public class CarrierNotFoundException extends RuntimeException {
    
    public CarrierNotFoundException(String message) {
        super(message);
    }
    
    public CarrierNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}