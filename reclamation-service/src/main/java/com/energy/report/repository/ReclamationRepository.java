package com.energy.report.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.energy.report.entity.Reclamation;

public interface ReclamationRepository extends JpaRepository<Reclamation, Long> {
    List<Reclamation> findByUserId(Long userId);
    List<Reclamation> findBySiteName(String siteName);
}
