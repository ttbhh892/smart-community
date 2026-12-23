package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.FamilyDelegation;
import com.example.SmartCommunity.model.FamilyDelegationStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FamilyDelegationRepository extends JpaRepository<FamilyDelegation, Long> {
    List<FamilyDelegation> findAllByGrantorIDOrGranteeIDOrderByCreatedAtDesc(Long grantorID, Long granteeID);

    boolean existsByGrantorIDAndGranteeIDAndScopesAndStatus(
            Long grantorID,
            Long granteeID,
            String scopes,
            FamilyDelegationStatus status);
}
