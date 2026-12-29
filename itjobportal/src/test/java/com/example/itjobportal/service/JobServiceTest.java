package com.example.itjobportal.service;

import com.example.itjobportal.dto.JobDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.SkillDTO;
import com.example.itjobportal.entity.Company;
import com.example.itjobportal.entity.Job;
import com.example.itjobportal.entity.Skill;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.EJobLevel;
import com.example.itjobportal.enums.EJobStatus;
import com.example.itjobportal.enums.ETypeJob;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.exception.InsufficientPointsException;
import com.example.itjobportal.repository.CompanyRepository;
import com.example.itjobportal.repository.JobRepository;
import com.example.itjobportal.repository.ResumeRepository;
import com.example.itjobportal.repository.SkilllRepository;
import com.example.itjobportal.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;
    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private SkilllRepository skilllRepository;
    @Mock
    private ResumeRepository resumeRepository;
    @Mock
    private UserService userService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private JobService jobService;

    private User employer(Long id, int points) {
        return User.builder()
                .id(id)
                .fullName("HR Employer")
                .email("hr@company.com")
                .role(EUserRole.ROLE_EMPLOYER)
                .points(points)
                .isActive(true)
                .build();
    }

    private Company company(Long id, User owner) {
        return Company.builder()
                .id(id)
                .companyName("Tech Corp")
                .logoUrl(" https://cdn/logo.png ")
                .employer(owner)
                .active(true)
                .build();
    }

    private JobDTO validJobDTO(LocalDate start, LocalDate end) {
        return JobDTO.builder()
                .name("Java Fresher")
                .location("HCM")
                .salary(1200.0)
                .level("FRESHER")
                .typeJob("FULL_TIME")
                .description("Backend Spring Boot")
                .requirement("Java 21")
                .startDate(start)
                .endDate(end)
                .skills(List.of(SkillDTO.builder().id(1L).name("Java").build()))
                .otherSkills(List.of("Docker", "java", "  Docker ", "  "))
                .build();
    }

    @Test
    void calculateBillingMonths_shouldRoundUpCalendarMonths() {
        assertEquals(1, jobService.calculateBillingMonths(
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1)));
        assertEquals(2, jobService.calculateBillingMonths(
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 2)));
        assertEquals(1, jobService.calculateBillingMonths(
                LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20)));
    }

    @Test
    void calculateBillingMonths_shouldThrowWhenEndDateBeforeStartDate() {
        assertThrows(ResponseStatusException.class, () -> jobService.calculateBillingMonths(
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 9)));
    }

    @Test
    void createJob_shouldDeductPointsCreatePendingAndDeduplicateOtherSkills() {
        User hr = employer(10L, 500);
        Company comp = company(1L, hr);
        Skill javaSkill = Skill.builder().id(1L).name("Java").build();
        JobDTO dto = validJobDTO(LocalDate.now(), LocalDate.now().plusMonths(1));

        when(userService.getCurrentUser()).thenReturn(hr);
        when(companyRepository.findByEmployerId(10L)).thenReturn(Optional.of(comp));
        when(userRepository.deductPointsIfEnough(10L, 200)).thenReturn(1);
        when(skilllRepository.findAllById(List.of(1L))).thenReturn(List.of(javaSkill));
        when(jobRepository.save(any(Job.class))).thenAnswer(inv -> {
            Job saved = inv.getArgument(0);
            saved.setId(99L);
            return saved;
        });

        JobDTO result = jobService.createJob(dto);

        assertEquals(99L, result.getId());
        assertEquals("PENDING", result.getStatus());
        assertFalse(result.isActive());
        assertEquals(200, result.getPointsCharged());
        assertEquals(300, result.getRemainingPoints());
        assertEquals(List.of("Docker"), result.getOtherSkills());
        assertEquals("https://cdn/logo.png", result.getCompanyLogoUrl());
    }

    @Test
    void createJob_shouldRejectNonEmployer() {
        User candidate = User.builder().id(2L).role(EUserRole.ROLE_CANDIDATE).build();
        when(userService.getCurrentUser()).thenReturn(candidate);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> jobService.createJob(validJobDTO(LocalDate.now(), LocalDate.now().plusDays(10))));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void createJob_shouldRejectUnverifiedCompanyWithoutDeductingPoints() {
        User hr = employer(10L, 500);
        Company unverifiedCompany = Company.builder()
                .id(1L)
                .companyName("Unverified Corp")
                .employer(hr)
                .active(false)
                .build();
        when(userService.getCurrentUser()).thenReturn(hr);
        when(companyRepository.findByEmployerId(10L)).thenReturn(Optional.of(unverifiedCompany));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> jobService.createJob(validJobDTO(LocalDate.now(), LocalDate.now().plusDays(10))));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(userRepository, never()).deductPointsIfEnough(anyLong(), anyInt());
        verify(jobRepository, never()).save(any());
    }

    @Test
    void createJob_shouldThrowInsufficientPointsWhenBalanceTooLow() {
        User hr = employer(10L, 199);
        Company comp = company(1L, hr);
        when(userService.getCurrentUser()).thenReturn(hr);
        when(companyRepository.findByEmployerId(10L)).thenReturn(Optional.of(comp));

        InsufficientPointsException ex = assertThrows(InsufficientPointsException.class,
                () -> jobService.createJob(validJobDTO(LocalDate.now(), LocalDate.now().plusDays(15))));
        assertEquals(199, ex.getCurrentPoints());
        assertEquals(200, ex.getRequiredPoints());
        verify(jobRepository, never()).save(any());
    }

    @Test
    void approveJob_shouldPromoteOtherSkillsOpenJobAndNotify() {
        User hr = employer(10L, 100);
        Company comp = company(1L, hr);
        Skill existingJava = Skill.builder().id(1L).name("Java").build();
        Skill newDocker = Skill.builder().id(2L).name("Docker").build();

        Job pendingJob = Job.builder()
                .id(50L)
                .name("Backend Intern")
                .location("HCM")
                .level(EJobLevel.INTERN)
                .typeJob(ETypeJob.FULL_TIME)
                .status(EJobStatus.PENDING)
                .isActive(false)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(20))
                .company(comp)
                .skills(new ArrayList<>(List.of(existingJava)))
                .otherSkills(new ArrayList<>(List.of("Docker")))
                .build();

        when(jobRepository.findById(50L)).thenReturn(Optional.of(pendingJob));
        when(skilllRepository.findFirstByNameIgnoreCase("Docker")).thenReturn(Optional.empty());
        when(skilllRepository.save(any(Skill.class))).thenReturn(newDocker);
        when(jobRepository.save(any(Job.class))).thenAnswer(inv -> inv.getArgument(0));
        when(resumeRepository.countResumesByJobIds(List.of(50L))).thenReturn(List.of());

        JobDTO approved = jobService.approveJob(50L);

        assertEquals("OPEN", approved.getStatus());
        assertTrue(approved.isActive());
        assertTrue(approved.getOtherSkills().isEmpty());
        assertEquals(2, approved.getSkills().size());
        verify(notificationService).notifyEmployerOnJobModeration(pendingJob, true, null);
    }

    @Test
    void approveJob_shouldRejectClosedOrExpiredJobs() {
        Job closedJob = Job.builder().id(1L).status(EJobStatus.CLOSED).build();
        Job expiredJob = Job.builder().id(2L).status(EJobStatus.PENDING)
                .endDate(LocalDate.now().minusDays(1)).build();

        when(jobRepository.findById(1L)).thenReturn(Optional.of(closedJob));
        when(jobRepository.findById(2L)).thenReturn(Optional.of(expiredJob));

        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> jobService.approveJob(1L)).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> jobService.approveJob(2L)).getStatusCode());
    }

    @Test
    void rejectJob_shouldSetRejectedAndNotifyEmployer() {
        Job pendingJob = Job.builder()
                .id(51L)
                .name("Fresher QA")
                .level(EJobLevel.FRESHER)
                .typeJob(ETypeJob.FULL_TIME)
                .status(EJobStatus.PENDING)
                .isActive(true)
                .build();
        when(jobRepository.findById(51L)).thenReturn(Optional.of(pendingJob));
        when(jobRepository.save(any(Job.class))).thenAnswer(inv -> inv.getArgument(0));
        when(resumeRepository.countResumesByJobIds(List.of(51L))).thenReturn(List.of());

        JobDTO result = jobService.rejectJob(51L, "Missing salary");

        assertEquals("REJECTED", result.getStatus());
        assertFalse(result.isActive());
        verify(notificationService).notifyEmployerOnJobModeration(pendingJob, false, "Missing salary", 0);
        verify(userRepository, never()).addPoints(anyLong(), anyInt());

        // Pending job with pointsCharged -> refunds once and blocks repeat reject
        User hr = employer(10L, 100);
        Company comp = company(1L, hr);
        Job paidPending = Job.builder()
                .id(52L)
                .name("Paid Pending")
                .level(EJobLevel.JUNIOR)
                .typeJob(ETypeJob.FULL_TIME)
                .status(EJobStatus.PENDING)
                .isActive(false)
                .pointsCharged(200)
                .pointsRefunded(false)
                .company(comp)
                .build();
        when(jobRepository.findById(52L)).thenReturn(Optional.of(paidPending));
        when(resumeRepository.countResumesByJobIds(List.of(52L))).thenReturn(List.of());

        JobDTO rejectedPaid = jobService.rejectJob(52L, "Sai mô tả");
        assertEquals("REJECTED", rejectedPaid.getStatus());
        assertEquals(300, rejectedPaid.getRemainingPoints());
        assertTrue(Boolean.TRUE.equals(paidPending.getPointsRefunded()));
        verify(userRepository, times(1)).addPoints(10L, 200);
        verify(notificationService).notifyEmployerOnJobModeration(paidPending, false, "Sai mô tả", 200);

        // Already REJECTED cannot be rejected again (no double refund)
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> jobService.rejectJob(52L, "Again")).getStatusCode());
        verify(userRepository, times(1)).addPoints(10L, 200);
    }

    @Test
    void closeJob_shouldRefundPendingJobOnlyAndBlockOpenOrClosedRefund() {
        User owner = employer(10L, 100);
        User otherEmployer = employer(20L, 100);
        Company comp = company(1L, owner);

        Job openJob = Job.builder()
                .id(60L)
                .name("Junior Dev")
                .level(EJobLevel.JUNIOR)
                .typeJob(ETypeJob.REMOTE)
                .status(EJobStatus.OPEN)
                .isActive(true)
                .pointsCharged(200)
                .pointsRefunded(false)
                .endDate(LocalDate.now().plusDays(10))
                .company(comp)
                .build();

        when(userService.getCurrentUser()).thenReturn(owner);
        when(jobRepository.findById(60L)).thenReturn(Optional.of(openJob));
        when(jobRepository.save(any(Job.class))).thenAnswer(inv -> inv.getArgument(0));
        when(resumeRepository.countResumesByJobIds(List.of(60L))).thenReturn(List.<Object[]>of(new Object[]{60L, 4L}));

        JobDTO closed = jobService.closeJob(60L);
        assertEquals("CLOSED", closed.getStatus());
        assertFalse(closed.isActive());
        assertEquals(4L, closed.getApplicationCount());
        verify(userRepository, never()).addPoints(anyLong(), anyInt());

        Job pendingPaidJob = Job.builder()
                .id(61L)
                .name("Pending Paid")
                .level(EJobLevel.FRESHER)
                .typeJob(ETypeJob.FULL_TIME)
                .status(EJobStatus.PENDING)
                .isActive(false)
                .pointsCharged(400)
                .pointsRefunded(false)
                .endDate(LocalDate.now().plusDays(40))
                .company(comp)
                .build();
        when(jobRepository.findById(61L)).thenReturn(Optional.of(pendingPaidJob));
        when(resumeRepository.countResumesByJobIds(List.of(61L))).thenReturn(List.of());

        JobDTO closedPending = jobService.closeJob(61L);
        assertEquals("CLOSED", closedPending.getStatus());
        assertEquals(500, closedPending.getRemainingPoints());
        assertTrue(Boolean.TRUE.equals(pendingPaidJob.getPointsRefunded()));
        verify(userRepository, times(1)).addPoints(10L, 400);

        when(userService.getCurrentUser()).thenReturn(otherEmployer);
        ResponseStatusException forbidden = assertThrows(ResponseStatusException.class, () -> jobService.closeJob(60L));
        assertEquals(HttpStatus.FORBIDDEN, forbidden.getStatusCode());

        when(userService.getCurrentUser()).thenReturn(owner);
        ResponseStatusException alreadyClosed = assertThrows(ResponseStatusException.class, () -> jobService.closeJob(60L));
        assertEquals(HttpStatus.BAD_REQUEST, alreadyClosed.getStatusCode());
    }

    @Test
    void updateJob_shouldChargeExtraPointsOnExtensionAndResetToPendingOnOtherSkills() {
        User owner = employer(10L, 400);
        Company comp = company(1L, owner);
        Skill javaSkill = Skill.builder().id(1L).name("Java").build();

        Job existing = Job.builder()
                .id(70L)
                .name("Old Title")
                .location("HCM")
                .level(EJobLevel.FRESHER)
                .typeJob(ETypeJob.FULL_TIME)
                .status(EJobStatus.OPEN)
                .isActive(true)
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2027, 1, 1))
                .company(comp)
                .skills(List.of(javaSkill))
                .build();

        JobDTO updateDto = validJobDTO(LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 15));

        when(userService.getCurrentUser()).thenReturn(owner);
        when(jobRepository.findById(70L)).thenReturn(Optional.of(existing));
        when(userRepository.deductPointsIfEnough(10L, 200)).thenReturn(1);
        when(skilllRepository.findAllById(List.of(1L))).thenReturn(List.of(javaSkill));
        when(jobRepository.save(any(Job.class))).thenAnswer(inv -> inv.getArgument(0));
        when(resumeRepository.countResumesByJobIds(List.of(70L))).thenReturn(List.of());

        JobDTO updated = jobService.updateJob(70L, updateDto);

        assertEquals(200, updated.getPointsCharged());
        assertEquals(200, updated.getRemainingPoints());
        assertEquals("PENDING", updated.getStatus());
        assertFalse(updated.isActive());

        User otherEmployer = employer(20L, 400);
        when(userService.getCurrentUser()).thenReturn(otherEmployer);
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> jobService.updateJob(70L, updateDto)).getStatusCode());

        when(userService.getCurrentUser()).thenReturn(owner);
        JobDTO transferDto = validJobDTO(LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1));
        transferDto.setCompanyId(999L);
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> jobService.updateJob(70L, transferDto)).getStatusCode());

        when(userService.getCurrentUser()).thenReturn(otherEmployer);
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> jobService.deleteJob(70L)).getStatusCode());
        verify(jobRepository, never()).delete(any());

        when(userService.getCurrentUser()).thenReturn(owner);
        jobService.deleteJob(70L);
        verify(jobRepository).delete(existing);
    }

    @Test
    void updateJob_shouldBlockClosedAndPastEndDateAndRechargeRefundedRejectedJob() {
        User owner = employer(10L, 400);
        Company comp = company(1L, owner);
        Skill javaSkill = Skill.builder().id(1L).name("Java").build();

        Job closedJob = Job.builder()
                .id(71L)
                .status(EJobStatus.CLOSED)
                .company(comp)
                .build();
        when(userService.getCurrentUser()).thenReturn(owner);
        when(jobRepository.findById(71L)).thenReturn(Optional.of(closedJob));

        JobDTO futureDto = validJobDTO(LocalDate.now(), LocalDate.now().plusDays(15));
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> jobService.updateJob(71L, futureDto)).getStatusCode());

        Job refundedRejected = Job.builder()
                .id(72L)
                .name("Rejected Job")
                .location("HCM")
                .level(EJobLevel.FRESHER)
                .typeJob(ETypeJob.FULL_TIME)
                .status(EJobStatus.REJECTED)
                .isActive(false)
                .pointsCharged(200)
                .pointsRefunded(true)
                .startDate(LocalDate.now().minusDays(5))
                .endDate(LocalDate.now().plusDays(10))
                .company(comp)
                .skills(List.of(javaSkill))
                .build();
        when(jobRepository.findById(72L)).thenReturn(Optional.of(refundedRejected));

        JobDTO pastEndDto = validJobDTO(LocalDate.now().minusDays(10), LocalDate.now().minusDays(1));
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> jobService.updateJob(72L, pastEndDto)).getStatusCode());
        verify(userRepository, never()).deductPointsIfEnough(anyLong(), anyInt());

        when(userRepository.deductPointsIfEnough(10L, 200)).thenReturn(1);
        when(skilllRepository.findAllById(List.of(1L))).thenReturn(List.of(javaSkill));
        when(jobRepository.save(any(Job.class))).thenAnswer(inv -> inv.getArgument(0));
        when(resumeRepository.countResumesByJobIds(List.of(72L))).thenReturn(List.of());

        JobDTO resubmitted = jobService.updateJob(72L, futureDto);
        assertEquals(200, resubmitted.getPointsCharged());
        assertEquals(200, resubmitted.getRemainingPoints());
        assertEquals("PENDING", resubmitted.getStatus());
        assertFalse(Boolean.TRUE.equals(refundedRejected.getPointsRefunded()));
        assertEquals(200, refundedRejected.getPointsCharged());
    }

    @Test
    void searchJobs_shouldThrowBadRequestOnInvalidLevelAndReturnMappedPageOnValid() {
        assertThrows(ResponseStatusException.class, () ->
                jobService.searchJobs("java", null, "SENIOR_INVALID", null, 0, 10));

        Job openJob = Job.builder()
                .id(80L)
                .name("Java Intern")
                .level(EJobLevel.INTERN)
                .typeJob(ETypeJob.FULL_TIME)
                .status(EJobStatus.OPEN)
                .isActive(true)
                .build();
        when(jobRepository.searchJobs(eq("java"), eq("HCM"), eq(EJobLevel.INTERN), isNull(), any(LocalDate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(openJob)));
        when(resumeRepository.countResumesByJobIds(List.of(80L))).thenReturn(List.<Object[]>of(new Object[]{80L, 2L}));

        PageResponse<JobDTO> page = jobService.searchJobs(" java ", " HCM ", "intern", "", 0, 10);
        assertEquals(1, page.getContent().size());
        assertEquals(2L, page.getContent().get(0).getApplicationCount());
    }

    @Test
    void deactivateExpiredJobs_shouldExpireJobsAndNotifyEmployersOnce() {
        User hr = employer(10L, 100);
        Company comp = company(1L, hr);
        Job pastJob = Job.builder()
                .id(91L)
                .name("Java Backend")
                .status(EJobStatus.OPEN)
                .isActive(true)
                .endDate(LocalDate.now().minusDays(1))
                .company(comp)
                .build();
        when(jobRepository.findJobsToExpire(any(LocalDate.class)))
                .thenReturn(List.of(pastJob))
                .thenReturn(List.of());

        jobService.deactivateExpiredJobs();

        verify(jobRepository).backfillOpenStatus(any(LocalDate.class));
        verify(jobRepository).backfillPendingStatus(any(LocalDate.class));
        assertEquals(EJobStatus.EXPIRED, pastJob.getStatus());
        assertFalse(pastJob.isActive());
        verify(jobRepository).saveAll(List.of(pastJob));
        verify(notificationService, times(1)).notifyEmployerOnJobExpired(pastJob);

        // Next scheduled run finds nothing and sends no duplicate notifications
        jobService.deactivateExpiredJobs();
        verify(notificationService, times(1)).notifyEmployerOnJobExpired(any());
    }
}
