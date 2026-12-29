package com.example.itjobportal.entity;

import com.example.itjobportal.enums.EJobLevel;
import com.example.itjobportal.enums.EJobStatus;
import com.example.itjobportal.enums.ETypeJob;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tbl_jobs")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String location;
    private Double salary;
    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "VARCHAR(32)")
    private EJobLevel level;
    @Column(columnDefinition = "MEDIUMTEXT")
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean isActive;
    private Integer pointsCharged;
    private Boolean pointsRefunded;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "VARCHAR(32)")
    private EJobStatus status;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "VARCHAR(32)")
    private ETypeJob typeJob;
    @Column(columnDefinition = "MEDIUMTEXT")
    private String requirement;
    @Column(updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "job_skill",joinColumns = @JoinColumn(name = "job_id"),
    inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private List<Skill> skills;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "tbl_job_other_skills",
            joinColumns = @JoinColumn(name = "job_id")
    )
    @Column(name = "skill_name", length = 100)
    @Builder.Default
    private List<String> otherSkills = new ArrayList<>();

    @OneToMany(mappedBy = "job",fetch = FetchType.LAZY)
    List<Resume> resumes;

}
