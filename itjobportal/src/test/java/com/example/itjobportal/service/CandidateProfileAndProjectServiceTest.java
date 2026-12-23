package com.example.itjobportal.service;

import com.example.itjobportal.dto.CandidateProfileDTO;
import com.example.itjobportal.dto.CandidateSearchResponseDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.ProjectDTO;
import com.example.itjobportal.dto.SkillDTO;
import com.example.itjobportal.entity.CandidateProfile;
import com.example.itjobportal.entity.ProfileUnlock;
import com.example.itjobportal.entity.Project;
import com.example.itjobportal.entity.Skill;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.exception.InsufficientPointsException;
import com.example.itjobportal.repository.CandidateProfileRepository;
import com.example.itjobportal.repository.ProfileUnlockRepository;
import com.example.itjobportal.repository.ProjectRepository;
import com.example.itjobportal.repository.SkilllRepository;
import com.example.itjobportal.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidateProfileAndProjectServiceTest {

    @Mock
    private CandidateProfileRepository candidateProfileRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SkilllRepository skillRepository;
    @Mock
    private ProfileUnlockRepository profileUnlockRepository;
    @Mock
    private ProjectService projectService;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private UserService userService;

    @InjectMocks
    private CandidateProfileService candidateProfileService;

    @InjectMocks
    private ProjectService realProjectService;

    @Test
    void saveOrUpdateProfile_shouldSaveForCandidateAndRejectNonCandidate() {
        User employer = User.builder().id(1L).role(EUserRole.ROLE_EMPLOYER).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(employer));

        CandidateProfileDTO dto = CandidateProfileDTO.builder()
                .title("Backend Fresher")
                .yearsOfExperience(1)
                .isOpenToWork(true)
                .skills(List.of(SkillDTO.builder().id(10L).build()))
                .build();

        assertThrows(RuntimeException.class, () -> candidateProfileService.saveOrUpdateProfile(1L, dto));

        User candidate = User.builder().id(2L).role(EUserRole.ROLE_CANDIDATE).build();
        Skill javaSkill = Skill.builder().id(10L).name("Java").build();
        when(userRepository.findById(2L)).thenReturn(Optional.of(candidate));
        when(candidateProfileRepository.findByUserId(2L)).thenReturn(Optional.empty());
        when(skillRepository.findAllById(List.of(10L))).thenReturn(List.of(javaSkill));
        when(candidateProfileRepository.save(any(CandidateProfile.class))).thenAnswer(inv -> {
            CandidateProfile p = inv.getArgument(0);
            p.setId(50L);
            return p;
        });

        CandidateProfileDTO saved = candidateProfileService.saveOrUpdateProfile(2L, dto);
        assertEquals(50L, saved.getId());
        assertTrue(saved.getIsOpenToWork());
        assertEquals(1, saved.getSkills().size());
    }

    @Test
    void searchCandidatesForEmployer_shouldMaskLockedProfilesAndRevealUnlockedOnes() {
        User employer = User.builder().id(9L).role(EUserRole.ROLE_EMPLOYER).build();
        User cand1 = User.builder().id(11L).fullName("Nguyen Van An").email("an.nguyen@gmail.com").build();
        User cand2 = User.builder().id(12L).fullName("Tran Thi Binh").email("binh@gmail.com").build();

        CandidateProfile p1 = CandidateProfile.builder().id(101L).title("Java Intern").yearsOfExperience(0).user(cand1)
                .projects(List.of(Project.builder().id(1L).linkProjects(List.of("https://github.com/an")).build())).build();
        CandidateProfile p2 = CandidateProfile.builder().id(102L).title("React Fresher").yearsOfExperience(1).user(cand2)
                .projects(List.of(Project.builder().id(2L).linkProjects(List.of("https://github.com/binh")).build())).build();

        when(userRepository.findById(9L)).thenReturn(Optional.of(employer));
        when(candidateProfileRepository.searchCandidates(isNull(), isNull(), eq(0), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(p1, p2)));
        when(profileUnlockRepository.findUnlockedProfileIds(9L, List.of(101L, 102L)))
                .thenReturn(Set.of(102L));
        when(projectService.toDTO(any(Project.class), eq(false)))
                .thenReturn(ProjectDTO.builder().linkProjects(List.of("https://***")).build());
        when(projectService.toDTO(any(Project.class), eq(true)))
                .thenReturn(ProjectDTO.builder().linkProjects(List.of("https://github.com/binh")).build());

        PageResponse<CandidateSearchResponseDTO> results =
                candidateProfileService.searchCandidatesForEmployer(9L, null, null, null, 0, 10);

        CandidateSearchResponseDTO lockedDto = results.getContent().get(0);
        CandidateSearchResponseDTO unlockedDto = results.getContent().get(1);

        assertFalse(lockedDto.isUnlocked());
        assertNotEquals("Nguyen Van An", lockedDto.getFullName());
        assertNotEquals("an.nguyen@gmail.com", lockedDto.getEmail());
        assertEquals(List.of("https://***"), lockedDto.getProjects().get(0).getLinkProjects());

        assertTrue(unlockedDto.isUnlocked());
        assertEquals("Tran Thi Binh", unlockedDto.getFullName());
        assertEquals("binh@gmail.com", unlockedDto.getEmail());
        assertEquals(List.of("https://github.com/binh"), unlockedDto.getProjects().get(0).getLinkProjects());
    }

    @Test
    void unlockProfile_regression_shouldEnforceRolePointsIdempotencyAndAtomicDeduction() {
        CandidateProfile profile = CandidateProfile.builder().id(101L).build();
        when(candidateProfileRepository.findById(101L)).thenReturn(Optional.of(profile));

        // 1. Non-employer -> 403
        when(userRepository.findById(1L)).thenReturn(Optional.of(User.builder().id(1L).role(EUserRole.ROLE_CANDIDATE).build()));
        assertEquals(HttpStatus.FORBIDDEN,
                assertThrows(ResponseStatusException.class, () -> candidateProfileService.unlockProfile(1L, 101L)).getStatusCode());

        // 2. Already unlocked -> 409 CONFLICT
        User employer14 = User.builder().id(2L).role(EUserRole.ROLE_EMPLOYER).points(14).build();
        when(userRepository.findById(2L)).thenReturn(Optional.of(employer14));
        when(profileUnlockRepository.existsByEmployerIdAndProfileId(2L, 101L)).thenReturn(true);
        assertEquals(HttpStatus.CONFLICT,
                assertThrows(ResponseStatusException.class, () -> candidateProfileService.unlockProfile(2L, 101L)).getStatusCode());

        // 3. Boundary: 14 points < 15 -> InsufficientPointsException
        when(profileUnlockRepository.existsByEmployerIdAndProfileId(2L, 101L)).thenReturn(false);
        InsufficientPointsException insufficient = assertThrows(InsufficientPointsException.class,
                () -> candidateProfileService.unlockProfile(2L, 101L));
        assertEquals(14, insufficient.getCurrentPoints());
        assertEquals(15, insufficient.getRequiredPoints());

        // 4. Boundary: exactly 15 points -> success, remaining = 0
        User employer15 = User.builder().id(3L).role(EUserRole.ROLE_EMPLOYER).points(15).build();
        when(userRepository.findById(3L)).thenReturn(Optional.of(employer15));
        when(profileUnlockRepository.existsByEmployerIdAndProfileId(3L, 101L)).thenReturn(false);
        when(userRepository.deductPointsIfEnough(3L, 15)).thenReturn(1);

        int remaining = candidateProfileService.unlockProfile(3L, 101L);
        assertEquals(0, remaining);
        verify(profileUnlockRepository).save(any(ProfileUnlock.class));
    }

    @Test
    void projectService_shouldMaskUrlsWhenLockedAndNormalizeOnSave() {
        List<String> masked = ProjectService.maskLinks(List.of("https://github.com/abc", "plain-link"));
        assertEquals(List.of("https://***", "***"), masked);

        CandidateProfile profile = CandidateProfile.builder().id(5L).build();
        when(candidateProfileRepository.findByUserId(1L)).thenReturn(Optional.of(profile));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        Project saved = realProjectService.addProjectToProfile(1L, ProjectDTO.builder()
                .projectName("IT Portal")
                .linkProjects(List.of("  https://github.com/demo ", "   "))
                .build());

        assertEquals(List.of("https://github.com/demo"), saved.getLinkProjects());
    }
}
