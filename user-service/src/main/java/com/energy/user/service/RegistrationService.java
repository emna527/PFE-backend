package com.energy.user.service;

import com.energy.user.DTO.RegistrationRequestDTO;
import com.energy.user.entity.RegistrationRequest;
import com.energy.user.entity.User;
import com.energy.user.repository.RegistrationRequestRepository;
import com.energy.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class RegistrationService {

    private final RegistrationRequestRepository requestRepo;
<<<<<<< HEAD
    private final UserRepository                userRepository;
    private final PasswordEncoder               passwordEncoder;
=======
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
>>>>>>> origin/main

    public void submitRequest(RegistrationRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Un compte avec cet email existe déjà.");
        }
        if (requestRepo.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Une demande avec cet email est déjà en attente.");
        }
        req.setPassword(passwordEncoder.encode(req.getPassword()));
        req.setStatus("PENDING");
        requestRepo.save(req);
    }

    public List<RegistrationRequestDTO> getPendingRequests() {
        return requestRepo.findByStatus("PENDING").stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

<<<<<<< HEAD
    // ✅ 4 paramètres — aligné avec AuthController
    public void approveRequest(Long id, Long zoneId, String siteName, String areaName) {
=======
    public void approveRequest(Long id, Long zoneId, String siteName) {
>>>>>>> origin/main
        RegistrationRequest req = requestRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));

        User user = new User();
        user.setNomComplet(req.getNomComplet());
        user.setEmail(req.getEmail());
        user.setPassword(req.getPassword());
        user.setTel(req.getTel());
        user.setTelegram(req.getTelegram());
<<<<<<< HEAD
=======
        user.setAreaName(req.getAreaName());
>>>>>>> origin/main
        user.setRole("USER");
        user.setStatus("APPROVED");
        user.setZoneId(zoneId);
        user.setSiteName(siteName);
<<<<<<< HEAD
        user.setAreaName(areaName != null ? areaName : req.getAreaName());

        userRepository.save(user);
=======
        userRepository.save(user);

>>>>>>> origin/main
        requestRepo.delete(req);
    }

    public void rejectRequest(Long id) {
        RegistrationRequest req = requestRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Demande non trouvée"));
        requestRepo.delete(req);
    }

<<<<<<< HEAD
    public boolean emailHasPendingRequest(String email) {
        return requestRepo.existsByEmail(email);
    }

=======
>>>>>>> origin/main
    private RegistrationRequestDTO toDTO(RegistrationRequest req) {
        RegistrationRequestDTO dto = new RegistrationRequestDTO();
        dto.setId(req.getId());
        dto.setNomComplet(req.getNomComplet());
        dto.setEmail(req.getEmail());
        dto.setTel(req.getTel());
        dto.setTelegram(req.getTelegram());
        dto.setAreaName(req.getAreaName());
        dto.setStatus(req.getStatus());
        return dto;
    }
<<<<<<< HEAD
=======
    public boolean emailHasPendingRequest(String email) {
        return requestRepo.existsByEmail(email);
    }
>>>>>>> origin/main
}