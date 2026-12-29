package com.example.itjobportal.service;

import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.ResumeDTO;
import com.example.itjobportal.entity.Company;
import com.example.itjobportal.entity.Job;
import com.example.itjobportal.entity.Resume;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.EJobStatus;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.enums.Estatus;
import com.example.itjobportal.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.text.Normalizer;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final JobService jobService;
    private final UserService userService;
    private final EmailService emailService;
    private final NotificationService notificationService;
    private final CloudinaryService cloudinaryService;

    @Value("${app.backend.url:http://localhost:5454}")
    private String backendUrl;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public record CvDownloadResult(byte[] content, String fileName) {
    }

    private Resume toEntity(ResumeDTO resumeDTO, User user, Job job){
        return Resume.builder()
                .email(user.getEmail())
                .url(resumeDTO.getUrl())
                .status(Estatus.valueOf(resumeDTO.getStatus()))
                .user(user)
                .job(job)
                .build();
    }

    private ResumeDTO toDTO(Resume resume){
        return ResumeDTO.builder()
                .id(resume.getId())
                .email(resume.getEmail())
                .url(resume.getUrl())
                .status(resume.getStatus().name())
                .userId(resume.getUser().getId())
                .userName(resume.getUser().getFullName())
                .jobId(resume.getJob().getId())
                .jobName(resume.getJob().getName())
                .createdAt(resume.getCreatedAt())
                .updateAt(resume.getUpdatedAt())
                .build();
    }

    @Transactional
    public ResumeDTO createResume(ResumeDTO resumeDTO, Long jobId){
        if (resumeDTO == null || resumeDTO.getUrl() == null || resumeDTO.getUrl().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CV URL must not be empty");
        }
        User currentUser = userService.getCurrentUser();
        Job job = jobService.findById(jobId);
        validateJobOpenForApplication(job);
        return saveAndNotifyResume(currentUser, job, resumeDTO.getUrl().trim());
    }

    /**
     * Uploads a PDF CV to Cloudinary and submits a job application.
     */
    @Transactional
    public ResumeDTO createResumeWithPdf(MultipartFile file, Long jobId) {
        validatePdfFile(file);
        User currentUser = userService.getCurrentUser();
        Job job = jobService.findById(jobId);
        validateJobOpenForApplication(job);
        String cvUrl = cloudinaryService.uploadFile(file, "cvs");
        return saveAndNotifyResume(currentUser, job, cvUrl);
    }

    private void validateJobOpenForApplication(Job job) {
        if (job.getStatus() == EJobStatus.EXPIRED
                || (job.getEndDate() != null && job.getEndDate().isBefore(LocalDate.now()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job has expired");
        }
        if (job.getStatus() == EJobStatus.CLOSED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job has been closed by the employer");
        }
        if ((job.getStatus() != null && job.getStatus() != EJobStatus.OPEN) || !job.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job is not open for applications");
        }
    }

    private ResumeDTO saveAndNotifyResume(User currentUser, Job job, String cvUrl) {
        Resume resume = Resume.builder()
                .email(currentUser.getEmail())
                .url(cvUrl)
                .status(Estatus.PENDING)
                .user(currentUser)
                .job(job)
                .build();

        Resume savedResume = resumeRepository.save(resume);
        sendApplicationSuccessEmail(currentUser, job, savedResume.getId());
        notificationService.notifyEmployerOnJobApplication(savedResume);
        return toDTO(savedResume);
    }

    private void validatePdfFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CV file must not be empty");
        }
        String originalFilename = file.getOriginalFilename();
        String contentType = file.getContentType();
        boolean hasFilename = originalFilename != null && !originalFilename.isBlank();
        boolean hasPdfExtension = hasFilename && originalFilename.toLowerCase().endsWith(".pdf");
        boolean isPdfContentType = "application/pdf".equalsIgnoreCase(contentType);
        boolean isOctetStream = "application/octet-stream".equalsIgnoreCase(contentType);

        if (hasFilename && !hasPdfExtension) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF files are allowed");
        }
        if (!isPdfContentType && !(hasPdfExtension && (contentType == null || isOctetStream))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF files are allowed");
        }
    }

    /**
     * Downloads the candidate CV and transitions status from PENDING to REVIEWING.
     */
    @Transactional
    public CvDownloadResult downloadCvAndMarkReviewing(Long resumeId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != EUserRole.ROLE_EMPLOYER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only employers can download candidate CVs");
        }

        Resume resume = getResumeEntityById(resumeId);
        validateJobEmployerOwnership(resume.getJob(), currentUser, "You do not have permission to download this CV");

        if (resume.getStatus() == Estatus.WITHDRAWN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ứng viên đã rút hồ sơ này");
        }

        if (resume.getUrl() == null || resume.getUrl().isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CV file URL is not available");
        }

        byte[] content = fetchFileFromUrl(resume.getUrl());

        if (resume.getStatus() == Estatus.PENDING) {
            resume.setStatus(Estatus.REVIEWING);
            Resume updatedResume = resumeRepository.save(resume);
            notificationService.notifyCandidateOnResumeReviewing(updatedResume);
        }

        return new CvDownloadResult(content, buildCvFileName(resume));
    }

    private byte[] fetchFileFromUrl(String fileUrl) {
        URI uri;
        try {
            uri = URI.create(fileUrl.trim());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid CV file URL");
        }

        String scheme = uri.getScheme();
        if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported CV file URL scheme");
        }

        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();
        try {
            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() < 200 || response.statusCode() >= 300
                    || response.body() == null || response.body().length == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Failed to download CV file from storage");
            }
            return response.body();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "CV download was interrupted");
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Failed to download CV file: " + ex.getMessage());
        }
    }

    private String buildCvFileName(Resume resume) {
        String rawName = (resume.getUser() != null && resume.getUser().getFullName() != null)
                ? resume.getUser().getFullName()
                : "";
        String asciiName = Normalizer.normalize(rawName, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .trim()
                .replaceAll("[^a-zA-Z0-9._-]+", "_")
                .replaceAll("^_+|_+$", "");
        if (asciiName.isBlank()) {
            asciiName = "candidate";
        }
        return "cv_" + asciiName + "_" + resume.getId() + ".pdf";
    }

    private void sendApplicationSuccessEmail(User user, Job job, Long resumeId) {
        try {
            String baseUrl = (backendUrl != null && !backendUrl.isBlank())
                    ? backendUrl.trim().replaceAll("/+$", "")
                    : "http://localhost:5454";
            String detailLink = baseUrl + "/api/v1.0/candidate/resumes/" + resumeId;
            String subject = "Bạn vừa ứng tuyển thành công vào " + job.getCompany().getCompanyName();
            String body = "Xin chào " + user.getFullName() + ",\n\n" +
                    "Hồ sơ của bạn đã được gửi đến " + job.getCompany().getCompanyName() + ".\n\n" +
                    "Bạn có thể nhấn vào đây để xem chi tiết: " + detailLink;

            emailService.sendEmail(user.getEmail(), subject, body);
        } catch (Exception e) {
            System.err.println("Không thể gửi email thông báo ứng tuyển: " + e.getMessage());
        }
    }



    public Resume getResumeEntityById(Long id) {
        return resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resume with id: " + id + " is not found"));
    }

    public ResumeDTO findById(Long id) {
        User currentUser = userService.getCurrentUser();
        Resume resume = getResumeEntityById(id);
        boolean isCandidateOwner = resume.getUser() != null && resume.getUser().getId().equals(currentUser.getId());
        boolean isEmployerOwner = isJobEmployerOwner(resume.getJob(), currentUser);
        if (!isCandidateOwner && !isEmployerOwner && currentUser.getRole() != EUserRole.ROLE_ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to view this resume");
        }
        return toDTO(resume);
    }

    @Transactional
    public ResumeDTO withdrawResume(Long id) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != EUserRole.ROLE_CANDIDATE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Chỉ ứng viên mới có thể rút hồ sơ");
        }

        Resume resume = getResumeEntityById(id);
        if (resume.getUser() == null || !resume.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền rút hồ sơ này");
        }

        Estatus currentStatus = resume.getStatus();
        if (currentStatus == Estatus.WITHDRAWN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hồ sơ này đã được rút trước đó");
        }
        if (currentStatus == Estatus.REVIEWING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nhà tuyển dụng đang xem xét hồ sơ này, không thể rút");
        }
        if (currentStatus != Estatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hồ sơ đã có kết quả, không thể rút");
        }

        resume.setStatus(Estatus.WITHDRAWN);
        Resume saved = resumeRepository.save(resume);
        notificationService.notifyEmployerOnResumeWithdrawn(saved);
        return toDTO(saved);
    }

    @Transactional
    public ResumeDTO updateResumeStatus(Long id, String statusName){
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != EUserRole.ROLE_EMPLOYER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only employers can update resume status");
        }
        Resume resume = getResumeEntityById(id);
        validateJobEmployerOwnership(resume.getJob(), currentUser, "You do not have permission to update this resume");

        if (statusName == null || statusName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trạng thái ứng tuyển không được để trống");
        }

        Estatus newStatus;
        try {
            newStatus = Estatus.valueOf(statusName.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trạng thái ứng tuyển không hợp lệ: " + statusName);
        }

        validateResumeStatusTransition(resume.getStatus(), newStatus);

        resume.setStatus(newStatus);
        Resume updatedResume = resumeRepository.save(resume);

        if (newStatus == Estatus.REVIEWING) {
            notificationService.notifyCandidateOnResumeReviewing(updatedResume);
        } else if (newStatus == Estatus.SUCCESS || newStatus == Estatus.REJECTED) {
            notificationService.notifyCandidateOnResumeDecision(updatedResume);
            sendResumeDecisionEmailAsync(updatedResume);
        }

        return toDTO(updatedResume);
    }

    private void validateResumeStatusTransition(Estatus currentStatus, Estatus newStatus) {
        if (currentStatus == Estatus.WITHDRAWN) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ứng viên đã rút hồ sơ này, không thể thay đổi trạng thái"
            );
        }
        if (currentStatus == Estatus.SUCCESS || currentStatus == Estatus.REJECTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Hồ sơ đã chốt ở trạng thái " + currentStatus.name() + ", không thể thay đổi lại"
            );
        }
        if (newStatus == Estatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Không thể chuyển ngược hồ sơ về trạng thái PENDING"
            );
        }
        if (newStatus != Estatus.REVIEWING && newStatus != Estatus.SUCCESS && newStatus != Estatus.REJECTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Trạng thái không được hỗ trợ cho hồ sơ (chỉ chấp nhận REVIEWING, SUCCESS, REJECTED)"
            );
        }
        if (currentStatus == newStatus) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Hồ sơ đang ở trạng thái " + currentStatus.name()
            );
        }
    }

    private void sendResumeDecisionEmailAsync(Resume resume) {
        String recipientEmail = (resume.getUser() != null && resume.getUser().getEmail() != null && !resume.getUser().getEmail().isBlank())
                ? resume.getUser().getEmail()
                : resume.getEmail();
        if (recipientEmail == null || recipientEmail.isBlank()) {
            return;
        }
        String candidateName = (resume.getUser() != null && resume.getUser().getFullName() != null)
                ? resume.getUser().getFullName()
                : "bạn";
        String jobName = resume.getJob() != null ? resume.getJob().getName() : "vị trí đã ứng tuyển";
        String companyName = (resume.getJob() != null && resume.getJob().getCompany() != null)
                ? resume.getJob().getCompany().getCompanyName()
                : "nhà tuyển dụng";

        boolean accepted = resume.getStatus() == Estatus.SUCCESS;
        String subject = accepted
                ? "[IT Job Portal] Hồ sơ ứng tuyển tại " + companyName + " đã được chấp nhận"
                : "[IT Job Portal] Kết quả hồ sơ ứng tuyển tại " + companyName;
        String body = accepted
                ? String.format(
                        "Xin chào %s,\n\nChúc mừng! Hồ sơ ứng tuyển vị trí %s tại %s đã được chấp nhận.\nNhà tuyển dụng có thể sớm liên hệ với bạn qua email hoặc hệ thống.",
                        candidateName, jobName, companyName
                )
                : String.format(
                        "Xin chào %s,\n\nCảm ơn bạn đã ứng tuyển vị trí %s tại %s.\nRất tiếc hồ sơ chưa phù hợp ở đợt tuyển này. Chúc bạn sớm tìm được cơ hội phù hợp!",
                        candidateName, jobName, companyName
                );
        emailService.sendEmailAsync(recipientEmail, subject, body);
    }

    @Transactional(readOnly = true)
    public PageResponse<ResumeDTO> getAllByJobId(Long id, int page, int size){
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != EUserRole.ROLE_EMPLOYER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only employers can view resumes for a job");
        }
        Job job = jobService.findById(id);
        if (job == null){
            throw new RuntimeException("job with id: "+ id +" is not found");
        }
        validateJobEmployerOwnership(job, currentUser, "You do not have permission to view resumes for this job");

        Pageable pageable = PageResponse.buildPageable(page, size);
        Page<Resume> resumes = resumeRepository.findByJobId(id, pageable);
        return PageResponse.from(resumes.map(this::toDTO));
    }

    private boolean isJobEmployerOwner(Job job, User currentUser) {
        Company company = job != null ? job.getCompany() : null;
        User jobEmployer = company != null ? company.getEmployer() : null;
        return jobEmployer != null && jobEmployer.getId().equals(currentUser.getId());
    }

    private void validateJobEmployerOwnership(Job job, User currentUser, String errorMessage) {
        if (!isJobEmployerOwner(job, currentUser)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, errorMessage);
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<ResumeDTO> getByCurrentUserId(int page, int size){
        User currentUser = userService.getCurrentUser();
        Pageable pageable = PageResponse.buildPageable(page, size);
        Page<Resume> resumes = resumeRepository.findByUserId(currentUser.getId(), pageable);
        return PageResponse.from(resumes.map(this::toDTO));
    }

}
