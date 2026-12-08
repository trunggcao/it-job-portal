package com.example.itjobportal.service;

import com.example.itjobportal.dto.JobDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.SkillDTO;
import com.example.itjobportal.entity.Company;
import com.example.itjobportal.entity.Job;
import com.example.itjobportal.entity.Skill;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.EJobLevel;
import com.example.itjobportal.enums.ETypeJob;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.repository.CompanyRepository;
import com.example.itjobportal.repository.JobRepository;
import com.example.itjobportal.repository.SkilllRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final SkilllRepository skilllRepository;
    private final UserService userService;

    public Job toEntity(JobDTO jobDTO, Company company, List<Skill> skills) {
        return Job.builder()
                .id(jobDTO.getId())
                .name(jobDTO.getName())
                .location(jobDTO.getLocation())
                .salary(jobDTO.getSalary())
                .level(EJobLevel.valueOf(jobDTO.getLevel()))
                .description(jobDTO.getDescription())
                .startDate(jobDTO.getStartDate())
                .endDate(jobDTO.getEndDate())
                .isActive(jobDTO.isActive())
                .company(company)
                .skills(skills)
                .typeJob(ETypeJob.valueOf(jobDTO.getTypeJob()))
                .requirement(jobDTO.getRequirement())
                .build();
    }

    public JobDTO toDTO(Job job) {
        return JobDTO.builder()
                .id(job.getId())
                .name(job.getName())
                .location(job.getLocation())
                .salary(job.getSalary())
                .level(job.getLevel().name())
                .description(job.getDescription())
                .startDate(job.getStartDate())
                .endDate(job.getEndDate())
                .isActive(job.isActive())

                // update job
                .typeJob(job.getTypeJob().name())
                .requirement(job.getRequirement())
                .createdAt(job.getCreatedAt())
                .updateAt(job.getUpdatedAt())

                // company
                .companyId(job.getCompany().getId())
                .companyName(job.getCompany().getCompanyName())

                //skills
                .skills(job.getSkills().stream()
                        .map(skill -> SkillDTO.builder()
                                .id(skill.getId())
                                .name(skill.getName())
                                .build())
                        .toList())
                .build();
    }

    public JobDTO createJob(JobDTO jobDTO) {

        User curentUser = userService.getCurrentUser();

        Company company = companyRepository.findByEmployerId(curentUser.getId())
                .orElseThrow(() -> new RuntimeException("Company is not found"));

        List<Long> skillIds = jobDTO.getSkills().stream()
                .map(SkillDTO::getId)
                .toList();

        List<Skill> skills = skilllRepository.findAllById(skillIds);

        Job job = toEntity(jobDTO, company, skills);
        Job savedJob = jobRepository.save(job);

        return toDTO(savedJob);
    }

    public JobDTO updateJob(Long id, JobDTO jobDTO) {
        Job existingJob = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job is not found"));

        Company company = companyRepository.findById(jobDTO.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company is not found"));

        List<Long> skillIds = jobDTO.getSkills().stream()
                .map(SkillDTO::getId)
                .toList();

        List<Skill> skills = skilllRepository.findAllById(skillIds);

        existingJob.setName(jobDTO.getName());
        existingJob.setLocation(jobDTO.getLocation());
        existingJob.setSalary(jobDTO.getSalary());
        existingJob.setLevel(EJobLevel.valueOf(jobDTO.getLevel()));
        existingJob.setDescription(jobDTO.getDescription());
        existingJob.setStartDate(jobDTO.getStartDate());
        existingJob.setEndDate(jobDTO.getEndDate());
        existingJob.setCompany(company);
        existingJob.setSkills(skills);
        // new update
        existingJob.setRequirement(jobDTO.getRequirement());
        existingJob.setTypeJob(ETypeJob.valueOf(jobDTO.getTypeJob()));

        Job updateJob = jobRepository.save(existingJob);

        return toDTO(updateJob);
    }

    @Transactional(readOnly = true)
    public PageResponse<JobDTO> getAllJob(int page, int size) {
        Pageable pageable = buildPageable(page, size);
        Page<Job> jobPage = jobRepository.findAllJobs(pageable);
        return PageResponse.from(jobPage.map(this::toDTO));
    }

    @Transactional
    public void deleteJob(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new RuntimeException("job with id: " + id + " is not found to delete");
        }
        jobRepository.deleteById(id);
    }

    public List<JobDTO> findByName(String keyword) {
        List<Job> jobs = jobRepository.findByNameContainingIgnoreCase(keyword);

        return jobs.stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<JobDTO> searchJobs(String name, String location, String level, String typeJob, int page, int size) {
        Pageable pageable = buildPageable(page, size);
        String normalizedName = normalizeFilter(name);
        String normalizedLocation = normalizeFilter(location);
        EJobLevel jobLevel = parseEnum(EJobLevel.class, level, "level");
        ETypeJob jobType = parseEnum(ETypeJob.class, typeJob, "typeJob");

        Page<Job> jobPage = jobRepository.searchJobs(normalizedName, normalizedLocation, jobLevel, jobType, pageable);
        return PageResponse.from(jobPage.map(this::toDTO));
    }

    private Pageable buildPageable(int page, int size) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page index must not be less than 0");
        }
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page size must be between 1 and 100");
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private String normalizeFilter(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private <T extends Enum<T>> T parseEnum(Class<T> enumClass, String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(enumClass, value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid " + fieldName + ": " + value
            );
        }
    }

    public Job findById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job with id:" + id + " is not found"));
    }

    public JobDTO getById(Long id) {
        Job job = findById(id);
        return toDTO(job);
    }

    public List<JobDTO> getJobByCurrentEmployer() {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != EUserRole.ROLE_EMPLOYER) {
            throw new RuntimeException("Only Employer can use this method");
        }
        Company myCompany = currentUser.getCompany();
        if (myCompany == null) {
            return Collections.emptyList();
        }
        List<Job> jobs = jobRepository.findByCompany(myCompany);
        return jobs.stream()
                .map(this::toDTO)
                .toList();
    }

    public List<JobDTO> getJobByCompanyId(Long id){
        List<Job> jobs = jobRepository.findByCompanyId(id);
        return jobs.stream()
                .map(this::toDTO)
                .toList();
    }
}
