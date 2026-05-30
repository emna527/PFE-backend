package com.energy.user.repository;

import com.energy.user.entity.RegistrationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegistrationRequestRepository extends JpaRepository<RegistrationRequest, Long> {
    List<RegistrationRequest> findByStatus(String status);
    boolean existsByEmail(String email);
}