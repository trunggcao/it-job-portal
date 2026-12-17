package com.example.itjobportal.entity;


import com.example.itjobportal.enums.Estatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tbl_company_verifications")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CompanyVerification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private Estatus status;
    private String taxCode;
    private String businessLicenseUrl;

    @ElementCollection
    @CollectionTable(
            name = "tbl_company_verification_files",
            joinColumns = @JoinColumn(name = "verification_id")
    )
    @Column(name = "file_url", length = 500)
    @Builder.Default
    private List<String> businessLicenseUrls = new ArrayList<>();

    private String rejectReason;
    @Column(updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
}
