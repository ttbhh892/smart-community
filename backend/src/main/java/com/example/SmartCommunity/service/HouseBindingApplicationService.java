package com.example.SmartCommunity.service;

import com.example.SmartCommunity.dto.HouseBindingApplicationRequest;
import com.example.SmartCommunity.dto.HouseBindingReviewRequest;
import com.example.SmartCommunity.model.HouseBindingApplication;
import com.example.SmartCommunity.model.HouseBindingStatus;
import com.example.SmartCommunity.model.PropertyHouse;
import com.example.SmartCommunity.repository.HouseBindingApplicationRepository;
import com.example.SmartCommunity.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class HouseBindingApplicationService {

    private final HouseBindingApplicationRepository repository;
    private final UserRepository userRepository;
    private final HouseholdService householdService;
    private final PropertyHouseService propertyHouseService;
    private final NotificationMessageService notificationService;
    private final OperationAuditLogService auditLogService;

    public HouseBindingApplicationService(
            HouseBindingApplicationRepository repository,
            UserRepository userRepository,
            HouseholdService householdService,
            PropertyHouseService propertyHouseService,
            NotificationMessageService notificationService,
            OperationAuditLogService auditLogService) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.householdService = householdService;
        this.propertyHouseService = propertyHouseService;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    public HouseBindingApplication submit(HouseBindingApplicationRequest request) {
        userRepository.findByIdForUpdate(request.getResidentID())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "居民账号不存在"));
        String buildingName = request.getBuildingName() == null ? null : request.getBuildingName().trim();
        String unitName = request.getUnitName() == null ? null : request.getUnitName().trim();
        String roomNumber = request.getRoomNumber() == null ? null : request.getRoomNumber().trim();
        Long areaID = request.getAreaID();
        if (request.getHouseID() != null) {
            PropertyHouse house = propertyHouseService.getEnabled(request.getHouseID());
            areaID = house.getAreaID();
            buildingName = house.getBuildingName();
            unitName = house.getUnitName();
            roomNumber = house.getRoomNumber();
        }
        if (!StringUtils.hasText(buildingName)
                || !StringUtils.hasText(unitName)
                || !StringUtils.hasText(roomNumber)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择标准房屋或填写完整楼栋、单元、房号");
        }

        boolean duplicate = repository
                .existsByResidentIDAndBuildingNameAndUnitNameAndRoomNumberAndStatus(
                        request.getResidentID(),
                        buildingName,
                        unitName,
                        roomNumber,
                        HouseBindingStatus.PENDING);
        if (duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "该房屋已有待审核的绑定申请");
        }

        HouseBindingApplication application = new HouseBindingApplication();
        application.setResidentID(request.getResidentID());
        application.setHouseID(request.getHouseID());
        application.setAreaID(areaID);
        application.setBuildingName(buildingName);
        application.setUnitName(unitName);
        application.setRoomNumber(roomNumber);
        application.setHouseholdRole(request.getHouseholdRole());
        application.setProofUrl(request.getProofUrl());
        application.setStatus(HouseBindingStatus.PENDING);
        application.setCreatedAt(Instant.now());
        HouseBindingApplication saved = repository.save(application);
        auditLogService.record(
                request.getResidentID(),
                "SUBMIT",
                "HOUSE_BINDING",
                saved.getId(),
                null,
                saved.getStatus().name(),
                "提交房屋绑定申请");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<HouseBindingApplication> list(Long residentID, HouseBindingStatus status) {
        if (residentID != null) {
            return repository.findAllByResidentIDOrderByCreatedAtDesc(residentID);
        }
        if (status != null) {
            return repository.findAllByStatusOrderByCreatedAtDesc(status);
        }
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public HouseBindingApplication review(Long id, HouseBindingReviewRequest request) {
        if (request.getStatus() != HouseBindingStatus.APPROVED
                && request.getStatus() != HouseBindingStatus.REJECTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "审核结果只能是 APPROVED 或 REJECTED");
        }
        if (request.getStatus() == HouseBindingStatus.REJECTED
                && !StringUtils.hasText(request.getRemark())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "驳回申请时必须填写原因");
        }

        HouseBindingApplication application = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "房屋绑定申请不存在"));
        if (application.getStatus() != HouseBindingStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "该申请已经审核，不能重复处理");
        }

        application.setStatus(request.getStatus());
        application.setReviewerID(request.getReviewerID());
        application.setReviewRemark(request.getRemark());
        application.setReviewedAt(Instant.now());
        HouseBindingApplication saved = repository.save(application);
        if (saved.getStatus() == HouseBindingStatus.APPROVED) {
            householdService.ensureHouseholdForApprovedBinding(saved);
        }
        notificationService.notify(
                saved.getResidentID(),
                "HOUSE_BINDING_REVIEW",
                "房屋绑定审核结果",
                saved.getStatus() == HouseBindingStatus.APPROVED
                        ? "你的房屋绑定申请已通过"
                        : "你的房屋绑定申请已驳回：" + saved.getReviewRemark(),
                "HOUSE_BINDING",
                saved.getId());
        auditLogService.record(
                request.getReviewerID(),
                "REVIEW",
                "HOUSE_BINDING",
                saved.getId(),
                HouseBindingStatus.PENDING.name(),
                saved.getStatus().name(),
                saved.getReviewRemark());
        return saved;
    }
}
