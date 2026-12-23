package com.example.SmartCommunity.service;

import com.example.SmartCommunity.dto.HouseholdMemberRequest;
import com.example.SmartCommunity.model.HouseBindingApplication;
import com.example.SmartCommunity.model.Household;
import com.example.SmartCommunity.model.HouseholdMember;
import com.example.SmartCommunity.model.HouseholdRole;
import com.example.SmartCommunity.repository.HouseholdMemberRepository;
import com.example.SmartCommunity.repository.HouseholdRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class HouseholdService {

    private final HouseholdRepository householdRepository;
    private final HouseholdMemberRepository memberRepository;

    public HouseholdService(
            HouseholdRepository householdRepository,
            HouseholdMemberRepository memberRepository) {
        this.householdRepository = householdRepository;
        this.memberRepository = memberRepository;
    }

    public Household ensureHouseholdForApprovedBinding(HouseBindingApplication application) {
        Household household = application.getHouseID() != null
                ? householdRepository.findByHouseID(application.getHouseID())
                        .orElseGet(() -> createHousehold(application))
                : householdRepository.findByAreaIDAndBuildingNameAndUnitNameAndRoomNumber(
                        application.getAreaID(),
                        application.getBuildingName(),
                        application.getUnitName(),
                        application.getRoomNumber())
                .orElseGet(() -> createHousehold(application));

        if (application.getHouseholdRole() == HouseholdRole.OWNER
                && household.getOwnerUserID() == null) {
            household.setOwnerUserID(application.getResidentID());
            household = householdRepository.save(household);
        }

        if (!memberRepository.existsByHouseholdIDAndUserIDAndActiveTrue(
                household.getId(),
                application.getResidentID())) {
            HouseholdMember member = new HouseholdMember();
            member.setHouseholdID(household.getId());
            member.setUserID(application.getResidentID());
            member.setHouseholdRole(application.getHouseholdRole());
            member.setRelation(application.getHouseholdRole() == HouseholdRole.OWNER ? "业主" : null);
            member.setActive(true);
            member.setCreatedAt(Instant.now());
            memberRepository.save(member);
        }
        return household;
    }

    @Transactional(readOnly = true)
    public List<HouseholdMember> listMyHouseholds(Long userID) {
        if (userID == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "用户编号不能为空");
        }
        return memberRepository.findAllByUserIDAndActiveTrueOrderByCreatedAtDesc(userID);
    }

    @Transactional(readOnly = true)
    public List<HouseholdMember> listMembers(Long householdID) {
        ensureHouseholdExists(householdID);
        return memberRepository.findAllByHouseholdIDAndActiveTrueOrderByCreatedAtAsc(householdID);
    }

    @Transactional(readOnly = true)
    public void ensureUserBelongsToHousehold(Long householdID, Long userID) {
        ensureHouseholdExists(householdID);
        if (!memberRepository.existsByHouseholdIDAndUserIDAndActiveTrue(householdID, userID)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "该用户不属于该家庭档案");
        }
    }

    public HouseholdMember addMember(Long householdID, HouseholdMemberRequest request) {
        Household household = ensureHouseholdExists(householdID);
        ensureOperatorIsOwner(household, request.getOperatorID());
        if (memberRepository.existsByHouseholdIDAndUserIDAndActiveTrue(householdID, request.getUserID())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "该用户已经是家庭成员");
        }
        HouseholdMember member = new HouseholdMember();
        member.setHouseholdID(householdID);
        member.setUserID(request.getUserID());
        member.setHouseholdRole(request.getHouseholdRole());
        member.setRelation(request.getRelation());
        member.setActive(true);
        member.setCreatedAt(Instant.now());
        return memberRepository.save(member);
    }

    public HouseholdMember revokeMember(Long householdID, Long memberID, Long operatorID) {
        Household household = ensureHouseholdExists(householdID);
        ensureOperatorIsOwner(household, operatorID);
        HouseholdMember member = memberRepository.findById(memberID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "家庭成员不存在"));
        if (!householdID.equals(member.getHouseholdID())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "成员不属于该家庭");
        }
        if (member.getUserID().equals(household.getOwnerUserID())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "不能撤销家庭业主");
        }
        member.setActive(false);
        member.setRevokedAt(Instant.now());
        return memberRepository.save(member);
    }

    private Household createHousehold(HouseBindingApplication application) {
        Household household = new Household();
        household.setHouseID(application.getHouseID());
        household.setAreaID(application.getAreaID());
        household.setBuildingName(application.getBuildingName());
        household.setUnitName(application.getUnitName());
        household.setRoomNumber(application.getRoomNumber());
        if (application.getHouseholdRole() == HouseholdRole.OWNER) {
            household.setOwnerUserID(application.getResidentID());
        }
        household.setCreatedAt(Instant.now());
        return householdRepository.save(household);
    }

    private Household ensureHouseholdExists(Long householdID) {
        return householdRepository.findById(householdID)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "家庭档案不存在"));
    }

    private void ensureOperatorIsOwner(Household household, Long operatorID) {
        if (operatorID == null || !operatorID.equals(household.getOwnerUserID())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "只有业主可以管理家庭成员");
        }
    }
}
