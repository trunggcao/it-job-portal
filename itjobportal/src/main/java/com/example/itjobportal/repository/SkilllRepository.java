package com.example.itjobportal.repository;

import com.example.itjobportal.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkilllRepository extends JpaRepository<Skill,Long> {
    List<Skill> findByNameContainingIgnoreCase(String name);
    Optional<Skill> findFirstByNameIgnoreCase(String name);
    Boolean existsByName(String name);
    Boolean existsByNameAndIdNot(String name, Long id);
}
