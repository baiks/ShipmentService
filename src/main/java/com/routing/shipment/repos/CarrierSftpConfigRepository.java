package com.routing.shipment.repos;

import com.routing.shipment.entities.CarrierSftpConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarrierSftpConfigRepository extends JpaRepository<CarrierSftpConfig, Long> {

    Optional<CarrierSftpConfig> findByCarrierIdAndIsActiveTrue(Long carrierId);

    List<CarrierSftpConfig> findByCarrierId(Long carrierId);

    List<CarrierSftpConfig> findByIsActiveTrue();
}