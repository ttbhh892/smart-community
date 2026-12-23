package com.example.SmartCommunity.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.SmartCommunity.dto.HouseBindingApplicationRequest;
import com.example.SmartCommunity.dto.HouseBindingReviewRequest;
import com.example.SmartCommunity.model.HouseBindingApplication;
import com.example.SmartCommunity.model.HouseBindingStatus;
import com.example.SmartCommunity.model.HouseholdRole;
import com.example.SmartCommunity.repository.HouseBindingApplicationRepository;
import com.example.SmartCommunity.repository.UserRepository;
import com.example.SmartCommunity.model.User;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class HouseBindingApplicationServiceTest {

    @Mock
    private HouseBindingApplicationRepository repository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HouseholdService householdService;

    @Mock
    private PropertyHouseService propertyHouseService;

    @Mock
    private NotificationMessageService notificationService;

    @Mock
    private OperationAuditLogService auditLogService;

    private HouseBindingApplicationService service;

    @BeforeEach
    void setUp() {
        service = new HouseBindingApplicationService(
                repository,
                userRepository,
                householdService,
                propertyHouseService,
                notificationService,
                auditLogService);
    }

    @Test
    void submitCreatesPendingApplication() {
        HouseBindingApplicationRequest request = createRequest();
        when(userRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(new User()));
        when(repository.save(any(HouseBindingApplication.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        HouseBindingApplication saved = service.submit(request);

        assertEquals(HouseBindingStatus.PENDING, saved.getStatus());
        assertEquals("3栋", saved.getBuildingName());
        verify(repository).save(any(HouseBindingApplication.class));
    }

    @Test
    void submitRejectsDuplicatePendingApplication() {
        HouseBindingApplicationRequest request = createRequest();
        when(userRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(new User()));
        when(repository.existsByResidentIDAndBuildingNameAndUnitNameAndRoomNumberAndStatus(
                10L, "3栋", "2单元", "1201", HouseBindingStatus.PENDING)).thenReturn(true);

        assertThrows(ResponseStatusException.class, () -> service.submit(request));
    }

    @Test
    void reviewRejectsRepeatedReview() {
        HouseBindingApplication existing = new HouseBindingApplication();
        existing.setStatus(HouseBindingStatus.APPROVED);
        when(repository.findByIdForUpdate(1L)).thenReturn(Optional.of(existing));

        HouseBindingReviewRequest request = new HouseBindingReviewRequest();
        request.setStatus(HouseBindingStatus.APPROVED);
        request.setReviewerID(99L);

        assertThrows(ResponseStatusException.class, () -> service.review(1L, request));
    }

    private HouseBindingApplicationRequest createRequest() {
        HouseBindingApplicationRequest request = new HouseBindingApplicationRequest();
        request.setResidentID(10L);
        request.setAreaID(1L);
        request.setBuildingName(" 3栋 ");
        request.setUnitName("2单元");
        request.setRoomNumber("1201");
        request.setHouseholdRole(HouseholdRole.OWNER);
        return request;
    }
}
