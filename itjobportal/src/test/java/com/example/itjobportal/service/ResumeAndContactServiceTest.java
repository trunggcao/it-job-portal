package com.example.itjobportal.service;

import com.example.itjobportal.dto.CandidateContactRequest;
import com.example.itjobportal.dto.CandidateContactResponse;
import com.example.itjobportal.dto.ResumeDTO;
import com.example.itjobportal.entity.CandidateContact;
import com.example.itjobportal.entity.Company;
import com.example.itjobportal.entity.Job;
import com.example.itjobportal.entity.Resume;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.EJobStatus;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.enums.Estatus;
import com.example.itjobportal.repository.CandidateContactRepository;
import com.example.itjobportal.repository.CandidateProfileRepository;
import com.example.itjobportal.repository.CompanyRepository;
import com.example.itjobportal.repository.ProfileUnlockRepository;
import com.example.itjobportal.repository.ResumeRepository;
import com.example.itjobportal.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResumeAndContactServiceTest {

    @Mock
    private ResumeRepository resumeRepository;
    @Mock
    private JobService jobService;
    @Mock
    private UserService userService;
    @Mock
    private EmailService emailService;
    @Mock
    private NotificationService notificationService;
    @Mock
    private CloudinaryService cloudinaryService;
    @Mock
    private CandidateContactRepository candidateContactRepository;
    @Mock
    private CandidateProfileRepository candidateProfileRepository;
    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProfileUnlockRepository profileUnlockRepository;

    @InjectMocks
    private ResumeService resumeService;

    @InjectMocks
    private CandidateContactService candidateContactService;

    @Test
    void createResumeWithPdf_shouldRejectNonPdfAndClosedOrExpiredJobs() {
        MockMultipartFile pngFile = new MockMultipartFile("file", "cv.png", "image/png", new byte[]{1, 2});
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.createResumeWithPdf(pngFile, 1L)).getStatusCode());

        MockMultipartFile pdfFile = new MockMultipartFile("file", "cv.pdf", "application/pdf", new byte[]{1, 2});
        User candidate = User.builder().id(1L).email("cand@mail.com").fullName("Cand").build();
        Job closedJob = Job.builder().id(1L).status(EJobStatus.CLOSED).isActive(false).build();
        Job expiredJob = Job.builder().id(2L).status(EJobStatus.OPEN).isActive(true).endDate(LocalDate.now().minusDays(1)).build();

        when(userService.getCurrentUser()).thenReturn(candidate);
        when(jobService.findById(1L)).thenReturn(closedJob);
        when(jobService.findById(2L)).thenReturn(expiredJob);

        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.createResumeWithPdf(pdfFile, 1L)).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.createResumeWithPdf(pdfFile, 2L)).getStatusCode());
    }

    @Test
    void createResumeWithPdf_shouldSaveNotifyAndSendConfirmationOnOpenJob() {
        MockMultipartFile pdfFile = new MockMultipartFile("file", "cv.pdf", "application/pdf", new byte[]{1, 2});
        User hr = User.builder().id(2L).email("hr@corp.com").build();
        Company company = Company.builder().id(5L).companyName("FPT").employer(hr).build();
        User candidate = User.builder().id(1L).email("cand@mail.com").fullName("Nguyen An").build();
        Job openJob = Job.builder()
                .id(10L)
                .name("Java Intern")
                .status(EJobStatus.OPEN)
                .isActive(true)
                .endDate(LocalDate.now().plusDays(10))
                .company(company)
                .build();

        when(userService.getCurrentUser()).thenReturn(candidate);
        when(jobService.findById(10L)).thenReturn(openJob);
        when(cloudinaryService.uploadFile(pdfFile, "cvs")).thenReturn("https://cdn/cv.pdf");
        when(resumeRepository.save(any(Resume.class))).thenAnswer(inv -> {
            Resume r = inv.getArgument(0);
            r.setId(55L);
            return r;
        });

        ResumeDTO result = resumeService.createResumeWithPdf(pdfFile, 10L);

        assertEquals(55L, result.getId());
        assertEquals("PENDING", result.getStatus());
        assertEquals("cand@mail.com", result.getEmail());
        verify(notificationService).notifyEmployerOnJobApplication(any(Resume.class));
        verify(emailService).sendEmail(eq("cand@mail.com"), contains("FPT"), contains("/api/v1.0/candidate/resumes/55"));
    }

    @Test
    void sendContact_shouldUseAuthenticatedHrEmailMaskLockedCandidateAndNotify() {
        User hr = User.builder().id(3L).fullName("HR Minh").email("hr.real@corp.com").role(EUserRole.ROLE_EMPLOYER).build();
        Company comp = Company.builder().id(10L).companyName("Tech Co").employer(hr).build();
        User candidate = User.builder().id(8L).fullName("Le Hoang Nam").email("nam@gmail.com").role(EUserRole.ROLE_CANDIDATE).build();

        when(userService.getCurrentUser()).thenReturn(hr);
        when(companyRepository.findByEmployerId(3L)).thenReturn(Optional.of(comp));
        when(userRepository.findById(8L)).thenReturn(Optional.of(candidate));
        when(candidateContactRepository.save(any(CandidateContact.class))).thenAnswer(inv -> {
            CandidateContact c = inv.getArgument(0);
            c.setId(90L);
            return c;
        });

        CandidateContactRequest req = new CandidateContactRequest();
        req.setCandidateId(8L);
        req.setSubject("Interview Invitation");
        req.setMessage("Please join our interview");

        CandidateContactResponse resp = candidateContactService.sendContact(req);

        assertEquals(90L, resp.getId());
        assertEquals("hr.real@corp.com", resp.getContactEmail());
        assertNotEquals("Le Hoang Nam", resp.getCandidateName());
        verify(notificationService).notifyCandidateOnContact(any(CandidateContact.class));
        verify(emailService).sendEmailAsync(eq("nam@gmail.com"), contains("Tech Co"), contains("hr.real@corp.com"));
    }

    @Test
    void resumeReadAndStatusUpdate_shouldEnforceOwnership() {
        User ownerHr = User.builder().id(2L).email("hr@corp.com").role(EUserRole.ROLE_EMPLOYER).build();
        User otherHr = User.builder().id(9L).email("other@corp.com").role(EUserRole.ROLE_EMPLOYER).build();
        User ownerCand = User.builder().id(1L).fullName("Cand").email("cand@mail.com").role(EUserRole.ROLE_CANDIDATE).build();
        User otherCand = User.builder().id(8L).email("othercand@mail.com").role(EUserRole.ROLE_CANDIDATE).build();

        Company company = Company.builder().id(5L).employer(ownerHr).build();
        Job job = Job.builder().id(10L).name("Java Dev").company(company).build();
        Resume resume = Resume.builder().id(55L).email("cand@mail.com").url("https://cdn/cv.pdf").status(Estatus.PENDING).user(ownerCand).job(job).build();

        when(resumeRepository.findById(55L)).thenReturn(Optional.of(resume));
        when(jobService.findById(10L)).thenReturn(job);

        when(userService.getCurrentUser()).thenReturn(otherCand);
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> resumeService.findById(55L)).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> resumeService.updateResumeStatus(55L, "APPROVED")).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> resumeService.getAllByJobId(10L, 0, 10)).getStatusCode());

        when(userService.getCurrentUser()).thenReturn(otherHr);
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> resumeService.findById(55L)).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> resumeService.updateResumeStatus(55L, "APPROVED")).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> resumeService.getAllByJobId(10L, 0, 10)).getStatusCode());

        when(userService.getCurrentUser()).thenReturn(ownerCand);
        assertEquals(55L, resumeService.findById(55L).getId());

        when(userService.getCurrentUser()).thenReturn(ownerHr);
        when(resumeRepository.save(any(Resume.class))).thenAnswer(inv -> inv.getArgument(0));
        when(resumeRepository.findByJobId(eq(10L), any())).thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(resume)));

        assertEquals("SUCCESS", resumeService.updateResumeStatus(55L, "SUCCESS").getStatus());
        verify(notificationService).notifyCandidateOnResumeDecision(resume);
        verify(emailService).sendEmailAsync(eq("cand@mail.com"), contains("chấp nhận"), contains("Java Dev"));
        assertEquals(1, resumeService.getAllByJobId(10L, 0, 10).getContent().size());
    }

    @Test
    void updateResumeStatus_shouldEnforceFourStateMachineAndNotifyOnDecision() {
        User ownerHr = User.builder().id(2L).email("hr@corp.com").role(EUserRole.ROLE_EMPLOYER).build();
        User cand = User.builder().id(1L).fullName("Nguyen An").email("cand@mail.com").role(EUserRole.ROLE_CANDIDATE).build();
        Company company = Company.builder().id(5L).companyName("FPT").employer(ownerHr).build();
        Job job = Job.builder().id(10L).name("Java Intern").company(company).build();
        Resume resume = Resume.builder()
                .id(77L).email("cand@mail.com").url("https://cdn/cv.pdf")
                .status(Estatus.PENDING).user(cand).job(job).build();

        when(userService.getCurrentUser()).thenReturn(ownerHr);
        when(resumeRepository.findById(77L)).thenReturn(Optional.of(resume));
        when(resumeRepository.save(any(Resume.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.updateResumeStatus(77L, "PENDING")).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.updateResumeStatus(77L, "APPROVED")).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.updateResumeStatus(77L, "INVALID")).getStatusCode());

        assertEquals("REVIEWING", resumeService.updateResumeStatus(77L, "REVIEWING").getStatus());
        verify(notificationService).notifyCandidateOnResumeReviewing(resume);

        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.updateResumeStatus(77L, "PENDING")).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.updateResumeStatus(77L, "REVIEWING")).getStatusCode());

        assertEquals("REJECTED", resumeService.updateResumeStatus(77L, "REJECTED").getStatus());
        verify(notificationService).notifyCandidateOnResumeDecision(resume);
        verify(emailService).sendEmailAsync(eq("cand@mail.com"), contains("FPT"), contains("chưa phù hợp"));

        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.updateResumeStatus(77L, "SUCCESS")).getStatusCode());
    }

    @Test
    void withdrawResume_shouldAllowOnlyPendingOwnerAndBlockEmployerDownloadOrStatusChangeAfterWithdrawn() {
        User ownerHr = User.builder().id(2L).email("hr@corp.com").role(EUserRole.ROLE_EMPLOYER).build();
        User ownerCand = User.builder().id(1L).fullName("Nguyen An").email("cand@mail.com").role(EUserRole.ROLE_CANDIDATE).build();
        User otherCand = User.builder().id(8L).email("other@mail.com").role(EUserRole.ROLE_CANDIDATE).build();
        Company company = Company.builder().id(5L).companyName("FPT").employer(ownerHr).build();
        Job job = Job.builder().id(10L).name("Java Intern").company(company).build();
        Resume pendingResume = Resume.builder()
                .id(88L).email("cand@mail.com").url("https://cdn/cv.pdf")
                .status(Estatus.PENDING).user(ownerCand).job(job).build();

        when(resumeRepository.findById(88L)).thenReturn(Optional.of(pendingResume));
        when(resumeRepository.save(any(Resume.class))).thenAnswer(inv -> inv.getArgument(0));

        // Non-candidate -> 403
        when(userService.getCurrentUser()).thenReturn(ownerHr);
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> resumeService.withdrawResume(88L)).getStatusCode());

        // Other candidate -> 403
        when(userService.getCurrentUser()).thenReturn(otherCand);
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> resumeService.withdrawResume(88L)).getStatusCode());

        // Owner candidate withdraws PENDING -> WITHDRAWN + notifies employer
        when(userService.getCurrentUser()).thenReturn(ownerCand);
        ResumeDTO withdrawnDto = resumeService.withdrawResume(88L);
        assertEquals("WITHDRAWN", withdrawnDto.getStatus());
        verify(notificationService).notifyEmployerOnResumeWithdrawn(pendingResume);

        // Repeat withdraw -> 400
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.withdrawResume(88L)).getStatusCode());

        // Employer cannot download CV or change status once WITHDRAWN -> 400
        when(userService.getCurrentUser()).thenReturn(ownerHr);
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.downloadCvAndMarkReviewing(88L)).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.updateResumeStatus(88L, "SUCCESS")).getStatusCode());

        // REVIEWING / SUCCESS / REJECTED cannot be withdrawn -> 400
        when(userService.getCurrentUser()).thenReturn(ownerCand);
        pendingResume.setStatus(Estatus.REVIEWING);
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.withdrawResume(88L)).getStatusCode());
        pendingResume.setStatus(Estatus.SUCCESS);
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.withdrawResume(88L)).getStatusCode());
        pendingResume.setStatus(Estatus.REJECTED);
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> resumeService.withdrawResume(88L)).getStatusCode());
    }
}
