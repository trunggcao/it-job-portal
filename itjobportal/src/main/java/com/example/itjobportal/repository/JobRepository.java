package com.example.itjobportal.repository;

import com.example.itjobportal.entity.Company;
import com.example.itjobportal.entity.Job;
import com.example.itjobportal.enums.EJobLevel;
import com.example.itjobportal.enums.EJobStatus;
import com.example.itjobportal.enums.ETypeJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByNameContainingIgnoreCase(String name);
    List<Job> findByCompany(Company company);
    List<Job> findByCompanyId(Long id);

    @Query(
            value = "SELECT j FROM Job j JOIN FETCH j.company c",
            countQuery = "SELECT COUNT(j) FROM Job j JOIN j.company c"
    )
    Page<Job> findAllJobs(Pageable pageable);

    @Query(
            value = "SELECT j FROM Job j JOIN FETCH j.company c " +
                    "WHERE (:status IS NULL OR j.status = :status) " +
                    "AND (:isActive IS NULL OR j.isActive = :isActive)",
            countQuery = "SELECT COUNT(j) FROM Job j JOIN j.company c " +
                    "WHERE (:status IS NULL OR j.status = :status) " +
                    "AND (:isActive IS NULL OR j.isActive = :isActive)"
    )
    Page<Job> findAllJobsForAdmin(@Param("status") EJobStatus status,
                                  @Param("isActive") Boolean isActive,
                                  Pageable pageable);

    @Query(
            value = "SELECT j FROM Job j JOIN FETCH j.company c " +
                    "WHERE j.isActive = true " +
                    "AND j.status = com.example.itjobportal.enums.EJobStatus.OPEN " +
                    "AND (j.endDate IS NULL OR j.endDate >= :today)",
            countQuery = "SELECT COUNT(j) FROM Job j JOIN j.company c " +
                    "WHERE j.isActive = true " +
                    "AND j.status = com.example.itjobportal.enums.EJobStatus.OPEN " +
                    "AND (j.endDate IS NULL OR j.endDate >= :today)"
    )
    Page<Job> findActiveJobs(@Param("today") LocalDate today, Pageable pageable);

    @Query(
            value = "SELECT j FROM Job j " +
                    "JOIN FETCH j.company c " +
                    "WHERE j.isActive = true " +
                    "AND j.status = com.example.itjobportal.enums.EJobStatus.OPEN " +
                    "AND (j.endDate IS NULL OR j.endDate >= :today) " +
                    "AND (:name IS NULL OR LOWER(j.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
                    "AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
                    "AND (:level IS NULL OR j.level = :level) " +
                    "AND (:typeJob IS NULL OR j.typeJob = :typeJob)",
            countQuery = "SELECT COUNT(j) FROM Job j " +
                    "JOIN j.company c " +
                    "WHERE j.isActive = true " +
                    "AND j.status = com.example.itjobportal.enums.EJobStatus.OPEN " +
                    "AND (j.endDate IS NULL OR j.endDate >= :today) " +
                    "AND (:name IS NULL OR LOWER(j.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
                    "AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
                    "AND (:level IS NULL OR j.level = :level) " +
                    "AND (:typeJob IS NULL OR j.typeJob = :typeJob)"
    )
    Page<Job> searchJobs(@Param("name") String name,
                         @Param("location") String location,
                         @Param("level") EJobLevel level,
                         @Param("typeJob") ETypeJob typeJob,
                         @Param("today") LocalDate today,
                         Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Job j SET j.status = com.example.itjobportal.enums.EJobStatus.OPEN " +
            "WHERE j.status IS NULL AND j.isActive = true AND (j.endDate IS NULL OR j.endDate >= :today)")
    int backfillOpenStatus(@Param("today") LocalDate today);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Job j SET j.status = com.example.itjobportal.enums.EJobStatus.PENDING " +
            "WHERE j.status IS NULL AND j.isActive = false AND (j.endDate IS NULL OR j.endDate >= :today)")
    int backfillPendingStatus(@Param("today") LocalDate today);

    @Query("SELECT j FROM Job j " +
            "LEFT JOIN FETCH j.company c " +
            "LEFT JOIN FETCH c.employer e " +
            "WHERE j.endDate < :today " +
            "AND (j.status IS NULL OR j.status IN (com.example.itjobportal.enums.EJobStatus.OPEN, com.example.itjobportal.enums.EJobStatus.PENDING) OR j.isActive = true)")
    List<Job> findJobsToExpire(@Param("today") LocalDate today);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Job j SET j.isActive = false, j.status = com.example.itjobportal.enums.EJobStatus.EXPIRED " +
            "WHERE j.endDate < :today " +
            "AND (j.status IS NULL OR j.status IN (com.example.itjobportal.enums.EJobStatus.OPEN, com.example.itjobportal.enums.EJobStatus.PENDING) OR j.isActive = true)")
    int expirePastEndDateJobs(@Param("today") LocalDate today);

    @Query("SELECT j.company.id, COUNT(j) FROM Job j " +
            "WHERE j.company.id IN :companyIds " +
            "AND j.isActive = true " +
            "AND j.status = com.example.itjobportal.enums.EJobStatus.OPEN " +
            "AND (j.endDate IS NULL OR j.endDate >= :today) " +
            "GROUP BY j.company.id")
    List<Object[]> countActiveJobsByCompanyIds(@Param("companyIds") Collection<Long> companyIds,
                                               @Param("today") LocalDate today);
}
