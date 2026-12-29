package com.example.itjobportal.repository;

import com.example.itjobportal.entity.CandidateProfile;
import com.example.itjobportal.entity.Company;
import com.example.itjobportal.entity.Job;
import com.example.itjobportal.entity.ProfileUnlock;
import com.example.itjobportal.entity.Resume;
import com.example.itjobportal.entity.Skill;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.EJobLevel;
import com.example.itjobportal.enums.EJobStatus;
import com.example.itjobportal.enums.ETypeJob;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.enums.Estatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class CoreRepositoriesIntegrationTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private SkilllRepository skillRepository;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private ResumeRepository resumeRepository;
    @Autowired
    private CandidateProfileRepository candidateProfileRepository;
    @Autowired
    private ProfileUnlockRepository profileUnlockRepository;

    @Test
    void deductPointsIfEnough_shouldPreventNegativeBalanceAtomically() {
        User employer = userRepository.save(User.builder()
                .fullName("Employer A")
                .email("emp.atomic@corp.com")
                .password("hashed")
                .role(EUserRole.ROLE_EMPLOYER)
                .points(200)
                .isActive(true)
                .build());

        int firstDeduction = userRepository.deductPointsIfEnough(employer.getId(), 200);
        int secondDeduction = userRepository.deductPointsIfEnough(employer.getId(), 15);
        int refundedRows = userRepository.addPoints(employer.getId(), 200);

        User reloaded = userRepository.findById(employer.getId()).orElseThrow();
        assertEquals(1, firstDeduction);
        assertEquals(0, secondDeduction);
        assertEquals(1, refundedRows);
        assertEquals(200, reloaded.getPoints());
    }

    @Test
    void searchJobsAndExpirePastEndDateJobs_shouldFilterActiveNonExpiredAndCountResumes() {
        User employer = userRepository.save(User.builder()
                .fullName("HR")
                .email("hr.repo@corp.com")
                .password("pw")
                .role(EUserRole.ROLE_EMPLOYER)
                .isActive(true)
                .build());
        User candidate = userRepository.save(User.builder()
                .fullName("Cand")
                .email("cand.repo@mail.com")
                .password("pw")
                .role(EUserRole.ROLE_CANDIDATE)
                .isActive(true)
                .build());
        Company company = companyRepository.save(Company.builder()
                .companyName("Repo Tech")
                .address("HCM")
                .description("Software")
                .employer(employer)
                .active(true)
                .build());
        Skill javaSkill = skillRepository.save(Skill.builder().name("Java").build());

        LocalDate today = LocalDate.now();
        Job openJob = jobRepository.save(Job.builder()
                .name("Java Fresher Backend")
                .location("Ho Chi Minh")
                .level(EJobLevel.FRESHER)
                .typeJob(ETypeJob.FULL_TIME)
                .status(EJobStatus.OPEN)
                .isActive(true)
                .startDate(today.minusDays(2))
                .endDate(today.plusDays(15))
                .company(company)
                .skills(List.of(javaSkill))
                .build());
        Job pastJob = jobRepository.save(Job.builder()
                .name("Java Past Job")
                .location("Ho Chi Minh")
                .level(EJobLevel.FRESHER)
                .typeJob(ETypeJob.FULL_TIME)
                .status(EJobStatus.OPEN)
                .isActive(true)
                .startDate(today.minusDays(10))
                .endDate(today.minusDays(1))
                .company(company)
                .skills(List.of(javaSkill))
                .build());

        resumeRepository.save(Resume.builder()
                .email("cand.repo@mail.com")
                .url("https://cdn/cv1.pdf")
                .status(Estatus.PENDING)
                .user(candidate)
                .job(openJob)
                .build());
        resumeRepository.save(Resume.builder()
                .email("cand.repo@mail.com")
                .url("https://cdn/cv-withdrawn.pdf")
                .status(Estatus.WITHDRAWN)
                .user(candidate)
                .job(openJob)
                .build());

        Page<Job> searchPage = jobRepository.searchJobs(
                "java", "minh", EJobLevel.FRESHER, ETypeJob.FULL_TIME, today, PageRequest.of(0, 10));
        assertEquals(1, searchPage.getTotalElements());
        assertEquals(openJob.getId(), searchPage.getContent().get(0).getId());

        List<Object[]> counts = resumeRepository.countResumesByJobIds(List.of(openJob.getId()));
        assertEquals(1, counts.size());
        assertEquals(1L, ((Number) counts.get(0)[1]).longValue());

        List<Job> jobsToExpire = jobRepository.findJobsToExpire(today);
        assertEquals(1, jobsToExpire.size());
        assertEquals(pastJob.getId(), jobsToExpire.get(0).getId());

        int expiredCount = jobRepository.expirePastEndDateJobs(today);
        assertEquals(1, expiredCount);
        Job updatedPast = jobRepository.findById(pastJob.getId()).orElseThrow();
        assertEquals(EJobStatus.EXPIRED, updatedPast.getStatus());
        assertFalse(updatedPast.isActive());
    }

    @Test
    void searchCandidatesAndProfileUnlock_shouldFilterOpenToWorkAndEnforceUniqueUnlock() {
        User emp = userRepository.save(User.builder()
                .fullName("HR 2").email("hr2@corp.com").password("pw").role(EUserRole.ROLE_EMPLOYER).build());
        User candOpen = userRepository.save(User.builder()
                .fullName("Open Cand").email("open@mail.com").password("pw").role(EUserRole.ROLE_CANDIDATE).build());
        User candHidden = userRepository.save(User.builder()
                .fullName("Hidden Cand").email("hidden@mail.com").password("pw").role(EUserRole.ROLE_CANDIDATE).build());
        Skill spring = skillRepository.save(Skill.builder().name("Spring Boot").build());

        CandidateProfile openProfile = candidateProfileRepository.save(CandidateProfile.builder()
                .user(candOpen)
                .title("Spring Boot Developer")
                .yearsOfExperience(1)
                .isOpenToWork(true)
                .skills(List.of(spring))
                .build());
        candidateProfileRepository.save(CandidateProfile.builder()
                .user(candHidden)
                .title("Spring Boot Developer")
                .yearsOfExperience(2)
                .isOpenToWork(false)
                .skills(List.of(spring))
                .build());

        Page<CandidateProfile> page = candidateProfileRepository.searchCandidates(
                "spring", List.of(spring.getId()), 1, PageRequest.of(0, 10));
        assertEquals(1, page.getTotalElements());
        assertEquals(openProfile.getId(), page.getContent().get(0).getId());

        profileUnlockRepository.saveAndFlush(ProfileUnlock.builder()
                .employerId(emp.getId())
                .profileId(openProfile.getId())
                .build());

        assertThrows(DataIntegrityViolationException.class, () ->
                profileUnlockRepository.saveAndFlush(ProfileUnlock.builder()
                        .employerId(emp.getId())
                        .profileId(openProfile.getId())
                        .build()));
    }
}
