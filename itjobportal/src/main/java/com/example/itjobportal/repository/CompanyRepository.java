package com.example.itjobportal.repository;

import com.example.itjobportal.entity.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company,Long> {
    List<Company> findByCompanyName(String companyName);
    List<Company> findByCompanyNameContainingIgnoreCase(String name);
    Optional<Company> findByEmployerId(Long id);

    @Query("SELECT c FROM Company c " +
            "WHERE :keyword IS NULL OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Company> searchByCompanyName(@Param("keyword") String keyword, Pageable pageable);
}
