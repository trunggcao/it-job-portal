package com.example.itjobportal.controller;

import com.example.itjobportal.config.JwtDecoderConfiguration;
import com.example.itjobportal.config.SecurityConfig;
import com.example.itjobportal.dto.CompanyDTO;
import com.example.itjobportal.dto.CompanyVerificationDTO;
import com.example.itjobportal.dto.JobDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.ResumeDTO;
import com.example.itjobportal.dto.SkillDTO;
import com.example.itjobportal.dto.UserDTO;
import com.example.itjobportal.entity.Blog;
import com.example.itjobportal.entity.BlogCategory;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.exception.GlobalExceptionHandler;
import com.example.itjobportal.exception.InsufficientPointsException;
import com.example.itjobportal.service.BlogCategoryService;
import com.example.itjobportal.service.BlogService;
import com.example.itjobportal.service.CandidateProfileService;
import com.example.itjobportal.service.CompanyService;
import com.example.itjobportal.service.CompanyVerificationService;
import com.example.itjobportal.service.CustomerUserDetailsService;
import com.example.itjobportal.service.JobService;
import com.example.itjobportal.service.ResumeService;
import com.example.itjobportal.service.SkillService;
import com.example.itjobportal.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        UserController.class,
        JobController.class,
        CompanyController.class,
        BlogController.class,
        BlogCategoryController.class,
        AdminBlogController.class,
        AdminController.class,
        CandidateProfileController.class,
        CandidateResumeController.class,
        CompanyVerificationController.class,
        SkillController.class
})
@Import({CoreApiMockMvcTest.TestSecuritySupport.class, SecurityConfig.class, GlobalExceptionHandler.class})
class CoreApiMockMvcTest {

    @TestConfiguration
    @EnableWebSecurity
    static class TestSecuritySupport {
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerUserDetailsService customerUserDetailsService;
    @MockitoBean
    private JwtDecoderConfiguration jwtDecoderConfiguration;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private JobService jobService;
    @MockitoBean
    private CandidateProfileService candidateProfileService;
    @MockitoBean
    private CompanyVerificationService companyVerificationService;
    @MockitoBean
    private ResumeService resumeService;
    @MockitoBean
    private CompanyService companyService;
    @MockitoBean
    private BlogService blogService;
    @MockitoBean
    private BlogCategoryService blogCategoryService;
    @MockitoBean
    private SkillService skillService;

    private SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor jwtWithRole(String email, String role) {
        return SecurityMockMvcRequestPostProcessors.jwt()
                .authorities(new SimpleGrantedAuthority(role))
                .jwt(jwt -> jwt.subject(email).claim("roles", List.of(role)));
    }

