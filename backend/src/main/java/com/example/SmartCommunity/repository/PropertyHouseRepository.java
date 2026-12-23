package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.PropertyHouse;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropertyHouseRepository extends JpaRepository<PropertyHouse, Long> {

    Optional<PropertyHouse> findByAreaIDAndBuildingNameAndUnitNameAndRoomNumber(
            Long areaID,
            String buildingName,
            String unitName,
            String roomNumber);

    List<PropertyHouse> findAllByEnabledTrueOrderByCreatedAtDesc();

    List<PropertyHouse> findAllByOrderByCreatedAtDesc();
}
