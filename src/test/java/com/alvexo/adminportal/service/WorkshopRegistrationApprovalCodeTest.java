package com.alvexo.adminportal.service;

import com.alvexo.adminportal.entity.OnboardingDecision;
import com.alvexo.adminportal.entity.User;
import com.alvexo.adminportal.entity.WorkshopOnboarding;
import com.alvexo.adminportal.entity.WorkshopProfile;
import com.alvexo.adminportal.entity.WorkshopStatus;
import com.alvexo.adminportal.repository.AdminUserRepository;
import com.alvexo.adminportal.repository.AuditLogRepository;
import com.alvexo.adminportal.repository.NotificationRepository;
import com.alvexo.adminportal.repository.ReferralRepository;
import com.alvexo.adminportal.repository.WorkshopOnboardingRepository;
import com.alvexo.adminportal.repository.WorkshopProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Approving a workshop registration gives it its state-wise workshop code (first part of the Booking ID). */
class WorkshopRegistrationApprovalCodeTest {

    private final WorkshopOnboardingRepository onboardingRepository = mock(WorkshopOnboardingRepository.class);
    private final WorkshopProfileRepository profileRepository = mock(WorkshopProfileRepository.class);
    private final WorkshopRegistrationRequestService service = new WorkshopRegistrationRequestService(
            onboardingRepository, profileRepository, mock(ReferralRepository.class), mock(AdminUserRepository.class),
            mock(AuditLogRepository.class), mock(NotificationRepository.class), mock(AuditLogService.class));

    private WorkshopProfile profile;

    @BeforeEach
    void setUp() {
        User mechanic = User.builder().id(12L).build();
        WorkshopOnboarding onboarding = WorkshopOnboarding.builder().id(3L).mechanic(mechanic).submitted(true).build();
        profile = WorkshopProfile.builder().id(5L).status(WorkshopStatus.PENDING).build();
        when(onboardingRepository.findById(3L)).thenReturn(Optional.of(onboarding));
        when(profileRepository.findByMechanicId(12L)).thenReturn(Optional.of(profile));
    }

    @Test
    void approvingAssignsTheStateWiseWorkshopCode() {
        service.approve(3L, 1L);

        assertEquals(WorkshopStatus.VERIFIED, profile.getStatus());
        verify(profileRepository).assignWorkshopCode(12L);
    }

    @Test
    void rejectingOrAskingForInfoAssignsNoCode() {
        service.reject(3L, 1L, "Documents missing");
        verify(profileRepository, never()).assignWorkshopCode(anyLong());
    }

    @Test
    void askingForMoreInfoAssignsNoCode() {
        service.requestInfo(3L, 1L, "Upload shop photo");
        assertEquals(WorkshopStatus.IN_PROGRESS, profile.getStatus());
        verify(profileRepository, never()).assignWorkshopCode(anyLong());
        assertEquals(OnboardingDecision.MORE_INFO, onboardingRepository.findById(3L).orElseThrow().getDecision());
    }
}
