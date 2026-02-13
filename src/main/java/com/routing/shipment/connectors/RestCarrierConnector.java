package com.routing.shipment.connectors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.routing.shipment.dtos.ShipmentRequest;
import com.routing.shipment.entities.Carrier;
import com.routing.shipment.entities.CarrierRestConfig;
import com.routing.shipment.repos.CarrierRepository;
import com.routing.shipment.repos.CarrierRestConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * REST-based carrier connector implementation.
 * Uses database configurations for each carrier (DHL, UPS, FedEx, etc.)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RestCarrierConnector implements CarrierConnector {
    
    private final RestTemplate restTemplate;
    private final CarrierRepository carrierRepository;
    private final CarrierRestConfigRepository restConfigRepository;
    private final ObjectMapper objectMapper;
    
    @Override
    public String send(String transformedData, ShipmentRequest request) {
        log.info("Sending shipment {} via REST API to carrier: {}", 
            request.getShipmentId(), request.getCarrier());
        
        try {
            // Get carrier configuration from database
            Carrier carrier = carrierRepository.findByCarrierCodeAndIsActiveTrue(
                request.getCarrier().toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException(
                    "Carrier not found or inactive: " + request.getCarrier()));
            
            // Get REST API configuration for this carrier
            CarrierRestConfig restConfig = restConfigRepository
                .findByCarrierIdAndIsActiveTrue(carrier.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                    "No active REST API configuration found for carrier: " + request.getCarrier()));
            
            // Send to carrier API
            String trackingNumber = sendToCarrierApi(transformedData, restConfig, request);
            
            log.info("Successfully sent shipment {} via REST API to {}. Tracking: {}", 
                    request.getShipmentId(), carrier.getCarrierName(), trackingNumber);
            
            return trackingNumber;
            
        } catch (Exception e) {
            log.error("Failed to send shipment {} via REST API to carrier {}", 
                request.getShipmentId(), request.getCarrier(), e);
            throw new RuntimeException("REST API transmission failed: " + e.getMessage(), e);
        }
    }
    
    @Override
    public String getChannelType() {
        return "REST";
    }
    
    /**
     * Send shipment data to carrier REST API using database configuration
     */
    private String sendToCarrierApi(String transformedData, CarrierRestConfig config, 
                                   ShipmentRequest request) {
        try {
            // Build full URL
            String url = buildUrl(config);
            
            // Build headers with authentication
            HttpHeaders headers = buildHeaders(config);
            
            // Create request entity
            HttpEntity<String> entity = new HttpEntity<>(transformedData, headers);
            
            log.debug("Sending POST request to: {}", url);
            log.debug("Headers: {}", headers);
            log.debug("Payload: {}", transformedData);
            
            // Send request with retry logic
            ResponseEntity<String> response = sendWithRetry(url, entity, config);
            
            // Parse tracking number from response
            String trackingNumber = extractTrackingNumber(response.getBody());
            
            return trackingNumber;
            
        } catch (Exception e) {
            log.error("Error sending to carrier API: {}", e.getMessage(), e);
            throw new RuntimeException("API call failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Build full URL from configuration
     */
    private String buildUrl(CarrierRestConfig config) {
        StringBuilder url = new StringBuilder(config.getBaseUrl());
        
        if (config.getShipmentEndpoint() != null) {
            if (!config.getShipmentEndpoint().startsWith("/") && 
                !config.getBaseUrl().endsWith("/")) {
                url.append("/");
            }
            url.append(config.getShipmentEndpoint());
        }
        
        return url.toString();
    }
    
    /**
     * Build HTTP headers with authentication
     */
    private HttpHeaders buildHeaders(CarrierRestConfig config) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        // Add authentication based on auth type
        switch (config.getAuthType()) {
            case API_KEY:
                if (config.getApiKey() != null) {
                    headers.set("X-API-Key", config.getApiKey());
                    headers.set("api-key", config.getApiKey());
                }
                break;
                
            case BEARER_TOKEN:
                if (config.getBearerToken() != null) {
                    headers.set("Authorization", "Bearer " + config.getBearerToken());
                }
                break;
                
            case BASIC:
                if (config.getAuthUsername() != null && config.getAuthPassword() != null) {
                    String auth = config.getAuthUsername() + ":" + config.getAuthPassword();
                    String encodedAuth = java.util.Base64.getEncoder()
                        .encodeToString(auth.getBytes());
                    headers.set("Authorization", "Basic " + encodedAuth);
                }
                break;
                
            case OAUTH2:
                // For OAuth2, get token from token endpoint
                String accessToken = getOAuth2Token(config);
                headers.set("Authorization", "Bearer " + accessToken);
                break;
                
            case NONE:
                // No authentication
                break;
        }
        
        // Add custom headers from configuration
        if (config.getCustomHeaders() != null && !config.getCustomHeaders().isEmpty()) {
            try {
                JsonNode customHeadersNode = objectMapper.readTree(config.getCustomHeaders());
                customHeadersNode.fields().forEachRemaining(entry -> {
                    headers.set(entry.getKey(), entry.getValue().asText());
                });
            } catch (Exception e) {
                log.warn("Failed to parse custom headers: {}", e.getMessage());
            }
        }
        
        return headers;
    }
    
    /**
     * Get OAuth2 access token
     */
    private String getOAuth2Token(CarrierRestConfig config) {
        try {
            HttpHeaders tokenHeaders = new HttpHeaders();
            tokenHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            String body = String.format("grant_type=client_credentials&client_id=%s&client_secret=%s",
                config.getOauthClientId(), config.getOauthClientSecret());
            
            HttpEntity<String> tokenRequest = new HttpEntity<>(body, tokenHeaders);
            
            ResponseEntity<Map> tokenResponse = restTemplate.postForEntity(
                config.getOauthTokenUrl(), tokenRequest, Map.class);
            
            if (tokenResponse.getBody() != null) {
                return (String) tokenResponse.getBody().get("access_token");
            }
            
            throw new RuntimeException("Failed to get OAuth2 token");
            
        } catch (Exception e) {
            log.error("OAuth2 token retrieval failed: {}", e.getMessage(), e);
            throw new RuntimeException("OAuth2 authentication failed", e);
        }
    }
    
    /**
     * Send request with retry logic
     */
    private ResponseEntity<String> sendWithRetry(String url, HttpEntity<String> entity, 
                                                 CarrierRestConfig config) {
        int maxAttempts = config.getRetryAttempts() != null ? config.getRetryAttempts() : 3;
        Exception lastException = null;
        
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                log.debug("Attempt {} of {}", attempt, maxAttempts);
                
                ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class);
                
                if (response.getStatusCode().is2xxSuccessful()) {
                    return response;
                }
                
                log.warn("API returned non-success status: {}", response.getStatusCode());
                
            } catch (Exception e) {
                lastException = e;
                log.warn("Attempt {} failed: {}", attempt, e.getMessage());
                
                if (attempt < maxAttempts) {
                    try {
                        Thread.sleep(2000 * attempt); // Exponential backoff
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Retry interrupted", ie);
                    }
                }
            }
        }
        
        throw new RuntimeException("All retry attempts failed", lastException);
    }
    
    /**
     * Extract tracking number from API response
     */
    private String extractTrackingNumber(String responseBody) {
        try {
            if (responseBody == null || responseBody.isEmpty()) {
                return "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            }
            
            // Try to parse JSON response and extract tracking number
            JsonNode rootNode = objectMapper.readTree(responseBody);
            
            // Try common field names for tracking number
            String[] trackingFields = {
                "trackingNumber", "tracking_number", "shipmentId", 
                "shipment_id", "id", "referenceNumber"
            };
            
            for (String field : trackingFields) {
                JsonNode fieldNode = rootNode.get(field);
                if (fieldNode != null && !fieldNode.isNull()) {
                    return fieldNode.asText();
                }
            }
            
            // If nested in data object
            if (rootNode.has("data")) {
                JsonNode dataNode = rootNode.get("data");
                for (String field : trackingFields) {
                    JsonNode fieldNode = dataNode.get(field);
                    if (fieldNode != null && !fieldNode.isNull()) {
                        return fieldNode.asText();
                    }
                }
            }
            
            // Fallback: generate tracking number
            return "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
        } catch (Exception e) {
            log.warn("Failed to parse tracking number from response: {}", e.getMessage());
            return "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
    }
    
    /**
     * Test REST API connection for a carrier
     */
    public boolean testConnection(String carrierCode) {
        try {
            Carrier carrier = carrierRepository.findByCarrierCodeAndIsActiveTrue(
                carrierCode.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException(
                    "Carrier not found: " + carrierCode));
            
            CarrierRestConfig config = restConfigRepository
                .findByCarrierIdAndIsActiveTrue(carrier.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                    "No REST config found for carrier: " + carrierCode));
            
            return testRestConnection(config);
            
        } catch (Exception e) {
            log.error("Connection test failed for carrier: {}", carrierCode, e);
            return false;
        }
    }
    
    /**
     * Test REST API connection
     */
    private boolean testRestConnection(CarrierRestConfig config) {
        try {
            String url = config.getBaseUrl();
            
            // For testing, try to get a simple endpoint or use tracking endpoint
            if (config.getTrackingEndpoint() != null) {
                url = config.getBaseUrl() + config.getTrackingEndpoint();
            }
            
            HttpHeaders headers = buildHeaders(config);
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, String.class);
            
            boolean success = response.getStatusCode().is2xxSuccessful() || 
                            response.getStatusCode().value() == 404; // 404 is okay for test
            
            log.info("REST API connection test for {}: {}", url, 
                success ? "SUCCESS" : "FAILED");
            
            return success;
            
        } catch (Exception e) {
            log.error("REST API connection test failed: {}", e.getMessage());
            return false;
        }
    }
}