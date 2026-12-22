package com.example.itjobportal.repository;

import com.example.itjobportal.entity.ProfileUnlock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Set;

public interface ProfileUnlockRepository extends JpaRepository<ProfileUnlock,Long> {
    boolean existsByEmployerIdAndProfileId(Long employerId, Long profileId);

    @Query("SELECT pu.profileId FROM ProfileUnlock pu " +
            "WHERE pu.employerId = :employerId AND pu.profileId IN :profileIds")
    Set<Long> findUnlockedProfileIds(@Param("employerId") Long employerId,
                                     @Param("profileIds") Collection<Long> profileIds);
}
