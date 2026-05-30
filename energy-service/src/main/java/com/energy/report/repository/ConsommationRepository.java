package com.energy.report.repository;

import com.energy.report.entities.Consommation;
import com.energy.report.entities.Consommation.TypePeriode;

import java.time.LocalDate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ConsommationRepository extends JpaRepository<Consommation, Long> {

    List<Consommation> findBySiteIdAndTypePeriode(Long siteId, TypePeriode typePeriode);

    List<Consommation> findBySiteIdAndDateConsommationBetween(
            Long siteId, LocalDate startDate, LocalDate endDate);

    // ── Site ──────────────────────────────────────────────────────

    @Query("SELECT c.dateConsommation, SUM(c.totalKwh), SUM(c.totalCostEur) " +
           "FROM Consommation c WHERE c.siteId= :siteId " +
           "AND c.dateConsommation BETWEEN :start AND :end " +
           "GROUP BY c.dateConsommation ORDER BY c.dateConsommation ASC")
    List<Object[]> findDailyAggregation(
            @Param("siteId") Long siteId,
            @Param("start")  LocalDate start,
            @Param("end")    LocalDate end);

    @Query("SELECT WEEK(c.dateConsommation), MIN(c.dateConsommation), " +
           "MAX(c.dateConsommation), SUM(c.totalKwh), SUM(c.totalCostEur) " +
           "FROM Consommation c WHERE c.siteId = :siteId " +
           "AND YEAR(c.dateConsommation) = :annee " +
           "GROUP BY WEEK(c.dateConsommation) ORDER BY WEEK(c.dateConsommation) ASC")
    List<Object[]> findWeeklyAggregation(
            @Param("siteId") Long siteId,
            @Param("annee")  int annee);

    @Query("SELECT MONTH(c.dateConsommation), SUM(c.totalKwh), SUM(c.totalCostEur), " +
           "AVG(c.totalKwh), SUM(c.carbonFootprintKgCo2) " +
           "FROM Consommation c WHERE c.siteId = :siteId " +
           "AND YEAR(c.dateConsommation) = :annee " +
           "GROUP BY MONTH(c.dateConsommation) ORDER BY MONTH(c.dateConsommation) ASC")
    List<Object[]> findMonthlyAggregation(
            @Param("siteId") Long siteId,
            @Param("annee")  int annee);

    @Query("SELECT YEAR(c.dateConsommation), SUM(c.totalKwh), SUM(c.totalCostEur), " +
           "AVG(c.totalKwh), SUM(c.carbonFootprintKgCo2) " +
           "FROM Consommation c WHERE c.siteId = :siteId " +
           "GROUP BY YEAR(c.dateConsommation) ORDER BY YEAR(c.dateConsommation) ASC")
    List<Object[]> findYearlyAggregation(@Param("siteId") Long siteId);

    // ── Zone — utilise c.zoneId (Long) au lieu de c.zone.sfmAreaId ──

    @Query("SELECT SUM(c.totalKwh), SUM(c.totalCostEur), " +
           "SUM(c.carbonFootprintKgCo2), AVG(c.avgDailyKwh) " +
           "FROM Consommation c WHERE c.zoneId = :zoneId " +
           "AND c.typePeriode = 'JOURNALIER' " +
           "AND c.dateConsommation BETWEEN :start AND :end")
    List<Object[]> findZoneTotal(
            @Param("zoneId") Long zoneId,
            @Param("start")  LocalDate start,
            @Param("end")    LocalDate end);

    @Query("SELECT c FROM Consommation c WHERE c.zoneId = :zoneId " +
           "AND c.startDate >= :start AND c.endDate <= :end " +
           "ORDER BY c.typePeriode ASC, c.dateConsommation DESC")
    List<Consommation> findZonePeriodEntries(
            @Param("zoneId") Long zoneId,
            @Param("start")  LocalDate start,
            @Param("end")    LocalDate end);

    @Query("SELECT c.dateConsommation, SUM(c.totalKwh), SUM(c.totalCostEur) " +
           "FROM Consommation c WHERE c.zoneId = :zoneId " +
           "AND c.dateConsommation BETWEEN :start AND :end " +
           "GROUP BY c.dateConsommation ORDER BY c.dateConsommation ASC")
    List<Object[]> findZoneDailyAggregation(
            @Param("zoneId") Long zoneId,
            @Param("start")  LocalDate start,
            @Param("end")    LocalDate end);

    @Query("SELECT MONTH(c.dateConsommation), SUM(c.totalKwh), SUM(c.totalCostEur), " +
           "AVG(c.totalKwh), SUM(c.carbonFootprintKgCo2) " +
           "FROM Consommation c WHERE c.zoneId = :zoneId " +
           "AND YEAR(c.dateConsommation) = :annee " +
           "GROUP BY MONTH(c.dateConsommation) ORDER BY MONTH(c.dateConsommation) ASC")
    List<Object[]> findZoneMonthlyAggregation(
            @Param("zoneId") Long zoneId,
            @Param("annee")  int annee);

    @Query("SELECT c FROM Consommation c WHERE c.zoneId = :zoneId " +
           "ORDER BY c.dateConsommation DESC")
    List<Consommation> findByZoneId(@Param("zoneId") Long zoneId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Consommation c WHERE c.zoneId = :zoneId")
    void deleteByZoneId(@Param("zoneId") Long zoneId);

    // ── Anti-doublon ──────────────────────────────────────────────

    boolean existsBySiteIdAndStartDateAndEndDate(
            Long siteId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END " +
    	       "FROM Consommation c WHERE c.siteId = :siteId AND c.zoneId = :zoneId " +
    	       "AND c.startDate = :startDate AND c.endDate = :endDate")
    	boolean existsBySiteAndZoneIdAndStartDateAndEndDate(
    	        @Param("siteId")    Long siteId,
    	        @Param("zoneId")    Long zoneId,
    	        @Param("startDate") LocalDate startDate,
    	        @Param("endDate")   LocalDate endDate);

    // ── Anomalies ─────────────────────────────────────────────────

    @Query("SELECT c FROM Consommation c " +
           "WHERE c.zoneId = :zoneId " +
           "AND c.typePeriode = 'JOURNALIER' " +
           "ORDER BY c.dateConsommation DESC")
    List<Consommation> findLatestJournalierByZone(
            @Param("zoneId") Long zoneId,
            Pageable pageable);

    @Query("SELECT c FROM Consommation c " +
           "WHERE c.zoneId = :zoneId " +
           "AND c.typePeriode = 'JOURNALIER' " +
           "AND c.dateConsommation >= :since " +
           "ORDER BY c.dateConsommation ASC")
    List<Consommation> findZoneJournalierSince(
            @Param("zoneId") Long zoneId,
            @Param("since")  LocalDate since);
}