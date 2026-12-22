package com.example.itjobportal.controller;

import com.example.itjobportal.dto.CandidateProfileDTO;
import com.example.itjobportal.dto.CandidateSearchResponseDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.service.CandidateProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/candidate/profiles")
public class CandidateProfileController {
    private final CandidateProfileService candidateProfileService;

    @PostMapping("/save/{userId}")
    public ResponseEntity<CandidateProfileDTO> saveOrUpdateProfile(@PathVariable Long userId,
                                                                   @Valid @RequestBody CandidateProfileDTO dto){
        CandidateProfileDTO savedProfile = candidateProfileService.saveOrUpdateProfile(userId,dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProfile);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<CandidateProfileDTO> getProfileByUserId(@PathVariable Long userId) {
        var profile = candidateProfileService.getProfileByUserId(userId);

        CandidateProfileDTO profileDTO = candidateProfileService.toDTO(profile);

        return ResponseEntity.ok(profileDTO);
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<CandidateSearchResponseDTO>> searchCandidates(
            @RequestParam Long employerId, // ID của Nhà tuyển dụng đang thực hiện tìm kiếm
            @RequestParam(required = false) String title,
            @RequestParam(required = false) List<Long> skillIds,
            @RequestParam(required = false) Integer minYearsOfExperience,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PageResponse<CandidateSearchResponseDTO> results = candidateProfileService.searchCandidatesForEmployer(
                employerId, title, skillIds, minYearsOfExperience, page, size);
        return ResponseEntity.ok(results);
    }
    @GetMapping("/details/{profileId}")
    public ResponseEntity<CandidateSearchResponseDTO> getCandidateProfileDetail(
            @PathVariable Long profileId,
            @RequestParam Long employerId) {

        CandidateSearchResponseDTO detail = candidateProfileService.getCandidateProfileDetailForEmployer(employerId, profileId);
        return ResponseEntity.ok(detail);
    }

    @PostMapping("/unlock")
    public ResponseEntity<Map<String, Object>> unlockProfile(
            @RequestParam Long employerId,
            @RequestParam Long profileId) {

        int remainingPoints = candidateProfileService.unlockProfile(employerId, profileId);

        return ResponseEntity.ok(Map.of(
                "message", "Unlock profile success",
                "deductedPoints", CandidateProfileService.UNLOCK_PROFILE_COST,
                "remainingPoints", remainingPoints
        ));
    }
}
