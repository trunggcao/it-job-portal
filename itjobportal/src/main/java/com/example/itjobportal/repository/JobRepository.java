package com.example.itjobportal.repository;

import com.example.itjobportal.entity.Company;
import com.example.itjobportal.entity.Job;
import com.example.itjobportal.enums.EJobLevel;
import com.example.itjobportal.enums.ETypeJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
            value = "SELECT j FROM Job j " +
                    "JOIN FETCH j.company c " +
                    "WHERE (:name IS NULL OR LOWER(j.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
                    "AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
                    "AND (:level IS NULL OR j.level = :level) " +
                    "AND (:typeJob IS NULL OR j.typeJob = :typeJob)",
            countQuery = "SELECT COUNT(j) FROM Job j " +
                    "JOIN j.company c " +
                    "WHERE (:name IS NULL OR LOWER(j.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
                    "AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
                    "AND (:level IS NULL OR j.level = :level) " +
                    "AND (:typeJob IS NULL OR j.typeJob = :typeJob)"
    )
    Page<Job> searchJobs(@Param("name") String name,
                         @Param("location") String location,
                         @Param("level") EJobLevel level,
                         @Param("typeJob") ETypeJob typeJob,
                         Pageable pageable);
}
