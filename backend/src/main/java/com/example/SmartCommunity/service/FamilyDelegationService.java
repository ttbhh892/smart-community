package com.example.SmartCommunity.service;

import com.example.SmartCommunity.dto.FamilyDelegationRequest;
import com.example.SmartCommunity.model.FamilyDelegation;
import com.example.SmartCommunity.model.FamilyDelegationStatus;
import com.example.SmartCommunity.repository.FamilyDelegationRepository;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class FamilyDelegationService {

    private final FamilyDelegationRepository repository;
    private final NotificationMessageService notificationService;
    private final OperationAuditLogService auditLogService;

    public FamilyDelegationService(
            FamilyDelegationRepository repository,
            NotificationMessageService notificationService,
            OperationAuditLogService auditLogService) {
        this.repository = repository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    public FamilyDelegation create(FamilyDelegationRequest request) {
        if (request.getGrantorID().equals(request.getGranteeID())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "授权人与被授权人不能相同");
        }
        String scopes = normalizeScopes(request.getScopes());
        if (repository.existsByGrantorIDAndGranteeIDAndScopesAndStatus(
                request.getGrantorID(),
                request.getGranteeID(),
                scopes,
                FamilyDelegationStatus.ACTIVE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "相同授权已经存在");
        }
        FamilyDelegation delegation = new FamilyDelegation();
        delegation.setGrantorID(request.getGrantorID());
        delegation.setGranteeID(request.getGranteeID());
        delegation.setScopes(scopes);
        delegation.setExpiresAt(request.getExpiresAt());
        delegation.setStatus(FamilyDelegationStatus.ACTIVE);
        delegation.setCreatedAt(Instant.now());
        FamilyDelegation saved = repository.save(delegation);
        notificationService.notify(
                saved.getGranteeID(),
                "FAMILY_DELEGATION_CREATED",
                "收到亲情账号授权",
                "用户 " + saved.getGrantorID() + " 已授权你代办：" + saved.getScopes(),
                "FAMILY_DELEGATION",
                saved.getId());
        auditLogService.record(
                saved.getGrantorID(),
                "CREATE",
                "FAMILY_DELEGATION",
                saved.getId(),
                null,
                "ACTIVE",
                saved.getScopes());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<FamilyDelegation> list(Long userID) {
        if (userID == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "用户编号不能为空");
        }
        return repository.findAllByGrantorIDOrGranteeIDOrderByCreatedAtDesc(userID, userID);
    }

    public FamilyDelegation revoke(Long id, Long operatorID) {
        FamilyDelegation delegation = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "亲情账号授权不存在"));
        if (!delegation.getGrantorID().equals(operatorID)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有授权人可以撤销该授权");
        }
        if (delegation.getStatus() != FamilyDelegationStatus.ACTIVE) {
            return delegation;
        }
        delegation.setStatus(FamilyDelegationStatus.REVOKED);
        delegation.setRevokedAt(Instant.now());
        FamilyDelegation saved = repository.save(delegation);
        notificationService.notify(
                saved.getGranteeID(),
                "FAMILY_DELEGATION_REVOKED",
                "亲情账号授权已撤销",
                "用户 " + saved.getGrantorID() + " 已撤销授权：" + saved.getScopes(),
                "FAMILY_DELEGATION",
                saved.getId());
        auditLogService.record(
                operatorID,
                "REVOKE",
                "FAMILY_DELEGATION",
                saved.getId(),
                "ACTIVE",
                "REVOKED",
                saved.getScopes());
        return saved;
    }

    public void ensureSelfOrDelegated(Long targetUserID, Long operatorID, String scope) {
        if (targetUserID == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "目标用户编号不能为空");
        }
        if (operatorID == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "操作人编号不能为空");
        }
        if (targetUserID.equals(operatorID)) {
            return;
        }
        if (!hasActiveDelegation(targetUserID, operatorID, scope)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "当前亲情账号未获得该业务授权");
        }
    }

    public boolean hasActiveDelegation(Long grantorID, Long granteeID, String scope) {
        if (grantorID == null || granteeID == null || scope == null || scope.isBlank()) {
            return false;
        }
        Instant now = Instant.now();
        return repository.findAllByGrantorIDOrGranteeIDOrderByCreatedAtDesc(grantorID, granteeID)
                .stream()
                .filter((delegation) -> grantorID.equals(delegation.getGrantorID()))
                .filter((delegation) -> granteeID.equals(delegation.getGranteeID()))
                .filter((delegation) -> delegation.getStatus() == FamilyDelegationStatus.ACTIVE)
                .filter((delegation) -> delegation.getExpiresAt() == null || delegation.getExpiresAt().isAfter(now))
                .anyMatch((delegation) -> containsScope(delegation.getScopes(), scope));
    }

    private String normalizeScopes(String scopes) {
        return scopes.trim().replace("，", ",");
    }

    private boolean containsScope(String scopes, String expectedScope) {
        return Arrays.stream(normalizeScopes(scopes).split(","))
                .map(String::trim)
                .anyMatch((scope) -> scope.equalsIgnoreCase(expectedScope));
    }
}
