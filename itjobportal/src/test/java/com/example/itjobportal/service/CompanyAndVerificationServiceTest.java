package com.example.itjobportal.service;

import com.example.itjobportal.dto.CompanyDTO;
import com.example.itjobportal.dto.CompanyVerificationDTO;
import com.example.itjobportal.entity.Company;
import com.example.itjobportal.entity.CompanyVerification;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.enums.Estatus;
import com.example.itjobportal.repository.CompanyRepository;
import com.example.itjobportal.repository.CompanyVerificationRepository;
import com.example.itjobportal.repository.JobRepository;
import com.example.itjobportal.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanyAndVerificationServiceTest {

    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private JobRepository jobRepository;
    @Mock
    private UserService userService;
    @Mock
    private CloudinaryService cloudinaryService;
    @Mock
    private CompanyVerificationRepository verificationRepository;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private CompanyService companyService;

    @InjectMocks
    private CompanyVerificationService verificationService;

    @Test
    void createCompany_shouldEnforceEmployerRoleAndSingleCompanyRule() {
        User candidate = User.builder().id(1L).role(EUserRole.ROLE_CANDIDATE).build();
        when(userService.getCurrentUser()).thenReturn(candidate);

        CompanyDTO dto = CompanyDTO.builder().companyName("ABC").address("HCM").description("Desc").build();
        ResponseStatusException forbidden = assertThrows(ResponseStatusException.class,
                () -> companyService.createCompany(dto));
        assertEquals(HttpStatus.FORBIDDEN, forbidden.getStatusCode());

        User employerWithCompany = User.builder()
                .id(2L)
                .role(EUserRole.ROLE_EMPLOYER)
                .company(Company.builder().id(99L).build())
                .build();
        when(userService.getCurrentUser()).thenReturn(employerWithCompany);
        ResponseStatusException duplicate = assertThrows(ResponseStatusException.class,
                () -> companyService.createCompany(dto));
        assertEquals(HttpStatus.BAD_REQUEST, duplicate.getStatusCode());
    }

    @Test
    void createCompanyWithLogo_shouldUploadImageAndCreateInactiveCompany() {
        User employer = User.builder().id(2L).role(EUserRole.ROLE_EMPLOYER).build();
        MockMultipartFile logo = new MockMultipartFile("logo", "logo.png", "image/png", new byte[]{1, 2, 3});
        CompanyDTO dto = CompanyDTO.builder().companyName("VNG").address("HCM").description("Tech").build();

        when(userService.getCurrentUser()).thenReturn(employer);
        when(cloudinaryService.uploadImage(logo, "company_logos")).thenReturn("https://cdn/vng.png");
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> {
            Company c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        CompanyDTO created = companyService.createCompany(dto, logo);

        assertEquals(10L, created.getId());
        assertEquals("https://cdn/vng.png", created.getLogoUrl());
        assertFalse(created.getActive());
    }

    @Test
    void createVerificationWithImages_shouldValidateFileCountAndUploadUpToTenImages() {
        User owner = User.builder().id(5L).fullName("HR").role(EUserRole.ROLE_EMPLOYER).build();
        Company company = Company.builder().id(1L).companyName("Corp").employer(owner).build();

        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () ->
                        verificationService.createVerificationWithImages(1L, 5L, "123456", List.of())).getStatusCode());

        List<MultipartFile> elevenFiles = Collections.nCopies(11,
                new MockMultipartFile("files", "a.png", "image/png", new byte[]{1}));
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () ->
                        verificationService.createVerificationWithImages(1L, 5L, "123456", elevenFiles)).getStatusCode());

        MockMultipartFile img1 = new MockMultipartFile("files", "lic1.png", "image/png", new byte[]{1});
        MockMultipartFile img2 = new MockMultipartFile("files", "lic2.jpg", "image/jpeg", new byte[]{2});

        when(userService.getCurrentUser()).thenReturn(owner);
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(cloudinaryService.uploadFile(img1, "company_verifications")).thenReturn("https://cdn/1.png");
        when(cloudinaryService.uploadFile(img2, "company_verifications")).thenReturn("https://cdn/2.jpg");
        when(verificationRepository.save(any(CompanyVerification.class))).thenAnswer(inv -> {
            CompanyVerification v = inv.getArgument(0);
            v.setId(88L);
            return v;
        });

        CompanyVerificationDTO result = verificationService.createVerificationWithImages(
                1L, 5L, "0312345678", List.of(img1, img2));

        assertEquals(88L, result.getId());
        assertEquals("PENDING", result.getStatus());
        assertEquals(List.of("https://cdn/1.png", "https://cdn/2.jpg"), result.getBusinessLicenseUrls());

        User intruder = User.builder().id(99L).role(EUserRole.ROLE_CANDIDATE).build();
        when(userService.getCurrentUser()).thenReturn(intruder);
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () ->
                        verificationService.createVerificationWithImages(1L, 5L, "0312345678", List.of(img1))).getStatusCode());
    }

    @Test
    void companyMutations_shouldRejectSpoofedEmployerAndNonOwners() {
        User owner = User.builder().id(2L).role(EUserRole.ROLE_EMPLOYER).build();
        User other = User.builder().id(3L).role(EUserRole.ROLE_EMPLOYER).build();
        Company company = Company.builder().id(10L).companyName("Corp").employer(owner).build();

        when(userService.getCurrentUser()).thenReturn(other);
        CompanyDTO spoofedCreate = CompanyDTO.builder().companyName("Corp").employerId(2L).build();
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> companyService.createCompany(spoofedCreate)).getStatusCode());

        when(companyRepository.findById(10L)).thenReturn(Optional.of(company));
        CompanyDTO updateDto = CompanyDTO.builder().companyName("Hacked").address("HCM").description("D").build();
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> companyService.updateCompany(10L, updateDto)).getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> companyService.deleteCompany(10L)).getStatusCode());
        verify(companyRepository, never()).delete(any());
    }

    @Test
    void approveAndRejectVerification_shouldUpdateCompanyActiveStatusAndNotify() {
        User owner = User.builder().id(5L).fullName("HR").build();
        Company company = Company.builder().id(1L).companyName("Corp").employer(owner).active(false).build();
        CompanyVerification verification = CompanyVerification.builder()
                .id(77L)
                .status(Estatus.PENDING)
                .taxCode("123")
                .businessLicenseUrl("https://cdn/1.png")
                .company(company)
                .build();

        when(verificationRepository.findById(77L)).thenReturn(Optional.of(verification));
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(verificationRepository.save(any(CompanyVerification.class))).thenAnswer(inv -> inv.getArgument(0));

        CompanyVerificationDTO approved = verificationService.approveVerification(77L);
        assertEquals("APPROVED", approved.getStatus());
        assertTrue(company.isActive());
        verify(notificationService).notifyEmployerOnVerificationResult(verification, true);

        CompanyVerificationDTO rejected = verificationService.rejectVerification(77L, "Ảnh mờ");
        assertEquals("REJECTED", rejected.getStatus());
        assertEquals("Ảnh mờ", rejected.getRejectReason());
        assertFalse(company.isActive());
        verify(notificationService).notifyEmployerOnVerificationResult(verification, false);
    }
}
