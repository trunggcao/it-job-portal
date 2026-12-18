package com.example.itjobportal.service;

import com.example.itjobportal.dto.CandidateContactRequest;
import com.example.itjobportal.dto.CandidateContactResponse;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.entity.CandidateContact;
import com.example.itjobportal.entity.CandidateProfile;
import com.example.itjobportal.entity.Company;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.repository.CandidateContactRepository;
import com.example.itjobportal.repository.CandidateProfileRepository;
import com.example.itjobportal.repository.CompanyRepository;
import com.example.itjobportal.repository.ProfileUnlockRepository;
import com.example.itjobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CandidateContactService {

    private final CandidateContactRepository candidateContactRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final ProfileUnlockRepository profileUnlockRepository;
    private final UserService userService;
    private final EmailService emailService;
    private final NotificationService notificationService;


    @Transactional
    public CandidateContactResponse sendContact(CandidateContactRequest request) {
        User hrUser = userService.getCurrentUser();
        if (hrUser.getRole() != EUserRole.ROLE_EMPLOYER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only employer can contact candidates");
        }

        Company company = companyRepository.findByEmployerId(hrUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Company is not found"));

        User candidate = resolveTargetCandidate(request);

        // contactEmail is always auto-filled from the authenticated HR user's profile.
        String contactEmail = hrUser.getEmail();

        CandidateContact contact = CandidateContact.builder()
                .company(company)
                .hrUser(hrUser)
                .candidate(candidate)
                .subject(request.getSubject().trim())
                .message(request.getMessage().trim())
                .contactEmail(contactEmail)
                .build();

        CandidateContact savedContact = candidateContactRepository.save(contact);

        notificationService.notifyCandidateOnContact(savedContact);
        dispatchContactEmailAfterCommit(savedContact);

        String candidateDisplayName = resolveCandidateDisplayNameForEmployer(hrUser.getId(), candidate);
        return toDTO(savedContact, candidateDisplayName);
    }

    @Transactional(readOnly = true)
    public PageResponse<CandidateContactResponse> getSentContacts(int page, int size) {
        User hrUser = userService.getCurrentUser();
        if (hrUser.getRole() != EUserRole.ROLE_EMPLOYER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only employer can view sent contacts");
        }

        Company company = companyRepository.findByEmployerId(hrUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Company is not found"));

        Pageable pageable = PageResponse.buildPageable(page, size);
        Page<CandidateContact> contactPage = candidateContactRepository.findByCompanyIdWithDetails(company.getId(), pageable);
        return PageResponse.from(contactPage.map(contact ->
                toDTO(contact, resolveCandidateDisplayNameForEmployer(hrUser.getId(), contact.getCandidate()))));
    }

    @Transactional(readOnly = true)
    public PageResponse<CandidateContactResponse> getReceivedContacts(int page, int size) {
        User candidate = userService.getCurrentUser();
        if (candidate.getRole() != EUserRole.ROLE_CANDIDATE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only candidate can view received contacts");
        }

        Pageable pageable = PageResponse.buildPageable(page, size);
        Page<CandidateContact> contactPage = candidateContactRepository.findByCandidateIdWithDetails(candidate.getId(), pageable);
        return PageResponse.from(contactPage.map(contact -> toDTO(contact, candidate.getFullName())));
    }

    private User resolveTargetCandidate(CandidateContactRequest request) {
        User candidate;
        if (request.getProfileId() != null) {
            CandidateProfile profile = candidateProfileRepository.findById(request.getProfileId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate profile is not found"));
            candidate = profile.getUser();
        } else {
            candidate = userRepository.findById(request.getCandidateId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate is not found"));
        }

        if (candidate == null || candidate.getRole() != EUserRole.ROLE_CANDIDATE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Target user is not a candidate");
        }
        return candidate;
    }

    private void dispatchContactEmailAfterCommit(CandidateContact contact) {
        String to = contact.getCandidate().getEmail();
        String subject = String.format("[%s] %s", contact.getCompany().getCompanyName(), contact.getSubject());
        String body = "Xin chào " + contact.getCandidate().getFullName() + ",\n\n"
                + "Bạn vừa nhận được lời mời trao đổi từ " + contact.getCompany().getCompanyName()
                + " (HR: " + contact.getHrUser().getFullName() + ").\n\n"
                + "Nội dung lời nhắn:\n"
                + contact.getMessage() + "\n\n"
                + "Vui lòng phản hồi trực tiếp qua email của nhà tuyển dụng: " + contact.getContactEmail();

        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    emailService.sendEmailAsync(to, subject, body);
                }
            });
        } else {
            emailService.sendEmailAsync(to, subject, body);
        }
    }

    private String resolveCandidateDisplayNameForEmployer(Long employerId, User candidate) {
        CandidateProfile profile = candidate.getCandidateProfile();
        if (profile != null && profileUnlockRepository.existsByEmployerIdAndProfileId(employerId, profile.getId())) {
            return candidate.getFullName();
        }
        String fullName = candidate.getFullName();
        if (fullName == null || fullName.isEmpty()) {
            return "***";
        }
        return fullName.replaceAll("(?<=\\b\\w)\\w+", "***");
    }

    private CandidateContactResponse toDTO(CandidateContact contact, String candidateDisplayName) {
        return CandidateContactResponse.builder()
                .id(contact.getId())
                .companyId(contact.getCompany().getId())
                .companyName(contact.getCompany().getCompanyName())
                .companyLogoUrl(contact.getCompany().getLogoUrl())
                .hrUserId(contact.getHrUser().getId())
                .hrName(contact.getHrUser().getFullName())
                .candidateId(contact.getCandidate().getId())
                .candidateName(candidateDisplayName)
                .subject(contact.getSubject())
                .message(contact.getMessage())
                .contactEmail(contact.getContactEmail())
                .createdAt(contact.getCreatedAt())
                .build();
    }
}
