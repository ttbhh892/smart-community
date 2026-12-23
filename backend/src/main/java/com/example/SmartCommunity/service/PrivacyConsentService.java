package com.example.SmartCommunity.service;

import com.example.SmartCommunity.dto.PrivacyConsentRequest;
import com.example.SmartCommunity.model.PrivacyConsent;
import com.example.SmartCommunity.repository.PrivacyConsentRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class PrivacyConsentService {

    private final PrivacyConsentRepository repository;
    private final OperationAuditLogService auditLogService;

    public PrivacyConsentService(PrivacyConsentRepository repository, OperationAuditLogService auditLogService) {
        this.repository = repository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<PrivacyConsent> list(Long userID) {
        if (userID == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "用户编号不能为空");
        }
        return repository.findAllByUserIDOrderByCreatedAtDesc(userID);
    }

    public PrivacyConsent update(String consentType, PrivacyConsentRequest request) {
        if (consentType == null || consentType.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "授权类型不能为空");
        }
        PrivacyConsent consent = new PrivacyConsent();
        consent.setUserID(request.getUserID());
        consent.setConsentType(consentType.trim());
        consent.setVersion(request.getVersion().trim());
        consent.setGranted(request.getGranted());
        Instant now = Instant.now();
        consent.setCreatedAt(now);
        if (Boolean.TRUE.equals(request.getGranted())) {
            consent.setGrantedAt(now);
        } else {
            consent.setRevokedAt(now);
        }
        PrivacyConsent saved = repository.save(consent);
        auditLogService.record(
                saved.getUserID(),
                Boolean.TRUE.equals(saved.getGranted()) ? "GRANT" : "REVOKE",
                "PRIVACY_CONSENT",
                saved.getId(),
                null,
                saved.getConsentType() + ":" + saved.getGranted(),
                saved.getVersion());
        return saved;
    }
}
