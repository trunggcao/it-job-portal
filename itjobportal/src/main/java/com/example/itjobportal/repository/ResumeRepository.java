package com.example.itjobportal.repository;

import com.example.itjobportal.entity.Resume;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    Page<Resume> findByJobId(Long id, Pageable pageable);
    Page<Resume> findByUserId(Long id, Pageable pageable);
}
