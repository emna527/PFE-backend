package com.energy.site.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.energy.site.entities.Site;

import java.util.List;
import java.util.Optional;

@Repository
public interface SiteRepository extends JpaRepository<Site, Long> {
	
	 // ← JOIN FETCH s.zones supprimé — zones gérées par zone-service
 @Query("SELECT s FROM Site s")
 List<Site> findAllWithZones();

 @Query("SELECT s FROM Site s WHERE LOWER(TRIM(s.siteName)) = LOWER(TRIM(:siteName))")
 Optional<Site> findBySiteName(@Param("siteName") String siteName);
 
 
}

