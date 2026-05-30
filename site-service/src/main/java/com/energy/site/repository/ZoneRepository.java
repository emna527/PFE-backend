package com.energy.site.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.energy.site.entities.Zone;

@Repository
public interface ZoneRepository extends JpaRepository<Zone, Long> {

    Optional<Zone> findByAreaId(Long areaId);

    List<Zone> findBySiteId(Long siteId);

    @Query("SELECT z FROM Zone z WHERE z.siteId = :siteId " +
           "AND LOWER(TRIM(z.areaName)) = LOWER(TRIM(:areaName))")
    Optional<Zone> findBySiteIdAndAreaName(
            @Param("siteId")   Long siteId,
            @Param("areaName") String areaName);

    Optional<Zone> findBySfmAreaId(Long sfmAreaId);

    // ✅ SQL natif — même base MySQL, pas besoin de l'entité Consommation
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM consommations WHERE zone_id = :zoneId", 
           nativeQuery = true)
    void deleteConsommationsByZoneId(@Param("zoneId") Long zoneId);
}