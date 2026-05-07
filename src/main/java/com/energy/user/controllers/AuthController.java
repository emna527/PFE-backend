package com.energy.user.controllers;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.energy.user.DTO.RegistrationRequestDTO;
import com.energy.user.entity.RegistrationRequest;
import com.energy.user.entity.User;
import com.energy.user.security.JwtUtil;
import com.energy.user.service.RegistrationService;
import com.energy.user.service.UserService;
import com.energy.user.DTO.LoginDTO;

import java.util.List;

@RestController
@RequestMapping("api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String SFM_BASE =
        "https://sfmconnect-test-api.sfmtechnologies.net/sfmconnect/api/v1/ai-agent/energy-report/area";

    // ── LOGIN ──────────────────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginRequest) {
        try {
            Optional<User> userOpt = userService.getUserByEmail(loginRequest.getEmail());

            if (userOpt.isEmpty()) {
                if (registrationService.emailHasPendingRequest(loginRequest.getEmail())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(createErrorResponse("Votre compte est en attente d'approbation par l'administrateur."));
                }
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createErrorResponse("Email ou mot de passe incorrect"));
            }

            User user = userOpt.get();

            if ("PENDING".equals(user.getStatus())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(createErrorResponse("Votre compte est en attente d'approbation par l'administrateur."));
            }
            if ("REJECTED".equals(user.getStatus())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(createErrorResponse("Votre compte a été refusé par l'administrateur."));
            }

            boolean passwordMatches = passwordEncoder.matches(loginRequest.getPassword(), user.getPassword());
            if (!passwordMatches) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createErrorResponse("Email ou mot de passe incorrect"));
            }

            String token = jwtUtil.generateToken(
                user.getEmail(), user.getRole(), user.getZoneId(), user.getSiteName());

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("role", user.getRole());
            response.put("nomComplet", user.getNomComplet());
            response.put("email", user.getEmail());
            response.put("userId", user.getId());
            response.put("zoneId", user.getZoneId());
            response.put("areaName", user.getAreaName());
            response.put("siteName", user.getSiteName());
            response.put("message", "Authentification réussie");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Erreur: " + e.getMessage()));
        }
    }

    // ── REGISTER ───────────────────────────────────────────────
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegistrationRequest req) {
        try {
            registrationService.submitRequest(req);
            return ResponseEntity.ok(Map.of("message",
                "Votre demande a été envoyée. En attente d'approbation par l'administrateur."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // ── DEMANDES EN ATTENTE ────────────────────────────────────
    @GetMapping("/requests/pending")
    public ResponseEntity<List<RegistrationRequestDTO>> getPending() {
        return ResponseEntity.ok(registrationService.getPendingRequests());
    }

    // ── APPROUVER ──────────────────────────────────────────────
    @PutMapping("/requests/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            Long zoneId     = Long.valueOf(body.get("zoneId").toString());
            String siteName = body.get("siteName").toString();
            registrationService.approveRequest(id, zoneId, siteName);
            return ResponseEntity.ok(Map.of("message", "Utilisateur approuvé et créé."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // ── REFUSER ────────────────────────────────────────────────
    @DeleteMapping("/requests/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable Long id) {
        try {
            registrationService.rejectRequest(id);
            return ResponseEntity.ok(Map.of("message", "Demande refusée et supprimée."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // ── SFM PROXY ──────────────────────────────────────────────
    @GetMapping("/sfm/{zoneId}")
    public ResponseEntity<?> getAreaReport(
            @PathVariable Long zoneId,
            @RequestParam Long startDate,
            @RequestParam Long endDate) {
        try {
            String url = UriComponentsBuilder
                .fromHttpUrl(SFM_BASE + "/" + zoneId)
                .queryParam("startDate", startDate)
                .queryParam("endDate",   endDate)
                .toUriString();

            Object response = restTemplate.getForObject(url, Object.class);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Erreur SFM: " + e.getMessage()));
        }
    }
    @GetMapping("/sfm/site/{siteName}")
    public ResponseEntity<?> getSiteReport(
            @PathVariable String siteName,
            @RequestParam Long startDate,
            @RequestParam Long endDate) {
        try {
            String url = UriComponentsBuilder
                .fromHttpUrl("https://sfmconnect-test-api.sfmtechnologies.net/sfmconnect/api/v1/ai-agent/energy-report/" + siteName)
                .queryParam("startDate", startDate)
                .queryParam("endDate",   endDate)
                .toUriString();

            Object response = restTemplate.getForObject(url, Object.class);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Erreur SFM: " + e.getMessage()));
        }
    }

    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        return error;
    }
}