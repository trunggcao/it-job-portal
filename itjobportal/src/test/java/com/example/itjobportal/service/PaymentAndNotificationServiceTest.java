package com.example.itjobportal.service;

import com.example.itjobportal.dto.NotificationDTO;
import com.example.itjobportal.dto.PaymentStatusResponse;
import com.example.itjobportal.entity.Notification;
import com.example.itjobportal.entity.PaymentPackage;
import com.example.itjobportal.entity.PaymentTransaction;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.Estatus;
import com.example.itjobportal.enums.NotificationType;
import com.example.itjobportal.repository.NotificationRepository;
import com.example.itjobportal.repository.PaymentPackageRepository;
import com.example.itjobportal.repository.PaymentTransactionRepository;
import com.example.itjobportal.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentAndNotificationServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PaymentPackageRepository packageRepository;
    @Mock
    private PaymentTransactionRepository transactionRepository;
    @Mock
    private PaymentWebhookService mockWebhookService;
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private SimpMessagingTemplate messagingTemplate;
    @Mock
    private UserService userService;
    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private PaymentWebhookService paymentWebhookService;

    @InjectMocks
    private StripeService stripeService;

    @InjectMocks
    private NotificationService notificationService;

    @InjectMocks
    private EmailService emailService;

    @Test
    void fulfillOrderDirectly_shouldBeIdempotentAndAwardPointsExactlyOnce() {
        User employer = User.builder().id(5L).points(100).build();
        PaymentPackage pkg = PaymentPackage.builder().id(2L).name("Pro").points(500).build();
        Map<String, String> metadata = Map.of(
                "userId", "5",
                "packageId", "2",
                "points", "500",
                "packageName", "Pro"
        );

        when(transactionRepository.existsByStripeSessionId("cs_123")).thenReturn(false, true);
        when(userRepository.findById(5L)).thenReturn(Optional.of(employer));
        when(packageRepository.findById(2L)).thenReturn(Optional.of(pkg));

        // First call fulfills order
        paymentWebhookService.fulfillOrderDirectly("cs_123", 100000L, "vnd", metadata);
        assertEquals(600, employer.getPoints());
        verify(transactionRepository, times(1)).save(any(PaymentTransaction.class));

        // Second call (duplicate webhook) skips
        paymentWebhookService.fulfillOrderDirectly("cs_123", 100000L, "vnd", metadata);
        assertEquals(600, employer.getPoints());
        verify(transactionRepository, times(1)).save(any(PaymentTransaction.class));
    }

    @Test
    void getCheckoutStatus_shouldRejectBlankSessionAndForeignOwnerAndReturnExistingTx() {
        Principal principal = () -> "owner@corp.com";
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> stripeService.getCheckoutStatus("  ", principal)).getStatusCode());

        User owner = User.builder().id(5L).email("owner@corp.com").points(600).build();
        User stranger = User.builder().id(9L).email("stranger@corp.com").points(0).build();
        PaymentTransaction tx = PaymentTransaction.builder()
                .stripeSessionId("cs_ok")
                .user(owner)
                .packageName("Pro")
                .pointsAwarded(500)
                .amount(BigDecimal.valueOf(100000))
                .currency("vnd")
                .status(Estatus.SUCCESS)
                .build();

        when(userRepository.findByEmail("owner@corp.com")).thenReturn(Optional.of(owner));
        when(userRepository.findByEmail("stranger@corp.com")).thenReturn(Optional.of(stranger));
        when(transactionRepository.findByStripeSessionIdWithUser("cs_ok")).thenReturn(Optional.of(tx));

        PaymentStatusResponse ok = stripeService.getCheckoutStatus("cs_ok", principal);
        assertEquals("SUCCESS", ok.getStatus());
        assertEquals(500, ok.getPointsAwarded());

        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class,
                        () -> stripeService.getCheckoutStatus("cs_ok", () -> "stranger@corp.com")).getStatusCode());
    }

    @Test
    void notificationService_shouldPersistPushToUserQueueAndEnforceMarkAsReadOwnership() {
        User recipient = User.builder().id(7L).email("user7@mail.com").build();
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> {
            Notification n = inv.getArgument(0);
            if (n.getId() == null) n.setId(44L);
            return n;
        });

        NotificationDTO dto = notificationService.createAndSendNotification(
                recipient, NotificationType.JOB_APPROVED, "Approved", "Job live", 12L, "JOB");

        assertNotNull(dto);
        assertFalse(dto.getIsRead());
        verify(messagingTemplate).convertAndSendToUser("user7@mail.com", NotificationService.USER_NOTIFICATION_DESTINATION, dto);

        Notification saved = Notification.builder()
                .id(44L).recipient(recipient).type(NotificationType.JOB_APPROVED)
                .title("Approved").message("Job live").isRead(false).build();
        when(userService.getCurrentUser()).thenReturn(recipient);
        when(notificationRepository.findByIdAndRecipientId(44L, 7L)).thenReturn(Optional.of(saved));

        NotificationDTO marked = notificationService.markAsRead(44L);
        assertTrue(marked.getIsRead());
    }

    @Test
    void emailService_shouldFallbackToSmtpWhenBrevoKeyIsBlank() {
        ReflectionTestUtils.setField(emailService, "fromEmail", "noreply@example.com");
        ReflectionTestUtils.setField(emailService, "brevoApiKey", "");

        emailService.sendEmail("to@example.com", "Test", "Body");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void notificationService_shouldDispatchDomainNotificationsAndQueryUnreadCounts() {
        User employer = User.builder().id(10L).email("hr@corp.com").build();
        User candidate = User.builder().id(20L).fullName("Nguyen An").email("an@mail.com").build();
        com.example.itjobportal.entity.Company company = com.example.itjobportal.entity.Company.builder()
                .id(1L).companyName("VNG").employer(employer).build();
        com.example.itjobportal.entity.Job job = com.example.itjobportal.entity.Job.builder()
                .id(2L).name("Java Intern").company(company).build();
        com.example.itjobportal.entity.Resume resume = com.example.itjobportal.entity.Resume.builder()
                .id(3L).user(candidate).job(job).email("an@mail.com").build();
        com.example.itjobportal.entity.CandidateContact contact = com.example.itjobportal.entity.CandidateContact.builder()
                .id(4L).company(company).candidate(candidate).subject("Invite").contactEmail("hr@corp.com").build();
        com.example.itjobportal.entity.CompanyVerification verification = com.example.itjobportal.entity.CompanyVerification.builder()
                .id(5L).company(company).rejectReason("Blurry license").build();

        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> {
            Notification n = inv.getArgument(0);
            if (n.getId() == null) n.setId(99L);
            return n;
        });

        notificationService.notifyEmployerOnJobApplication(resume);
        notificationService.notifyCandidateOnResumeReviewing(resume);
        resume.setStatus(Estatus.SUCCESS);
        notificationService.notifyCandidateOnResumeDecision(resume);
        resume.setStatus(Estatus.REJECTED);
        notificationService.notifyCandidateOnResumeDecision(resume);
        notificationService.notifyEmployerOnResumeWithdrawn(resume);
        notificationService.notifyCandidateOnContact(contact);
        notificationService.notifyEmployerOnJobModeration(job, true, null);
        notificationService.notifyEmployerOnJobModeration(job, false, "Duplicate", 200);
        notificationService.notifyEmployerOnJobExpired(job);
        notificationService.notifyEmployerOnVerificationResult(verification, true);
        notificationService.notifyEmployerOnVerificationResult(verification, false);

        verify(messagingTemplate, times(11))
                .convertAndSendToUser(anyString(), eq(NotificationService.USER_NOTIFICATION_DESTINATION), any(NotificationDTO.class));

        when(userService.getCurrentUser()).thenReturn(candidate);
        when(notificationRepository.findByRecipientIdOrderByCreatedAtDesc(20L)).thenReturn(java.util.List.of());
        when(notificationRepository.countByRecipientIdAndIsReadFalse(20L)).thenReturn(3L);
        when(notificationRepository.markAllAsReadByRecipientId(20L)).thenReturn(3);

        assertTrue(notificationService.getMyNotifications().isEmpty());
        assertEquals(3L, notificationService.getUnreadCount());
        assertEquals(3, notificationService.markAllAsRead());
    }
}
