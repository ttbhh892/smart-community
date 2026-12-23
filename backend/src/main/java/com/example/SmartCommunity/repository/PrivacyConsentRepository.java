package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.PrivacyConsent;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrivacyConsentRepository extends JpaRepository<PrivacyConsent, Long> {
    List<PrivacyConsent> findAllByUserIDOrderByCreatedAtDesc(Long userID);

    Optional<PrivacyConsent> findTopByUserIDAndConsentTypeOrderByCreatedAtDesc(Long userID, String consentType);
}
