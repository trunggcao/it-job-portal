package com.example.itjobportal.repository;

import com.example.itjobportal.entity.Resume;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    Page<Resume> findByJobId(Long id, Pageable pageable);
    Page<Resume> findByUserId(Long id, Pageable pageable);

    @Query("SELECT r.job.id, COUNT(r) FROM Resume r " +
            "WHERE r.job.id IN :jobIds AND r.status <> com.example.itjobportal.enums.Estatus.WITHDRAWN " +
            "GROUP BY r.job.id")
    List<Object[]> countResumesByJobIds(@Param("jobIds") Collection<Long> jobIds);
}
