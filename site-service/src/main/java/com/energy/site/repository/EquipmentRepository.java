package com.energy.site.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.energy.site.entities.Equipment;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    @Query("SELECT e FROM Equipment e WHERE e.zone.areaId = :zoneId")
    List<Equipment> findByZoneAreaId(@Param("zoneId") Long zoneId);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Query(
        "DELETE FROM Equipment e WHERE e.zone.areaId = :zoneId")
    void deleteByZoneAreaId(@org.springframework.data.repository.query.Param("zoneId") Long zoneId);
    
}
