package com.example.itjobportal.service;

import com.example.itjobportal.dto.CompanyVerificationDTO;
import com.example.itjobportal.entity.Company;
import com.example.itjobportal.entity.CompanyVerification;
import com.example.itjobportal.enums.Estatus;
import com.example.itjobportal.repository.CompanyRepository;
import com.example.itjobportal.repository.CompanyVerificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CompanyVerificationService {

    private static final int MAX_LICENSE_IMAGES = 10;
    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");

    private final CompanyVerificationRepository companyVerificationRepository;
    private final CompanyRepository companyRepository;
    private final NotificationService notificationService;
    private final CloudinaryService cloudinaryService;
    private final UserService userService;

    public static List<String> resolveBusinessLicenseUrls(CompanyVerification verification) {
        if (verification.getBusinessLicenseUrls() != null && !verification.getBusinessLicenseUrls().isEmpty()) {
            return new ArrayList<>(verification.getBusinessLicenseUrls());
        }
        if (verification.getBusinessLicenseUrl() != null && !verification.getBusinessLicenseUrl().isBlank()) {
            return List.of(verification.getBusinessLicenseUrl());
        }
        return List.of();
    }

    public CompanyVerification toEntiy(CompanyVerificationDTO companyVerificationDTO ,Company company){

        Estatus finalStatus = companyVerificationDTO.getStatus() != null
                ? Estatus.valueOf(companyVerificationDTO.getStatus())
                : Estatus.PENDING;

        List<String> urls = companyVerificationDTO.getBusinessLicenseUrls() != null
                ? new ArrayList<>(companyVerificationDTO.getBusinessLicenseUrls())
                : new ArrayList<>();
        if (urls.isEmpty() && companyVerificationDTO.getBusinessLicenseUrl() != null
                && !companyVerificationDTO.getBusinessLicenseUrl().isBlank()) {
            urls.add(companyVerificationDTO.getBusinessLicenseUrl().trim());
        }

        return CompanyVerification.builder()
                .id(companyVerificationDTO.getId())
                .status(finalStatus)
                .taxCode(companyVerificationDTO.getTaxCode())
                .businessLicenseUrl(urls.isEmpty() ? companyVerificationDTO.getBusinessLicenseUrl() : urls.get(0))
                .businessLicenseUrls(urls)
                .rejectReason(companyVerificationDTO.getRejectReason())
                .company(company)
                .build();
    }

    public CompanyVerificationDTO toDTO(CompanyVerification companyVerification){
        List<String> urls = resolveBusinessLicenseUrls(companyVerification);
        String primaryUrl = !urls.isEmpty() ? urls.get(0) : companyVerification.getBusinessLicenseUrl();

        return CompanyVerificationDTO.builder()
                .id(companyVerification.getId())
                .status(companyVerification.getStatus().name())
                .taxCode(companyVerification.getTaxCode())
                .businessLicenseUrl(primaryUrl)
                .businessLicenseUrls(urls)
                .rejectReason(companyVerification.getRejectReason())
                .createdAt(companyVerification.getCreatedAt())

                // company
                .companyId(companyVerification.getCompany().getId())
                .companyName(companyVerification.getCompany().getCompanyName())

                //employer
                .employerId(companyVerification.getCompany().getEmployer().getId())
                .employerName(companyVerification.getCompany().getEmployer().getFullName())
                .build();
    }

    @Transactional
    public CompanyVerificationDTO createVerification(CompanyVerificationDTO companyVerificationDTO){
        if (companyVerificationDTO == null || companyVerificationDTO.getCompanyId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Company ID must not be null");
        }
        if (companyVerificationDTO.getTaxCode() == null || companyVerificationDTO.getTaxCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tax code must not be blank");
        }

        Long requesterId = companyVerificationDTO.getEmployerId() != null
                ? companyVerificationDTO.getEmployerId()
                : userService.getCurrentUser().getId();

        Company company = validateCompanyOwnership(companyVerificationDTO.getCompanyId(), requesterId);

        CompanyVerification companyVerification = toEntiy(companyVerificationDTO , company);
        companyVerification.setStatus(Estatus.PENDING);
        CompanyVerification saved = companyVerificationRepository.save(companyVerification);

        return toDTO(saved);
    }

    /**
     * Uploads multiple business license images to Cloudinary and creates a verification request.
     */
    @Transactional
    public CompanyVerificationDTO createVerificationWithImages(
            Long companyId,
            Long employerId,
            String taxCode,
            List<MultipartFile> files) {
        if (companyId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Company ID must not be null");
        }
        if (taxCode == null || taxCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tax code must not be blank");
        }
        validateImageFiles(files);

        Long requesterId = employerId != null ? employerId : userService.getCurrentUser().getId();
        Company company = validateCompanyOwnership(companyId, requesterId);

        List<String> uploadedUrls = new ArrayList<>();
        for (MultipartFile file : files) {
            String uploadedUrl = cloudinaryService.uploadFile(file, "company_verifications");
            uploadedUrls.add(uploadedUrl);
        }

        CompanyVerification verification = CompanyVerification.builder()
                .status(Estatus.PENDING)
                .taxCode(taxCode.trim())
                .businessLicenseUrl(uploadedUrls.get(0))
                .businessLicenseUrls(uploadedUrls)
                .company(company)
                .build();

        CompanyVerification saved = companyVerificationRepository.save(verification);
        return toDTO(saved);
    }

    private Company validateCompanyOwnership(Long companyId, Long requesterId) {
        if (requesterId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employer is not found");
        }
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Company is not found"));
        Long ownerId = company.getEmployer() != null ? company.getEmployer().getId() : null;
        if (!Objects.equals(ownerId, requesterId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to create verification");
        }
        return company;
    }

    private void validateImageFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one business license image is required");
        }
        if (files.size() > MAX_LICENSE_IMAGES) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You can upload at most " + MAX_LICENSE_IMAGES + " images at once"
            );
        }
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded image file must not be empty");
            }
            String contentType = file.getContentType();
            String filename = file.getOriginalFilename();
            boolean hasFilename = filename != null && !filename.isBlank();
            boolean isImageContentType = contentType != null && contentType.toLowerCase().startsWith("image/");
            boolean isOctetStream = "application/octet-stream".equalsIgnoreCase(contentType);
            boolean hasAllowedExtension = hasFilename && ALLOWED_IMAGE_EXTENSIONS.stream()
                    .anyMatch(ext -> filename.toLowerCase().endsWith(ext));

            if (hasFilename && !hasAllowedExtension) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Only image files (JPG, JPEG, PNG, WEBP, GIF) are allowed"
                );
            }
            if (!isImageContentType && !(hasAllowedExtension && (contentType == null || isOctetStream))) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Only image files (JPG, JPEG, PNG, WEBP, GIF) are allowed"
                );
            }
        }
    }

    @Transactional
    public CompanyVerificationDTO approveVerification(Long id){
        CompanyVerification companyVerification = companyVerificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Verification is not found"));

        Company company = companyRepository.findById(companyVerification.getCompany().getId())
                .orElseThrow( () -> new RuntimeException("Company is not found"));
        company.setActive(true);
        companyRepository.save(company);

        companyVerification.setStatus(Estatus.APPROVED);
        companyVerification = companyVerificationRepository.save(companyVerification);
        notificationService.notifyEmployerOnVerificationResult(companyVerification, true);
        return toDTO(companyVerification);
    }

    @Transactional
    public CompanyVerificationDTO rejectVerification(Long id, String rejectReason){
        CompanyVerification companyVerification = companyVerificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Verification is not found"));

        Company company = companyRepository.findById(companyVerification.getCompany().getId())
                .orElseThrow( () -> new RuntimeException("Company is not found"));
        company.setActive(false);
        companyRepository.save(company);

        companyVerification.setStatus(Estatus.REJECTED);
        companyVerification.setRejectReason(rejectReason);
        companyVerification = companyVerificationRepository.save(companyVerification);
        notificationService.notifyEmployerOnVerificationResult(companyVerification, false);
        return toDTO(companyVerification);
    }

    @Transactional(readOnly = true)
    public List<CompanyVerificationDTO> getAll(){
        List<CompanyVerification> companyVerifications = companyVerificationRepository.findAll();
        return companyVerifications.stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CompanyVerificationDTO> getHistory(Long id){
        Company company = companyRepository.findById(id)
                .orElseThrow( () -> new RuntimeException("Company is not found"));

        List<CompanyVerification> companyVerifications = companyVerificationRepository.findByCompanyId(id);
        return companyVerifications.stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CompanyVerificationDTO getById(Long id){
        CompanyVerification companyVerification = companyVerificationRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Companmy verification is not found"));
        return toDTO(companyVerification);
    }
}
