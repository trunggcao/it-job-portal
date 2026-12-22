package com.example.itjobportal.service;


import com.example.itjobportal.dto.ProjectDTO;
import com.example.itjobportal.entity.CandidateProfile;
import com.example.itjobportal.entity.Project;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.repository.CandidateProfileRepository;
import com.example.itjobportal.repository.ProfileUnlockRepository;
import com.example.itjobportal.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final ProfileUnlockRepository profileUnlockRepository;
    private final UserService userService;

    public Project toEntity(ProjectDTO dto, CandidateProfile profile) {
        return Project.builder()
                .projectName(dto.getProjectName())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .description(dto.getDescription())
                .linkProjects(normalizeLinks(dto.getLinkProjects()))
                .candidateProfile(profile)
                .build();
    }

    public ProjectDTO toDTO(Project project) {
        return toDTO(project, true);
    }

    public ProjectDTO toDTO(Project project, boolean isUnlocked) {
        List<String> rawLinks = project.getLinkProjects() != null
                ? new ArrayList<>(project.getLinkProjects())
                : new ArrayList<>();
        return ProjectDTO.builder()
                .id(project.getId())
                .projectName(project.getProjectName())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .description(project.getDescription())
                .linkProjects(isUnlocked ? rawLinks : maskLinks(rawLinks))
                .build();
    }

    public static List<String> maskLinks(List<String> links) {
        if (links == null || links.isEmpty()) {
            return new ArrayList<>();
        }
        return links.stream()
                .map(ProjectService::maskLink)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private static String maskLink(String link) {
        if (link == null || link.isBlank()) {
            return "***";
        }
        int schemeIdx = link.indexOf("://");
        if (schemeIdx > 0) {
            return link.substring(0, schemeIdx + 3) + "***";
        }
        return "***";
    }

    private List<String> normalizeLinks(List<String> links) {
        if (links == null) {
            return new ArrayList<>();
        }
        return links.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(link -> !link.isEmpty())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Transactional
    public Project addProjectToProfile(Long userId, ProjectDTO dto) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Create Profile before Project"));

        Project project = toEntity(dto, profile);
        return projectRepository.save(project);
    }

    @Transactional
    public Project updateProject(Long projectId, ProjectDTO dto) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project is not found to update"));

        project.setProjectName(dto.getProjectName());
        project.setStartDate(dto.getStartDate());
        project.setEndDate(dto.getEndDate());
        project.setDescription(dto.getDescription());
        project.setLinkProjects(normalizeLinks(dto.getLinkProjects()));

        return projectRepository.save(project);
    }

    @Transactional
    public void deleteProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new RuntimeException("Project is not found to delete");
        }
        projectRepository.deleteById(projectId);
    }

    public List<Project> getProjectsByUserId(Long userId) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile is not found"));
        return projectRepository.findByCandidateProfileId(profile.getId());
    }

    public List<Project> getProjectsByProfileId(Long profileId) {
        return projectRepository.findByCandidateProfileId(profileId);
    }

    @Transactional(readOnly = true)
    public List<ProjectDTO> getProjectDTOsForViewerByUserId(Long userId) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile is not found"));
        return mapProjectsForCurrentViewer(profile);
    }

    @Transactional(readOnly = true)
    public List<ProjectDTO> getProjectDTOsForViewerByProfileId(Long profileId) {
        CandidateProfile profile = candidateProfileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("Profile is not found"));
        return mapProjectsForCurrentViewer(profile);
    }

    private List<ProjectDTO> mapProjectsForCurrentViewer(CandidateProfile profile) {
        boolean canViewLinks = canCurrentUserViewLinks(profile);
        return projectRepository.findByCandidateProfileId(profile.getId()).stream()
                .map(project -> toDTO(project, canViewLinks))
                .toList();
    }

    private boolean canCurrentUserViewLinks(CandidateProfile profile) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() == EUserRole.ROLE_ADMIN) {
            return true;
        }
        if (profile.getUser() != null && profile.getUser().getId().equals(currentUser.getId())) {
            return true;
        }
        if (currentUser.getRole() == EUserRole.ROLE_EMPLOYER) {
            return profileUnlockRepository.existsByEmployerIdAndProfileId(currentUser.getId(), profile.getId());
        }
        return false;
    }

}
