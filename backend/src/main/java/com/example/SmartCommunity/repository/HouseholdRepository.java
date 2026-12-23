package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.Household;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HouseholdRepository extends JpaRepository<Household, Long> {
    Optional<Household> findByHouseID(Long houseID);

    Optional<Household> findByAreaIDAndBuildingNameAndUnitNameAndRoomNumber(
            Long areaID,
            String buildingName,
            String unitName,
            String roomNumber);
}
