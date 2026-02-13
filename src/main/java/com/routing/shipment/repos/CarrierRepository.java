package com.routing.shipment.repos;


import com.routing.shipment.entities.Carrier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CarrierRepository extends JpaRepository<Carrier, Long> {
    
    Optional<Carrier> findByCarrierCode(String carrierCode);
    
    Optional<Carrier> findByCarrierCodeAndIsActiveTrue(String carrierCode);
    
    List<Carrier> findByIsActiveTrue();
    
    List<Carrier> findByConnectionType(Carrier.ConnectionType connectionType);
    
    List<Carrier> findByConnectionTypeAndIsActiveTrue(Carrier.ConnectionType connectionType);
}