    @Test
    void registerAndActivate_shouldBePublicAndReturnExpectedStatuses() throws Exception {
        when(userService.registerUser(any(UserDTO.class))).thenReturn(
                UserDTO.builder().id(1L).email("new@mail.com").isActive(false).points(0).role(EUserRole.ROLE_CANDIDATE).build());
        when(userService.activeUser("valid-tok")).thenReturn(true);
        when(userService.activeUser("bad-tok")).thenReturn(false);

        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Nguyen Van A",
                                  "email": "new@mail.com",
                                  "password": "password123",
                                  "role": "ROLE_CANDIDATE"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isActive").value(false))
                .andExpect(jsonPath("$.points").value(0));

        mockMvc.perform(get("/activate").param("token", "valid-tok"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/activate").param("token", "bad-tok"))
                .andExpect(status().isNotFound());
    }

    @Test
    void login_shouldRejectInactiveAccountWith403() throws Exception {
        when(userService.isAccountActive("inactive@mail.com")).thenReturn(false);

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "inactive@mail.com", "password": "password123"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Account is not active. Please activate your account."));
    }

    @Test
    void getActiveJobs_shouldBePublicAndCreateJobShouldEnforceRbacAndValidation() throws Exception {
        when(jobService.getActiveJobs(0, 10)).thenReturn(
                PageResponse.<JobDTO>builder().content(List.of()).page(0).size(10).totalElements(0).totalPages(0).build());

        mockMvc.perform(get("/jobs/active"))
                .andExpect(status().isOk());

        // Unauthenticated -> 401
        mockMvc.perform(post("/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        // Candidate cannot create job -> 403
        mockMvc.perform(post("/jobs")
                        .with(jwtWithRole("cand@mail.com", "ROLE_CANDIDATE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        // Employer with invalid DTO (missing fields & endDate < startDate) -> 400 VALIDATION_ERROR
        mockMvc.perform(post("/jobs")
                        .with(jwtWithRole("hr@corp.com", "ROLE_EMPLOYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "location": "HCM",
                                  "salary": -5,
                                  "level": "FRESHER",
                                  "description": "Desc",
                                  "requirement": "Req",
                                  "typeJob": "FULL_TIME",
                                  "startDate": "2026-12-20",
                                  "endDate": "2026-12-10",
                                  "active": false,
                                  "isActive": false,
                                  "skills": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.salary").exists())
                .andExpect(jsonPath("$.fieldErrors.skills").exists());

        // Employer with insufficient points -> 400 INSUFFICIENT_POINTS
        when(jobService.createJob(any(JobDTO.class)))
                .thenThrow(new InsufficientPointsException(50, 200));
        mockMvc.perform(post("/jobs")
                        .with(jwtWithRole("hr@corp.com", "ROLE_EMPLOYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Java Intern",
                                  "location": "HCM",
                                  "salary": 500,
                                  "level": "INTERN",
                                  "description": "Spring Boot",
                                  "requirement": "Java 21",
                                  "typeJob": "FULL_TIME",
                                  "startDate": "%s",
                                  "endDate": "%s",
                                  "active": false,
                                  "isActive": false,
                                  "skills": [{"id": 1, "name": "Java"}]
                                }
                                """.formatted(LocalDate.now(), LocalDate.now().plusDays(15))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INSUFFICIENT_POINTS"))
                .andExpect(jsonPath("$.currentPoints").value(50))
                .andExpect(jsonPath("$.requiredPoints").value(200));
    }

    @Test
    void adminEndpoints_shouldAllowOnlyAdminAndRejectEmployerWith403() throws Exception {
        when(jobService.approveJob(10L)).thenReturn(JobDTO.builder().id(10L).status("OPEN").isActive(true).build());

        mockMvc.perform(put("/admin/jobs/10/approve")
                        .with(jwtWithRole("hr@corp.com", "ROLE_EMPLOYER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/admin/jobs/10/approve")
                        .with(jwtWithRole("admin@portal.com", "ROLE_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void jobBillingVerificationAndUnlockEndpoints_shouldWorkThroughControllers() throws Exception {
        when(jobService.calculateBillingMonths(LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1))).thenReturn(1);
        when(jobService.closeJob(10L)).thenReturn(JobDTO.builder().id(10L).status("CLOSED").isActive(false).build());
        when(candidateProfileService.unlockProfile(3L, 101L)).thenReturn(85);

        mockMvc.perform(get("/jobs/calculate-points")
                        .with(jwtWithRole("hr@corp.com", "ROLE_EMPLOYER"))
                        .param("startDate", "2026-12-01")
                        .param("endDate", "2027-01-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.months").value(1))
                .andExpect(jsonPath("$.totalPoints").value(200));

        mockMvc.perform(patch("/jobs/10/close")
                        .with(jwtWithRole("hr@corp.com", "ROLE_EMPLOYER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        mockMvc.perform(post("/candidate/profiles/unlock")
                        .with(jwtWithRole("hr@corp.com", "ROLE_EMPLOYER"))
                        .param("employerId", "3")
                        .param("profileId", "101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deductedPoints").value(15))
                .andExpect(jsonPath("$.remainingPoints").value(85));
    }

    @Test
    void publicCompanyAndBlogDetailEndpoints_shouldBeAccessibleWithoutAuthWhileAdminBlogsStayProtected() throws Exception {
        when(companyService.getCompanyById(1L)).thenReturn(CompanyDTO.builder().id(1L).companyName("FPT Software").build());
        when(jobService.getJobByCompanyId(1L)).thenReturn(List.of(JobDTO.builder().id(10L).name("Java Dev").build()));

        Blog sampleBlog = new Blog();
        sampleBlog.setId(5L);
        sampleBlog.setTitle("Spring Boot 4");
        when(blogService.getPublishedBlogDetail(5L)).thenReturn(sampleBlog);
        when(blogCategoryService.getAllCategories()).thenReturn(List.of(new BlogCategory()));
        when(blogService.getPublishedBlogsByCategory(1L, 0, 10)).thenReturn(
                PageResponse.<Blog>builder().content(List.of(sampleBlog)).page(0).size(10).totalElements(1).totalPages(1).build());
        when(blogService.getAllBlogs(0, 10)).thenReturn(
                PageResponse.<Blog>builder().content(List.of(sampleBlog)).page(0).size(10).totalElements(1).totalPages(1).build());

        mockMvc.perform(get("/companies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("FPT Software"));

        mockMvc.perform(get("/jobs/companies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Java Dev"));

        mockMvc.perform(get("/jobs/employer/my-jobs"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/blogs/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Spring Boot 4"));

        mockMvc.perform(get("/blogs/categories"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/blogs/category/1"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/blogs/admin"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/blogs/admin")
                        .with(jwtWithRole("hr@corp.com", "ROLE_EMPLOYER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/blogs/admin")
                        .with(jwtWithRole("admin@portal.com", "ROLE_ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void verificationAdminAndSkillMutationEndpoints_shouldRequireAdminRole() throws Exception {
        when(companyVerificationService.getAll(0, 10)).thenReturn(
                PageResponse.<CompanyVerificationDTO>builder().content(List.of()).page(0).size(10).totalElements(0).totalPages(0).build());
        when(companyVerificationService.approveVerification(1L)).thenReturn(
                CompanyVerificationDTO.builder().id(1L).status("APPROVED").build());
        when(companyVerificationService.rejectVerification(1L, "Invalid license")).thenReturn(
                CompanyVerificationDTO.builder().id(1L).status("REJECTED").build());
        when(skillService.getAllSkill()).thenReturn(List.of(SkillDTO.builder().id(1L).name("Java").build()));
        when(skillService.createSkill(any(SkillDTO.class))).thenReturn(SkillDTO.builder().id(18L).name("Kubernetes").build());
        when(skillService.updateSkill(eq(18L), any(SkillDTO.class))).thenReturn(SkillDTO.builder().id(18L).name("Docker").build());

        mockMvc.perform(get("/verifications/admin"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/verifications/admin")
                        .with(jwtWithRole("cand@mail.com", "ROLE_CANDIDATE")))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/verifications/admin/approve-verification/1")
                        .with(jwtWithRole("cand@mail.com", "ROLE_CANDIDATE")))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/verifications/admin/reject-verification/1")
                        .with(jwtWithRole("hr@corp.com", "ROLE_EMPLOYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rejectReason\":\"Invalid license\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/verifications/admin")
                        .with(jwtWithRole("admin@portal.com", "ROLE_ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(put("/verifications/admin/approve-verification/1")
                        .with(jwtWithRole("admin@portal.com", "ROLE_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
        mockMvc.perform(put("/verifications/admin/reject-verification/1")
                        .with(jwtWithRole("admin@portal.com", "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rejectReason\":\"Invalid license\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));

        mockMvc.perform(get("/skills")
                        .with(jwtWithRole("cand@mail.com", "ROLE_CANDIDATE")))
                .andExpect(status().isOk());
        mockMvc.perform(post("/skills")
                        .with(jwtWithRole("cand@mail.com", "ROLE_CANDIDATE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kubernetes\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/skills/18")
                        .with(jwtWithRole("hr@corp.com", "ROLE_EMPLOYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Docker\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/skills")
                        .with(jwtWithRole("admin@portal.com", "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kubernetes\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Kubernetes"));
        mockMvc.perform(put("/skills/18")
                        .with(jwtWithRole("admin@portal.com", "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Docker\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Docker"));
    }

    @Test
    void withdrawResumeEndpoint_shouldRequireAuthAndDelegateToService() throws Exception {
        when(resumeService.withdrawResume(55L))
                .thenReturn(ResumeDTO.builder().id(55L).status("WITHDRAWN").build());

        mockMvc.perform(put("/candidate/resumes/55/withdraw"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/candidate/resumes/55/withdraw")
                        .with(jwtWithRole("cand@mail.com", "ROLE_CANDIDATE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WITHDRAWN"));
    }
}
