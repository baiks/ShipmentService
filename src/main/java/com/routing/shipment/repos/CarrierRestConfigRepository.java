package com.routing.shipment.repos;

import com.routing.shipment.entities.CarrierRestConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarrierRestConfigRepository extends JpaRepository<CarrierRestConfig, Long> {

    Optional<CarrierRestConfig> findByCarrierIdAndIsActiveTrue(Long carrierId);

    List<CarrierRestConfig> findByCarrierId(Long carrierId);

    List<CarrierRestConfig> findByIsActiveTrue();
}