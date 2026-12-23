package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.HouseholdMember;
import com.example.SmartCommunity.model.HouseholdRole;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HouseholdMemberRepository extends JpaRepository<HouseholdMember, Long> {
    List<HouseholdMember> findAllByUserIDAndActiveTrueOrderByCreatedAtDesc(Long userID);

    List<HouseholdMember> findAllByHouseholdIDAndActiveTrueOrderByCreatedAtAsc(Long householdID);

    Optional<HouseholdMember> findByHouseholdIDAndUserIDAndActiveTrue(Long householdID, Long userID);

    boolean existsByHouseholdIDAndUserIDAndActiveTrue(Long householdID, Long userID);

    boolean existsByHouseholdIDAndUserIDAndHouseholdRoleAndActiveTrue(
            Long householdID,
            Long userID,
            HouseholdRole householdRole);
}
