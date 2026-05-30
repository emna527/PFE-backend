package com.energy.user.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.energy.user.entity.User;

<<<<<<< HEAD
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByNomComplet(String nomComplet);
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
    List<User> findByNomComplet(String nomComplet);
    List<User> findByStatus(String status);

    // ── NEW: Site Admin filters ─────────────────────────────────
    List<User> findBySiteName(String siteName);
    List<User> findBySiteNameAndStatus(String siteName, String status);
    
    List<User> findByZoneIdAndStatus(Long zoneId, String status);
}
=======

@Repository
public interface UserRepository extends JpaRepository<User, Long>{
    boolean existsByNomComplet(String nomComplet);
    
    boolean existsByEmail(String email);
    
    Optional<User> findByEmail(String email);
    
    List<User> findByNomComplet(String nomComplet);
    
    List<User> findByStatus(String status);

}
>>>>>>> origin/main
