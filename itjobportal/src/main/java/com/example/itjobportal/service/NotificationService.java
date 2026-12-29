package com.example.itjobportal.service;

import com.example.itjobportal.dto.NotificationDTO;
import com.example.itjobportal.entity.CandidateContact;
import com.example.itjobportal.entity.CompanyVerification;
import com.example.itjobportal.entity.Job;
import com.example.itjobportal.entity.Notification;
import com.example.itjobportal.entity.Resume;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.Estatus;
import com.example.itjobportal.enums.NotificationType;
import com.example.itjobportal.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    public static final String USER_NOTIFICATION_DESTINATION = "/queue/notifications";

    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserService userService;

    private NotificationDTO toDTO(Notification notification) {
        return NotificationDTO.builder()
                .id(notification.getId())
                .recipientId(notification.getRecipient().getId())
                .type(notification.getType().name())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .referenceId(notification.getReferenceId())
                .referenceType(notification.getReferenceType())
                .isRead(notification.isRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }

    public NotificationDTO createAndSendNotification(
            User recipient,
            NotificationType type,
            String title,
            String message,
            Long referenceId,
            String referenceType) {

        if (recipient == null || recipient.getId() == null) {
            log.warn("Skip sending notification {} because recipient is missing", type);
            return null;
        }

        Notification notification = Notification.builder()
                .recipient(recipient)
                .type(type)
                .title(title)
                .message(message)
                .referenceId(referenceId)
                .referenceType(referenceType)
                .isRead(false)
                .build();

        Notification saved = notificationRepository.save(notification);
        NotificationDTO dto = toDTO(saved);

        String recipientEmail = recipient.getEmail();
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    dispatchWebSocketNotification(recipientEmail, dto);
                }
            });
        } else {
            dispatchWebSocketNotification(recipientEmail, dto);
        }

        return dto;
    }

    private void dispatchWebSocketNotification(String recipientEmail, NotificationDTO dto) {
        if (recipientEmail == null || recipientEmail.isBlank()) {
            log.warn("Skip WebSocket push for notification {} because recipient email is blank", dto.getId());
            return;
        }
        try {
            messagingTemplate.convertAndSendToUser(recipientEmail, USER_NOTIFICATION_DESTINATION, dto);
        } catch (Exception e) {
            log.warn("Failed to push WebSocket notification {} to {}: {}", dto.getId(), recipientEmail, e.getMessage());
        }
    }

    public void notifyEmployerOnJobApplication(Resume resume) {
        if (resume == null || resume.getJob() == null || resume.getJob().getCompany() == null) {
            log.warn("Skip job application notification because job/company data is incomplete");
            return;
        }
        User employer = resume.getJob().getCompany().getEmployer();
        String candidateName = (resume.getUser() != null && resume.getUser().getFullName() != null)
                ? resume.getUser().getFullName()
                : resume.getEmail();
        String jobName = resume.getJob().getName();
        String companyName = resume.getJob().getCompany().getCompanyName();

        String title = "Ứng viên mới ứng tuyển";
        String message = String.format(
                "Ứng viên %s vừa ứng tuyển vào vị trí %s tại %s.",
                candidateName, jobName, companyName
        );

        createAndSendNotification(
                employer,
                NotificationType.JOB_APPLICATION,
                title,
                message,
                resume.getId(),
                "RESUME"
        );
    }

    public void notifyCandidateOnResumeReviewing(Resume resume) {
        if (resume == null || resume.getUser() == null) {
            log.warn("Skip resume reviewing notification because candidate data is incomplete");
            return;
        }
        User candidate = resume.getUser();
        String jobName = resume.getJob() != null ? resume.getJob().getName() : "vị trí đã ứng tuyển";
        String companyName = (resume.getJob() != null && resume.getJob().getCompany() != null)
                ? resume.getJob().getCompany().getCompanyName()
                : "nhà tuyển dụng";

        String title = "CV của bạn đang được xem xét";
        String message = String.format(
                "CV của bạn cho vị trí %s tại %s đã được nhà tuyển dụng xem xét.",
                jobName, companyName
        );

        createAndSendNotification(
                candidate,
                NotificationType.RESUME_REVIEWING,
                title,
                message,
                resume.getId(),
                "RESUME"
        );
    }

    public void notifyCandidateOnResumeDecision(Resume resume) {
        if (resume == null || resume.getUser() == null) {
            log.warn("Skip resume decision notification because candidate data is incomplete");
            return;
        }
        if (resume.getStatus() != Estatus.SUCCESS && resume.getStatus() != Estatus.REJECTED) {
            log.warn("Skip resume decision notification for resume {} with non-decision status {}", resume.getId(), resume.getStatus());
            return;
        }

        boolean accepted = resume.getStatus() == Estatus.SUCCESS;
        User candidate = resume.getUser();
        String jobName = resume.getJob() != null ? resume.getJob().getName() : "vị trí đã ứng tuyển";
        String companyName = (resume.getJob() != null && resume.getJob().getCompany() != null)
                ? resume.getJob().getCompany().getCompanyName()
                : "nhà tuyển dụng";

        NotificationType type = accepted ? NotificationType.RESUME_SUCCESS : NotificationType.RESUME_REJECTED;
        String title = accepted
                ? "Hồ sơ ứng tuyển được chấp nhận"
                : "Kết quả hồ sơ ứng tuyển";
        String message = accepted
                ? String.format("Chúc mừng! Hồ sơ ứng tuyển vị trí %s tại %s đã được chấp nhận.", jobName, companyName)
                : String.format("Cảm ơn bạn đã ứng tuyển vị trí %s tại %s. Rất tiếc hồ sơ chưa phù hợp ở đợt tuyển này.", jobName, companyName);

        createAndSendNotification(
                candidate,
                type,
                title,
                message,
                resume.getId(),
                "RESUME"
        );
    }

    public void notifyEmployerOnResumeWithdrawn(Resume resume) {
        if (resume == null || resume.getJob() == null || resume.getJob().getCompany() == null) {
            log.warn("Skip resume withdrawn notification because job/company data is incomplete");
            return;
        }
        User employer = resume.getJob().getCompany().getEmployer();
        String candidateName = (resume.getUser() != null && resume.getUser().getFullName() != null)
                ? resume.getUser().getFullName()
                : resume.getEmail();
        String jobName = resume.getJob().getName();

        createAndSendNotification(
                employer,
                NotificationType.RESUME_WITHDRAWN,
                "Ứng viên đã rút hồ sơ",
                String.format("Ứng viên %s đã rút hồ sơ ứng tuyển khỏi vị trí %s.", candidateName, jobName),
                resume.getId(),
                "RESUME"
        );
    }

    public void notifyCandidateOnContact(CandidateContact contact) {
        if (contact == null || contact.getCandidate() == null || contact.getCompany() == null) {
            log.warn("Skip candidate contact notification because contact data is incomplete");
            return;
        }
        User candidate = contact.getCandidate();
        String companyName = contact.getCompany().getCompanyName();

        String title = contact.getSubject();
        String message = String.format(
                "Nhà tuyển dụng từ %s vừa gửi lời mời trao đổi. Phản hồi qua email: %s",
                companyName, contact.getContactEmail()
        );

        createAndSendNotification(
                candidate,
                NotificationType.CANDIDATE_CONTACT,
                title,
                message,
                contact.getId(),
                "CANDIDATE_CONTACT"
        );
    }

    public void notifyEmployerOnJobModeration(Job job, boolean approved, String rejectReason) {
        notifyEmployerOnJobModeration(job, approved, rejectReason, 0);
    }

    public void notifyEmployerOnJobModeration(Job job, boolean approved, String rejectReason, int refundedPoints) {
        if (job == null || job.getCompany() == null) {
            log.warn("Skip job moderation notification because job/company data is incomplete");
            return;
        }
        User employer = job.getCompany().getEmployer();
        String companyName = job.getCompany().getCompanyName();

        NotificationType type = approved ? NotificationType.JOB_APPROVED : NotificationType.JOB_REJECTED;
        String title = approved
                ? "Tin tuyển dụng đã được duyệt"
                : "Tin tuyển dụng bị từ chối";

        String message;
        if (approved) {
            message = String.format(
                    "Tin tuyển dụng \"%s\" của %s đã được quản trị viên duyệt và hiển thị công khai.",
                    job.getName(), companyName
            );
        } else if (rejectReason != null && !rejectReason.isBlank()) {
            message = String.format(
                    "Tin tuyển dụng \"%s\" của %s đã bị từ chối duyệt. Lý do: %s",
                    job.getName(), companyName, rejectReason.trim()
            );
        } else {
            message = String.format(
                    "Tin tuyển dụng \"%s\" của %s đã bị từ chối duyệt.",
                    job.getName(), companyName
            );
        }
        if (!approved && refundedPoints > 0) {
            message += String.format(" Hệ thống đã hoàn lại %d điểm về tài khoản của bạn.", refundedPoints);
        }

        createAndSendNotification(
                employer,
                type,
                title,
                message,
                job.getId(),
                "JOB"
        );
    }

    public void notifyEmployerOnJobExpired(Job job) {
        if (job == null || job.getCompany() == null) {
            log.warn("Skip job expired notification because job/company data is incomplete");
            return;
        }
        User employer = job.getCompany().getEmployer();
        String companyName = job.getCompany().getCompanyName();
        String title = "Tin tuyển dụng đã hết hạn";
        String message = String.format(
                "Tin tuyển dụng \"%s\" của %s đã hết hạn vào ngày %s và ngừng hiển thị công khai. Bạn có thể gia hạn tin nếu vẫn cần tuyển.",
                job.getName(),
                companyName,
                job.getEndDate() != null ? job.getEndDate() : ""
        );
        createAndSendNotification(
                employer,
                NotificationType.JOB_EXPIRED,
                title,
                message,
                job.getId(),
                "JOB"
        );
    }

    public void notifyEmployerOnVerificationResult(CompanyVerification verification, boolean approved) {
        if (verification == null || verification.getCompany() == null) {
            log.warn("Skip verification notification because company data is incomplete");
            return;
        }
        User employer = verification.getCompany().getEmployer();
        String companyName = verification.getCompany().getCompanyName();

        NotificationType type = approved
                ? NotificationType.COMPANY_VERIFICATION_APPROVED
                : NotificationType.COMPANY_VERIFICATION_REJECTED;

        String title = approved
                ? "Xác thực công ty được chấp nhận"
                : "Xác thực công ty bị từ chối";

        String message;
        if (approved) {
            message = String.format("Yêu cầu xác thực công ty %s đã được quản trị viên chấp nhận.", companyName);
        } else if (verification.getRejectReason() != null && !verification.getRejectReason().isBlank()) {
            message = String.format(
                    "Yêu cầu xác thực công ty %s đã bị từ chối. Lý do: %s",
                    companyName, verification.getRejectReason()
            );
        } else {
            message = String.format("Yêu cầu xác thực công ty %s đã bị từ chối.", companyName);
        }

        createAndSendNotification(
                employer,
                type,
                title,
                message,
                verification.getId(),
                "COMPANY_VERIFICATION"
        );
    }

    public List<NotificationDTO> getMyNotifications() {
        User currentUser = userService.getCurrentUser();
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(currentUser.getId())
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public long getUnreadCount() {
        User currentUser = userService.getCurrentUser();
        return notificationRepository.countByRecipientIdAndIsReadFalse(currentUser.getId());
    }

    public NotificationDTO markAsRead(Long notificationId) {
        User currentUser = userService.getCurrentUser();
        Notification notification = notificationRepository.findByIdAndRecipientId(notificationId, currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Notification is not found"));
        if (!notification.isRead()) {
            notification.setRead(true);
            notification = notificationRepository.save(notification);
        }
        return toDTO(notification);
    }

    @Transactional
    public int markAllAsRead() {
        User currentUser = userService.getCurrentUser();
        return notificationRepository.markAllAsReadByRecipientId(currentUser.getId());
    }
}
