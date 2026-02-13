package com.routing.shipment.controllers;

import com.routing.shipment.entities.Carrier;
import com.routing.shipment.entities.CarrierRestConfig;
import com.routing.shipment.entities.CarrierSftpConfig;
import com.routing.shipment.services.CarrierConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller for managing carrier configurations
 */
@RestController
@RequestMapping("/api/carrier-config")
@RequiredArgsConstructor
public class CarrierConfigurationController {

    private final CarrierConfigService carrierConfigService;

    // ==================== Carrier Management ====================

    @PostMapping("/carriers")
    public ResponseEntity<Carrier> createCarrier(@RequestBody Carrier carrier) {
        Carrier saved = carrierConfigService.createCarrier(carrier);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/carriers")
    public ResponseEntity<List<Carrier>> getAllCarriers() {
        return ResponseEntity.ok(carrierConfigService.getAllCarriers());
    }

    @GetMapping("/carriers/{id}")
    public ResponseEntity<Carrier> getCarrier(@PathVariable Long id) {
        Carrier carrier = carrierConfigService.getCarrierById(id);
        return carrier != null ? ResponseEntity.ok(carrier) : ResponseEntity.notFound().build();
    }

    @GetMapping("/carriers/code/{carrierCode}")
    public ResponseEntity<Carrier> getCarrierByCode(@PathVariable String carrierCode) {
        Carrier carrier = carrierConfigService.getCarrierByCode(carrierCode);
        return carrier != null ? ResponseEntity.ok(carrier) : ResponseEntity.notFound().build();
    }

    @GetMapping("/carriers/active")
    public ResponseEntity<List<Carrier>> getActiveCarriers() {
        return ResponseEntity.ok(carrierConfigService.getActiveCarriers());
    }

    @PutMapping("/carriers/{id}")
    public ResponseEntity<Carrier> updateCarrier(
            @PathVariable Long id,
            @RequestBody Carrier carrier) {
        Carrier updated = carrierConfigService.updateCarrier(id, carrier);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/carriers/{id}")
    public ResponseEntity<Void> deleteCarrier(@PathVariable Long id) {
        try {
            carrierConfigService.deleteCarrier(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ==================== REST API Configuration ====================

    @PostMapping("/rest-config")
    public ResponseEntity<CarrierRestConfig> createRestConfig(
            @RequestBody CarrierRestConfig config) {
        CarrierRestConfig saved = carrierConfigService.createRestConfig(config);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/rest-config")
    public ResponseEntity<List<CarrierRestConfig>> getAllRestConfigs() {
        return ResponseEntity.ok(carrierConfigService.getAllRestConfigs());
    }

    @GetMapping("/rest-config/{id}")
    public ResponseEntity<CarrierRestConfig> getRestConfig(@PathVariable Long id) {
        CarrierRestConfig config = carrierConfigService.getRestConfigById(id);
        return config != null ? ResponseEntity.ok(config) : ResponseEntity.notFound().build();
    }

    @GetMapping("/rest-config/carrier/{carrierId}")
    public ResponseEntity<List<CarrierRestConfig>> getRestConfigsByCarrier(
            @PathVariable Long carrierId) {
        return ResponseEntity.ok(carrierConfigService.getRestConfigsByCarrierId(carrierId));
    }

    @PutMapping("/rest-config/{id}")
    public ResponseEntity<CarrierRestConfig> updateRestConfig(
            @PathVariable Long id,
            @RequestBody CarrierRestConfig config) {
        CarrierRestConfig updated = carrierConfigService.updateRestConfig(id, config);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/rest-config/{id}")
    public ResponseEntity<Void> deleteRestConfig(@PathVariable Long id) {
        try {
            carrierConfigService.deleteRestConfig(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/rest-config/test/{carrierCode}")
    public ResponseEntity<Map<String, Object>> testRestConnection(
            @PathVariable String carrierCode) {
        Map<String, Object> result = carrierConfigService.testRestConnection(carrierCode);
        return ResponseEntity.ok(result);
    }

    // ==================== SFTP Configuration ====================

    @PostMapping("/sftp-config")
    public ResponseEntity<CarrierSftpConfig> createSftpConfig(
            @RequestBody CarrierSftpConfig config) {
        CarrierSftpConfig saved = carrierConfigService.createSftpConfig(config);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/sftp-config")
    public ResponseEntity<List<CarrierSftpConfig>> getAllSftpConfigs() {
        return ResponseEntity.ok(carrierConfigService.getAllSftpConfigs());
    }

    @GetMapping("/sftp-config/{id}")
    public ResponseEntity<CarrierSftpConfig> getSftpConfig(@PathVariable Long id) {
        CarrierSftpConfig config = carrierConfigService.getSftpConfigById(id);
        return config != null ? ResponseEntity.ok(config) : ResponseEntity.notFound().build();
    }

    @GetMapping("/sftp-config/carrier/{carrierId}")
    public ResponseEntity<List<CarrierSftpConfig>> getSftpConfigsByCarrier(
            @PathVariable Long carrierId) {
        return ResponseEntity.ok(carrierConfigService.getSftpConfigsByCarrierId(carrierId));
    }

    @PutMapping("/sftp-config/{id}")
    public ResponseEntity<CarrierSftpConfig> updateSftpConfig(
            @PathVariable Long id,
            @RequestBody CarrierSftpConfig config) {
        CarrierSftpConfig updated = carrierConfigService.updateSftpConfig(id, config);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/sftp-config/{id}")
    public ResponseEntity<Void> deleteSftpConfig(@PathVariable Long id) {
        try {
            carrierConfigService.deleteSftpConfig(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/sftp-config/test/{carrierCode}")
    public ResponseEntity<Map<String, Object>> testSftpConnection(
            @PathVariable String carrierCode) {
        Map<String, Object> result = carrierConfigService.testSftpConnection(carrierCode);
        return ResponseEntity.ok(result);
    }

    // ==================== Utility Endpoints ====================

    @GetMapping("/carriers/{carrierCode}/summary")
    public ResponseEntity<Map<String, Object>> getCarrierSummary(
            @PathVariable String carrierCode) {
        Map<String, Object> summary = carrierConfigService.getCarrierSummary(carrierCode);
        return summary != null ? ResponseEntity.ok(summary) : ResponseEntity.notFound().build();
    }
}