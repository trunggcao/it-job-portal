package com.example.itjobportal.repository;

import com.example.itjobportal.entity.CandidateContact;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CandidateContactRepository extends JpaRepository<CandidateContact, Long> {

    @Query(
            value = "SELECT c FROM CandidateContact c " +
                    "JOIN FETCH c.company " +
                    "JOIN FETCH c.hrUser " +
                    "JOIN FETCH c.candidate " +
                    "WHERE c.company.id = :companyId",
            countQuery = "SELECT COUNT(c) FROM CandidateContact c WHERE c.company.id = :companyId"
    )
    Page<CandidateContact> findByCompanyIdWithDetails(@Param("companyId") Long companyId, Pageable pageable);

    @Query(
            value = "SELECT c FROM CandidateContact c " +
                    "JOIN FETCH c.company " +
                    "JOIN FETCH c.hrUser " +
                    "JOIN FETCH c.candidate " +
                    "WHERE c.candidate.id = :candidateId",
            countQuery = "SELECT COUNT(c) FROM CandidateContact c WHERE c.candidate.id = :candidateId"
    )
    Page<CandidateContact> findByCandidateIdWithDetails(@Param("candidateId") Long candidateId, Pageable pageable);
}
