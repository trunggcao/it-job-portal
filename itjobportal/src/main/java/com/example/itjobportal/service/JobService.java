package com.example.itjobportal.service;

import com.example.itjobportal.dto.JobDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.SkillDTO;
import com.example.itjobportal.entity.Company;
import com.example.itjobportal.entity.Job;
import com.example.itjobportal.entity.Skill;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.EJobLevel;
import com.example.itjobportal.enums.EJobStatus;
import com.example.itjobportal.enums.ETypeJob;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.exception.InsufficientPointsException;
import com.example.itjobportal.repository.CompanyRepository;
import com.example.itjobportal.repository.JobRepository;
import com.example.itjobportal.repository.ResumeRepository;
import com.example.itjobportal.repository.SkilllRepository;
import com.example.itjobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobService {

    public static final int POINTS_PER_MONTH = 200;

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final SkilllRepository skilllRepository;
    private final ResumeRepository resumeRepository;
    private final UserService userService;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public Job toEntity(JobDTO jobDTO, Company company, List<Skill> skills, List<String> otherSkills) {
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
                .otherSkills(otherSkills)
                .typeJob(ETypeJob.valueOf(jobDTO.getTypeJob()))
                .requirement(jobDTO.getRequirement())
                .build();
    }

    public JobDTO toDTO(Job job) {
        return toDTO(job, 0L);
    }

    public JobDTO toDTO(Job job, Long applicationCount) {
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
                .status(resolveJobStatus(job).name())
                .applicationCount(applicationCount != null ? applicationCount : 0L)

                // update job
                .typeJob(job.getTypeJob().name())
                .requirement(job.getRequirement())
                .createdAt(job.getCreatedAt())
                .updateAt(job.getUpdatedAt())

                // company
                .companyId(job.getCompany() != null ? job.getCompany().getId() : null)
                .companyName(job.getCompany() != null ? job.getCompany().getCompanyName() : null)
                .companyLogoUrl(resolveCompanyLogoUrl(job.getCompany()))

                //skills
                .skills(job.getSkills() == null ? new ArrayList<>() : job.getSkills().stream()
                        .map(skill -> SkillDTO.builder()
                                .id(skill.getId())
                                .name(skill.getName())
                                .build())
                        .toList())
                .otherSkills(job.getOtherSkills() == null ? new ArrayList<>() : new ArrayList<>(job.getOtherSkills()))
                .build();
    }

    private String resolveCompanyLogoUrl(Company company) {
        if (company == null || company.getLogoUrl() == null || company.getLogoUrl().isBlank()) {
            return null;
        }
        return company.getLogoUrl().trim();
    }

    @Transactional
    public JobDTO createJob(JobDTO jobDTO) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != EUserRole.ROLE_EMPLOYER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only employer can create job");
        }

        Company company = companyRepository.findByEmployerId(currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Company is not found"));
        if (!company.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Công ty của bạn chưa được xác thực. Vui lòng hoàn tất xác thực doanh nghiệp trước khi đăng tin tuyển dụng."
            );
        }

        int months = calculateBillingMonths(jobDTO.getStartDate(), jobDTO.getEndDate());
        int requiredPoints = months * POINTS_PER_MONTH;
        int remainingPoints = deductEmployerPoints(currentUser, requiredPoints, months);

        List<Skill> skills = resolveSkillsFromDTO(jobDTO);
        List<String> otherSkills = normalizeOtherSkills(jobDTO.getOtherSkills(), skills);

        Job job = toEntity(jobDTO, company, skills, otherSkills);
        // New jobs always start as PENDING (isActive = false) until approved by Admin.
        job.setActive(false);
        job.setStatus(EJobStatus.PENDING);
        job.setPointsCharged(requiredPoints);
        job.setPointsRefunded(false);
        Job savedJob = jobRepository.save(job);

        JobDTO response = toDTO(savedJob);
        response.setPointsCharged(requiredPoints);
        response.setRemainingPoints(remainingPoints);
        return response;
    }

    @Transactional
    public JobDTO updateJob(Long id, JobDTO jobDTO) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != EUserRole.ROLE_EMPLOYER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only employer can update job");
        }

        Job existingJob = jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job is not found"));

        Company owningCompany = existingJob.getCompany();
        User employer = owningCompany != null ? owningCompany.getEmployer() : null;
        if (employer == null || !employer.getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to update this job");
        }
        if (jobDTO.getCompanyId() != null && !jobDTO.getCompanyId().equals(owningCompany.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot transfer this job to another company");
        }

        EJobStatus currentStatus = resolveJobStatus(existingJob);
        if (currentStatus == EJobStatus.CLOSED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không thể chỉnh sửa tin tuyển dụng đã đóng");
        }

        int newMonths = calculateBillingMonths(jobDTO.getStartDate(), jobDTO.getEndDate());
        int oldMonths = (existingJob.getStartDate() != null && existingJob.getEndDate() != null)
                ? calculateBillingMonths(existingJob.getStartDate(), existingJob.getEndDate())
                : newMonths;
        boolean wasRefunded = Boolean.TRUE.equals(existingJob.getPointsRefunded());
        int extraMonths = wasRefunded ? newMonths : Math.max(0, newMonths - oldMonths);
        int extraPoints = extraMonths * POINTS_PER_MONTH;

        if (extraPoints > 0 && jobDTO.getEndDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ngày kết thúc phải từ hôm nay trở đi để gửi duyệt lại hoặc gia hạn tin"
            );
        }

        Integer remainingPoints = employer.getPoints();
        if (extraPoints > 0) {
            remainingPoints = deductEmployerPoints(employer, extraPoints, extraMonths);
            existingJob = jobRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job is not found"));
            owningCompany = existingJob.getCompany();
            int currentCharged = existingJob.getPointsCharged() != null ? existingJob.getPointsCharged() : 0;
            existingJob.setPointsCharged(wasRefunded ? extraPoints : currentCharged + extraPoints);
            existingJob.setPointsRefunded(false);
        }

        List<Skill> skills = resolveSkillsFromDTO(jobDTO);
        List<String> otherSkills = normalizeOtherSkills(jobDTO.getOtherSkills(), skills);

        existingJob.setName(jobDTO.getName());
        existingJob.setLocation(jobDTO.getLocation());
        existingJob.setSalary(jobDTO.getSalary());
        existingJob.setLevel(EJobLevel.valueOf(jobDTO.getLevel()));
        existingJob.setDescription(jobDTO.getDescription());
        existingJob.setStartDate(jobDTO.getStartDate());
        existingJob.setEndDate(jobDTO.getEndDate());
        existingJob.setCompany(owningCompany);
        existingJob.setSkills(skills);
        existingJob.setOtherSkills(otherSkills);
        // new update
        existingJob.setRequirement(jobDTO.getRequirement());
        existingJob.setTypeJob(ETypeJob.valueOf(jobDTO.getTypeJob()));
        syncStatusOnUpdate(existingJob);

        Job updateJob = jobRepository.save(existingJob);

        JobDTO response = toDTO(updateJob, fetchApplicationCount(updateJob));
        response.setPointsCharged(extraPoints);
        response.setRemainingPoints(remainingPoints);
        return response;
    }

    private List<Skill> resolveSkillsFromDTO(JobDTO jobDTO) {
        if (jobDTO.getSkills() == null || jobDTO.getSkills().isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> skillIds = jobDTO.getSkills().stream()
                .map(SkillDTO::getId)
                .filter(Objects::nonNull)
                .toList();
        if (skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(skilllRepository.findAllById(skillIds));
    }

    private List<String> normalizeOtherSkills(List<String> otherSkills, List<Skill> existingSkills) {
        if (otherSkills == null || otherSkills.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> selectedNamesLower = existingSkills.stream()
                .map(Skill::getName)
                .filter(Objects::nonNull)
                .map(name -> name.trim().toLowerCase())
                .collect(Collectors.toSet());

        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String raw : otherSkills) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String trimmed = raw.trim();
            String lower = trimmed.toLowerCase();
            if (!selectedNamesLower.contains(lower)) {
                uniqueNames.putIfAbsent(lower, trimmed);
            }
        }
        return new ArrayList<>(uniqueNames.values());
    }

    private void syncStatusOnUpdate(Job job) {
        EJobStatus currentStatus = resolveJobStatus(job);
        if (job.getEndDate() != null && job.getEndDate().isBefore(LocalDate.now())) {
            job.setStatus(EJobStatus.EXPIRED);
            job.setActive(false);
            return;
        }
        if (currentStatus == EJobStatus.CLOSED) {
            job.setStatus(EJobStatus.CLOSED);
            job.setActive(false);
            return;
        }
        if (currentStatus == EJobStatus.REJECTED || currentStatus == EJobStatus.EXPIRED
                || (job.getOtherSkills() != null && !job.getOtherSkills().isEmpty())) {
            job.setStatus(EJobStatus.PENDING);
            job.setActive(false);
        } else {
            job.setStatus(currentStatus);
            job.setActive(currentStatus == EJobStatus.OPEN);
        }
    }

    /**
     * Calculates the number of 1-month billing periods (minimum 1 month, rounded up by calendar months).
     */
    public int calculateBillingMonths(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start date and end date must not be null");
        }
        if (endDate.isBefore(startDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must be on or after start date");
        }
        int months = 1;
        while (startDate.plusMonths(months).isBefore(endDate)) {
            months++;
        }
        return months;
    }

    private int deductEmployerPoints(User employer, int requiredPoints, int months) {
        int currentPoints = employer.getPoints() != null ? employer.getPoints() : 0;
        String errorMessage = String.format(
                "Số điểm hiện tại không đủ để đăng tin tuyển dụng (cần %d điểm cho %d tháng, hiện có %d điểm).",
                requiredPoints, months, currentPoints
        );
        if (currentPoints < requiredPoints) {
            throw new InsufficientPointsException(currentPoints, requiredPoints, errorMessage);
        }

        int updatedRows = userRepository.deductPointsIfEnough(employer.getId(), requiredPoints);
        if (updatedRows == 0) {
            int latestPoints = userRepository.findById(employer.getId())
                    .map(u -> u.getPoints() != null ? u.getPoints() : 0)
                    .orElse(0);
            throw new InsufficientPointsException(
                    latestPoints,
                    requiredPoints,
                    String.format(
                            "Số điểm hiện tại không đủ để đăng tin tuyển dụng (cần %d điểm cho %d tháng, hiện có %d điểm).",
                            requiredPoints, months, latestPoints
                    )
            );
        }
        return currentPoints - requiredPoints;
    }

    @Transactional(readOnly = true)
    public PageResponse<JobDTO> getAllJob(int page, int size) {
        Pageable pageable = PageResponse.buildPageable(page, size);
        Page<Job> jobPage = jobRepository.findAllJobs(pageable);
        return mapJobPage(jobPage);
    }

    private EJobStatus resolveJobStatus(Job job) {
        if (job.getStatus() != null) {
            return job.getStatus();
        }
        if (job.getEndDate() != null && job.getEndDate().isBefore(LocalDate.now())) {
            return EJobStatus.EXPIRED;
        }
        return job.isActive() ? EJobStatus.OPEN : EJobStatus.PENDING;
    }

    @Transactional(readOnly = true)
    public PageResponse<JobDTO> getJobsForAdmin(String status, Boolean isActive, int page, int size) {
        Pageable pageable = PageResponse.buildPageable(page, size);
        EJobStatus jobStatus = parseEnum(EJobStatus.class, status, "status");
        Page<Job> jobPage = jobRepository.findAllJobsForAdmin(jobStatus, isActive, pageable);
        return mapJobPage(jobPage);
    }

    @Transactional
    public JobDTO approveJob(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job is not found"));
        if (job.getStatus() == EJobStatus.CLOSED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot approve a closed job");
        }
        if (job.getEndDate() != null && job.getEndDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot approve an expired job");
        }
        boolean wasOpen = job.getStatus() == EJobStatus.OPEN && job.isActive();
        promoteOtherSkills(job);
        job.setStatus(EJobStatus.OPEN);
        job.setActive(true);
        Job savedJob = jobRepository.save(job);
        if (!wasOpen) {
            notificationService.notifyEmployerOnJobModeration(savedJob, true, null);
        }
        return toDTO(savedJob, fetchApplicationCount(savedJob));
    }

    private void promoteOtherSkills(Job job) {
        List<String> otherSkills = job.getOtherSkills();
        if (otherSkills == null || otherSkills.isEmpty()) {
            return;
        }

        List<Skill> jobSkills = job.getSkills() != null
                ? new ArrayList<>(job.getSkills())
                : new ArrayList<>();

        Set<Long> attachedSkillIds = jobSkills.stream()
                .map(Skill::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, Skill> newlyCreatedByLowerName = new HashMap<>();

        for (String rawName : otherSkills) {
            if (rawName == null || rawName.isBlank()) {
                continue;
            }
            String trimmedName = rawName.trim();
            String lowerKey = trimmedName.toLowerCase();

            Skill skill = newlyCreatedByLowerName.get(lowerKey);
            if (skill == null) {
                skill = skilllRepository.findFirstByNameIgnoreCase(trimmedName)
                        .orElseGet(() -> {
                            Skill created = skilllRepository.save(Skill.builder().name(trimmedName).build());
                            newlyCreatedByLowerName.put(lowerKey, created);
                            return created;
                        });
            }

            if (attachedSkillIds.add(skill.getId())) {
                jobSkills.add(skill);
            }
        }

        job.setSkills(jobSkills);
        job.getOtherSkills().clear();
    }

    private boolean isRefundEligible(Job job, User employer) {
        return employer != null
                && !Boolean.TRUE.equals(job.getPointsRefunded())
                && job.getPointsCharged() != null
                && job.getPointsCharged() > 0;
    }

    @Transactional
    public JobDTO rejectJob(Long id, String rejectReason) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job is not found"));
        EJobStatus previousStatus = resolveJobStatus(job);
        if (previousStatus != EJobStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only pending jobs can be rejected");
        }
        User employer = job.getCompany() != null ? job.getCompany().getEmployer() : null;
        int refundedPoints = 0;
        if (isRefundEligible(job, employer)) {
            refundedPoints = job.getPointsCharged();
            job.setPointsRefunded(true);
        }
        job.setStatus(EJobStatus.REJECTED);
        job.setActive(false);
        Job savedJob = jobRepository.save(job);
        JobDTO response = toDTO(savedJob, fetchApplicationCount(savedJob));
        notificationService.notifyEmployerOnJobModeration(savedJob, false, rejectReason, refundedPoints);
        if (refundedPoints > 0 && employer != null) {
            userRepository.addPoints(employer.getId(), refundedPoints);
            int basePoints = employer.getPoints() != null ? employer.getPoints() : 0;
            response.setRemainingPoints(basePoints + refundedPoints);
        }
        return response;
    }

    /**
     * Allows the owning employer to close a job early before its scheduled endDate.
     */
    @Transactional
    public JobDTO closeJob(Long id) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != EUserRole.ROLE_EMPLOYER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only employer can close job");
        }

        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job is not found"));

        User owner = job.getCompany() != null ? job.getCompany().getEmployer() : null;
        if (owner == null || !owner.getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to close this job");
        }

        EJobStatus currentStatus = resolveJobStatus(job);
        if (currentStatus == EJobStatus.EXPIRED
                || (job.getEndDate() != null && job.getEndDate().isBefore(LocalDate.now()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot close an expired job");
        }
        if (currentStatus == EJobStatus.REJECTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot close a rejected job");
        }
        if (currentStatus == EJobStatus.CLOSED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Job is already closed");
        }

        int refundedPoints = 0;
        if (currentStatus == EJobStatus.PENDING && isRefundEligible(job, owner)) {
            refundedPoints = job.getPointsCharged();
            job.setPointsRefunded(true);
        }

        job.setStatus(EJobStatus.CLOSED);
        job.setActive(false);
        Job savedJob = jobRepository.save(job);
        JobDTO response = toDTO(savedJob, fetchApplicationCount(savedJob));
        if (refundedPoints > 0) {
            userRepository.addPoints(owner.getId(), refundedPoints);
            int basePoints = owner.getPoints() != null ? owner.getPoints() : 0;
            response.setRemainingPoints(basePoints + refundedPoints);
        }
        return response;
    }

    @Transactional(readOnly = true)
    public PageResponse<JobDTO> getActiveJobs(int page, int size) {
        Pageable pageable = PageResponse.buildPageable(page, size);
        Page<Job> jobPage = jobRepository.findActiveJobs(LocalDate.now(), pageable);
        return mapJobPage(jobPage);
    }

    /**
     * Backfills missing job statuses on legacy rows and marks past-endDate jobs as EXPIRED.
     */
    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void deactivateExpiredJobs() {
        LocalDate today = LocalDate.now();
        jobRepository.backfillOpenStatus(today);
        jobRepository.backfillPendingStatus(today);
        List<Job> jobsToExpire = jobRepository.findJobsToExpire(today);
        if (jobsToExpire.isEmpty()) {
            return;
        }
        for (Job job : jobsToExpire) {
            job.setActive(false);
            job.setStatus(EJobStatus.EXPIRED);
        }
        jobRepository.saveAll(jobsToExpire);
        for (Job job : jobsToExpire) {
            notificationService.notifyEmployerOnJobExpired(job);
        }
        log.info("Marked {} expired job(s) as EXPIRED (isActive=false) and notified employers", jobsToExpire.size());
    }

    @Transactional
    public void deleteJob(Long id) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != EUserRole.ROLE_EMPLOYER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only employer can delete job");
        }
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "job with id: " + id + " is not found to delete"));
        User owner = job.getCompany() != null ? job.getCompany().getEmployer() : null;
        if (owner == null || !owner.getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to delete this job");
        }
        jobRepository.delete(job);
    }

    @Transactional(readOnly = true)
    public List<JobDTO> findByName(String keyword) {
        List<Job> jobs = jobRepository.findByNameContainingIgnoreCase(keyword);
        return mapJobList(jobs);
    }

    @Transactional(readOnly = true)
    public PageResponse<JobDTO> searchJobs(String name, String location, String level, String typeJob, int page, int size) {
        Pageable pageable = PageResponse.buildPageable(page, size);
        String normalizedName = normalizeFilter(name);
        String normalizedLocation = normalizeFilter(location);
        EJobLevel jobLevel = parseEnum(EJobLevel.class, level, "level");
        ETypeJob jobType = parseEnum(ETypeJob.class, typeJob, "typeJob");

        Page<Job> jobPage = jobRepository.searchJobs(
                normalizedName, normalizedLocation, jobLevel, jobType, LocalDate.now(), pageable);
        return mapJobPage(jobPage);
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

    @Transactional(readOnly = true)
    public JobDTO getById(Long id) {
        Job job = findById(id);
        return toDTO(job, fetchApplicationCount(job));
    }

    @Transactional(readOnly = true)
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
        return mapJobList(jobs);
    }

    @Transactional(readOnly = true)
    public List<JobDTO> getJobByCompanyId(Long id){
        List<Job> jobs = jobRepository.findByCompanyId(id);
        return mapJobList(jobs);
    }

    private PageResponse<JobDTO> mapJobPage(Page<Job> jobPage) {
        Map<Long, Long> counts = fetchApplicationCounts(jobPage.getContent());
        return PageResponse.from(jobPage.map(
                job -> toDTO(job, counts.getOrDefault(job.getId(), 0L))));
    }

    private List<JobDTO> mapJobList(List<Job> jobs) {
        Map<Long, Long> counts = fetchApplicationCounts(jobs);
        return jobs.stream()
                .map(job -> toDTO(job, counts.getOrDefault(job.getId(), 0L)))
                .toList();
    }

    private Long fetchApplicationCount(Job job) {
        if (job == null || job.getId() == null) {
            return 0L;
        }
        return fetchApplicationCounts(List.of(job)).getOrDefault(job.getId(), 0L);
    }

    private Map<Long, Long> fetchApplicationCounts(List<Job> jobs) {
        if (jobs == null || jobs.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> jobIds = jobs.stream()
                .map(Job::getId)
                .filter(Objects::nonNull)
                .toList();
        if (jobIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : resumeRepository.countResumesByJobIds(jobIds)) {
            Long jobId = (Long) row[0];
            Long count = ((Number) row[1]).longValue();
            counts.put(jobId, count);
        }
        return counts;
    }
}
