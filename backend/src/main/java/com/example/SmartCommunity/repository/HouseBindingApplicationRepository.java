package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.HouseBindingApplication;
import com.example.SmartCommunity.model.HouseBindingStatus;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HouseBindingApplicationRepository
        extends JpaRepository<HouseBindingApplication, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select application from HouseBindingApplication application where application.id = :id")
    Optional<HouseBindingApplication> findByIdForUpdate(@Param("id") Long id);

    boolean existsByResidentIDAndBuildingNameAndUnitNameAndRoomNumberAndStatus(
            Long residentID,
            String buildingName,
            String unitName,
            String roomNumber,
            HouseBindingStatus status);

    List<HouseBindingApplication> findAllByResidentIDOrderByCreatedAtDesc(Long residentID);

    List<HouseBindingApplication> findAllByStatusOrderByCreatedAtDesc(HouseBindingStatus status);

    List<HouseBindingApplication> findAllByOrderByCreatedAtDesc();
}
