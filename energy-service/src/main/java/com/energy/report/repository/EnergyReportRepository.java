package com.energy.report.repository;

import com.energy.report.entities.EnergyReportHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnergyReportRepository extends JpaRepository<EnergyReportHistory, Long> {

    // ── Existant ──────────────────────────────────────────────────
    List<EnergyReportHistory> findBySiteName(String siteName);

    List<EnergyReportHistory> findBySiteNameAndStartDateBetween(
            String siteName, Long startDate, Long endDate);
    
    EnergyReportHistory findBySiteNameAndStartDateAndEndDate(
    	    String siteName, Long startDate, Long endDate);

    EnergyReportHistory findTopBySiteNameOrderByFetchedAtDesc(String siteName);

    // ✅ Pour trends vsLastMonth
    Optional<EnergyReportHistory> findTopBySiteNameAndEndDateLessThanOrderByEndDateDesc(
            String siteName, Long endDate);

    // ✅ Pour trends vsLastYear
    @Query("SELECT h FROM EnergyReportHistory h " +
           "WHERE h.siteName = :siteName " +
           "AND h.startDate BETWEEN :from AND :to " +
           "ORDER BY ABS(h.startDate - :target) ASC")
    List<EnergyReportHistory> findClosestToStartDate(
            @Param("siteName") String siteName,
            @Param("target") Long target,
            @Param("from") Long from,
            @Param("to") Long to);

    // ✅ Tout l'historique trié par date décroissante
    List<EnergyReportHistory> findAllByOrderByFetchedAtDesc();

    // ✅ NOUVEAU — Anti-doublons
    boolean existsBySiteNameAndStartDateAndEndDate(
            String siteName, Long startDate, Long endDate);

    // ✅ NOUVEAU — Historique par site trié décroissant
    List<EnergyReportHistory> findBySiteNameOrderByFetchedAtDesc(String siteName);
}