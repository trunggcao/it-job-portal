package com.example.itjobportal.repository;

import com.example.itjobportal.entity.CandidateProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CandidateProfileRepository extends JpaRepository<CandidateProfile, Long> {
    Optional<CandidateProfile> findByUserId(Long userId);

    @Query(
            value = "SELECT cp FROM CandidateProfile cp " +
                    "WHERE cp.isOpenToWork = true " +
                    "AND (:title IS NULL OR LOWER(cp.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
                    "AND (:skillIds IS NULL OR EXISTS (" +
                    "    SELECT 1 FROM cp.skills s WHERE s.id IN :skillIds" +
                    ")) " +
                    "AND (cp.yearsOfExperience >= :minYearsOfExperience)",
            countQuery = "SELECT COUNT(cp) FROM CandidateProfile cp " +
                    "WHERE cp.isOpenToWork = true " +
                    "AND (:title IS NULL OR LOWER(cp.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
                    "AND (:skillIds IS NULL OR EXISTS (" +
                    "    SELECT 1 FROM cp.skills s WHERE s.id IN :skillIds" +
                    ")) " +
                    "AND (cp.yearsOfExperience >= :minYearsOfExperience)"
    )
    Page<CandidateProfile> searchCandidates(@Param("title") String title,
                                            @Param("skillIds") List<Long> skillIds,
                                            @Param("minYearsOfExperience") Integer minYearsOfExperience,
                                            Pageable pageable);
}
