package com.example.itjobportal.service;

import com.example.itjobportal.dto.CandidateProfileDTO;
import com.example.itjobportal.dto.CandidateSearchResponseDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.ProjectDTO;
import com.example.itjobportal.dto.SkillDTO;
import com.example.itjobportal.entity.*;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.exception.InsufficientPointsException;
import com.example.itjobportal.repository.CandidateProfileRepository;
import com.example.itjobportal.repository.ProfileUnlockRepository;
import com.example.itjobportal.repository.SkilllRepository;
import com.example.itjobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CandidateProfileService {

    public static final int UNLOCK_PROFILE_COST = 15;

    private final CandidateProfileRepository candidateProfileRepository;
    private final UserRepository userRepository;
    private final SkilllRepository skillRepository;
    private final ProfileUnlockRepository profileUnlockRepository;
    private final ProjectService projectService;
    private final UserService userService;

    public CandidateProfile toEntity(CandidateProfileDTO dto, User user,
                                     List<Skill> skills, List<Project> projects){
        return CandidateProfile.builder()
                .title(dto.getTitle())
                .yearsOfExperience(dto.getYearsOfExperience())
                .isOpenToWork(dto.getIsOpenToWork() != null ? dto.getIsOpenToWork() : false)
                .user(user)
                .skills(skills)
                .projects(projects != null ? projects : new ArrayList<>())
                .build();
    }

    public CandidateProfileDTO toDTO(CandidateProfile enity){
        List<SkillDTO> skillDTOs = enity.getSkills() == null ? new ArrayList<>() :
                enity.getSkills().stream()
                        .map(s -> SkillDTO.builder()
                                .id(s.getId())
                                .name(s.getName())
                                .build())
                        .toList();
        List<ProjectDTO> projectDTOs = enity.getProjects() == null ? new ArrayList<>() :
                enity.getProjects().stream()
                        .map(project -> projectService.toDTO(project, true))
                        .toList();
        return CandidateProfileDTO.builder()
                .id(enity.getId())
                .title(enity.getTitle())
                .yearsOfExperience(enity.getYearsOfExperience())
                .isOpenToWork(enity.getIsOpenToWork())
                .skills(skillDTOs)
                .projects(projectDTOs)
                .createdAt(enity.getCreatedAt())
                .updateAt(enity.getUpdatedAt())
                .build();
    }

    private String maskText(String text, boolean isEmail) {
        if (text == null || text.isEmpty()) return "***";

        if (isEmail) {
            return text.replaceAll("(?<=.{2}).(?=[^@]*?@)", "*");
        } else {
            return text.replaceAll("(?<=\\b\\w)\\w+", "***");
        }
    }

    public CandidateSearchResponseDTO toResponseDTO(CandidateProfile profile, boolean isUnlocked) {

        User user = profile.getUser();

        // Dự án hiển thị để thu hút nhà tuyển dụng, nhưng linkProjects bị che mờ nếu chưa unlock
        List<ProjectDTO> projectDTOs = profile.getProjects() == null ? new ArrayList<>() :
                profile.getProjects().stream()
                        .map(project -> projectService.toDTO(project, isUnlocked))
                        .toList();

        return CandidateSearchResponseDTO.builder()
                .profileId(profile.getId())
                .title(profile.getTitle())
                .yearsOfExperience(profile.getYearsOfExperience())
                .skills(profile.getSkills() == null ? new ArrayList<>() :
                        profile.getSkills().stream().map(Skill::getName).toList())
                .projects(projectDTOs)
                .isUnlocked(isUnlocked)
                // Logic bảo mật: Chỉ hiển thị thông tin liên hệ nếu hồ sơ này đã được mua/mở khóa
                .fullName(isUnlocked ? user.getFullName() : maskText(user.getFullName(), false))
                .email(isUnlocked ? user.getEmail() : maskText(user.getEmail(), true))
                .build();
    }

    @Transactional
    public CandidateProfileDTO saveOrUpdateProfile(Long userId, CandidateProfileDTO dto) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != EUserRole.ROLE_CANDIDATE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User with role Candidate can only create profile");
        }
        if (userId != null && !userId.equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to modify another candidate profile");
        }

        // 2. Tìm kiếm Profile xem đã tồn tại chưa, nếu chưa thì khởi tạo mới
        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElse(new CandidateProfile());

        // 3. Gán dữ liệu cơ bản
        profile.setUser(currentUser);
        profile.setTitle(dto.getTitle());
        profile.setYearsOfExperience(dto.getYearsOfExperience());
        profile.setIsOpenToWork(dto.getIsOpenToWork() != null ? dto.getIsOpenToWork() : false);


        List<Long> skillIds = dto.getSkills().stream()
                .map(SkillDTO::getId)
                .toList();

        List<Skill> skills = skillRepository.findAllById(skillIds);
        profile.setSkills(skills);


        CandidateProfile savedProfile = candidateProfileRepository.save(profile);
        return toDTO(savedProfile);
    }

    public CandidateProfile getProfileByUserId(Long userId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != EUserRole.ROLE_ADMIN && !currentUser.getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to view this profile");
        }
        return candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile is not created"));
    }

    // nhà tuyeen dung
    @Transactional(readOnly = true)
    public PageResponse<CandidateSearchResponseDTO> searchCandidatesForEmployer(
            Long employerId,
            String title,
            List<Long> skillIds,
            Integer minYearsOfExperience,
            int page,
            int size) {

        User currentEmployer = requireCurrentEmployerMatching(employerId, "Only employer can search candidate profiles");
        Long effectiveEmployerId = currentEmployer.getId();

        Pageable pageable = PageResponse.buildPageable(page, size);
        String normalizedTitle = (title != null && !title.trim().isEmpty()) ? title.trim() : null;
        List<Long> normalizedSkillIds = (skillIds != null && !skillIds.isEmpty()) ? skillIds : null;
        Integer minExp = (minYearsOfExperience != null && minYearsOfExperience >= 0) ? minYearsOfExperience : 0;

        Page<CandidateProfile> profilePage = candidateProfileRepository.searchCandidates(
                normalizedTitle,
                normalizedSkillIds,
                minExp,
                pageable
        );

        List<Long> profileIds = profilePage.getContent().stream()
                .map(CandidateProfile::getId)
                .toList();
        Set<Long> unlockedIds = profileIds.isEmpty()
                ? Collections.emptySet()
                : profileUnlockRepository.findUnlockedProfileIds(effectiveEmployerId, profileIds);

        return PageResponse.from(profilePage.map(
                profile -> toResponseDTO(profile, unlockedIds.contains(profile.getId()))));
    }

    public CandidateSearchResponseDTO getCandidateProfileDetailForEmployer(Long employerId, Long profileId) {
        User currentEmployer = requireCurrentEmployerMatching(employerId, "Only employer can view candidate profile details");
        CandidateProfile profile = candidateProfileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("Candidate profile is not found"));

        boolean isUnlocked = profileUnlockRepository.existsByEmployerIdAndProfileId(currentEmployer.getId(), profile.getId());

        return toResponseDTO(profile, isUnlocked);
    }


    @Transactional
    public int unlockProfile(Long employerId, Long profileId) {
        candidateProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile is not found"));

        User employer = requireCurrentEmployerMatching(employerId, "Only employer can unlock candidate profile");
        Long effectiveEmployerId = employer.getId();

        if (profileUnlockRepository.existsByEmployerIdAndProfileId(effectiveEmployerId, profileId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Profile is already unlocked");
        }

        int currentPoints = employer.getPoints() != null ? employer.getPoints() : 0;
        if (currentPoints < UNLOCK_PROFILE_COST) {
            throw new InsufficientPointsException(currentPoints, UNLOCK_PROFILE_COST);
        }

        int updatedRows = userRepository.deductPointsIfEnough(effectiveEmployerId, UNLOCK_PROFILE_COST);
        if (updatedRows == 0) {
            int latestPoints = userRepository.findById(effectiveEmployerId)
                    .map(u -> u.getPoints() != null ? u.getPoints() : 0)
                    .orElse(0);
            throw new InsufficientPointsException(latestPoints, UNLOCK_PROFILE_COST);
        }

        ProfileUnlock unlockRecord = ProfileUnlock.builder()
                .employerId(effectiveEmployerId)
                .profileId(profileId)
                .build();

        profileUnlockRepository.save(unlockRecord);
        return currentPoints - UNLOCK_PROFILE_COST;
    }

    private User requireCurrentEmployerMatching(Long requestedEmployerId, String roleErrorMessage) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != EUserRole.ROLE_EMPLOYER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, roleErrorMessage);
        }
        if (requestedEmployerId != null && !requestedEmployerId.equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Employer ID does not match authenticated user");
        }
        return currentUser;
    }

}
