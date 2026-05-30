package com.energy.user.controllers;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
<<<<<<< HEAD
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
=======

import org.springframework.beans.factory.annotation.Autowired;
>>>>>>> origin/main
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

<<<<<<< HEAD
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
=======
>>>>>>> origin/main
import com.energy.user.DTO.RegistrationRequestDTO;
import com.energy.user.entity.RegistrationRequest;
import com.energy.user.entity.User;
import com.energy.user.security.JwtUtil;
import com.energy.user.service.RegistrationService;
import com.energy.user.service.UserService;
import com.energy.user.DTO.LoginDTO;

<<<<<<< HEAD
=======
import java.util.List;

>>>>>>> origin/main
@RestController
@RequestMapping("api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

<<<<<<< HEAD
    @Autowired private UserService userService;
    @Autowired private RegistrationService registrationService;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${sfm.api.base-url}")
    private String sfmRealBase;

    @Value("${sfm.fake.base-url}")
    private String sfmFakeBase;

    @Value("#{'${sfm.fake.sites}'.split(',')}")
    private List<String> sfmFakeSites;

    private String getSfmBaseForZone(Long zoneId) {
        try {
            String url = "http://localhost:8083/energy/zone/" + zoneId + "/site-name";
            @SuppressWarnings("unchecked")
            Map<String, Object> resp = restTemplate.getForObject(url, Map.class);
            if (resp != null && resp.get("siteName") != null) {
                String siteName = resp.get("siteName").toString().trim();
                boolean isFake = sfmFakeSites.stream()
                    .anyMatch(s -> s.trim().equalsIgnoreCase(siteName));
                return isFake ? sfmFakeBase + "/area" : sfmRealBase + "/area";
            }
        } catch (Exception e) {
        	System.err.println("⚠️ getSfmBaseForZone error for zone " + zoneId + ": " + e.getMessage());
            e.printStackTrace(); // ← voir la vraie cause            // ✅ Ne pas crasher — déduire depuis les zones connues si possible
        }
        return sfmRealBase + "/area"; // fallback → vraie API SFM
    }
=======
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

>>>>>>> origin/main
    // ── LOGIN ──────────────────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginRequest) {
        try {
            Optional<User> userOpt = userService.getUserByEmail(loginRequest.getEmail());
<<<<<<< HEAD
=======

>>>>>>> origin/main
            if (userOpt.isEmpty()) {
                if (registrationService.emailHasPendingRequest(loginRequest.getEmail())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(createErrorResponse("Votre compte est en attente d'approbation par l'administrateur."));
                }
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createErrorResponse("Email ou mot de passe incorrect"));
            }
<<<<<<< HEAD
            User user = userOpt.get();
            if ("PENDING".equals(user.getStatus()))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(createErrorResponse("Votre compte est en attente d'approbation par l'administrateur."));
            if ("REJECTED".equals(user.getStatus()))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(createErrorResponse("Votre compte a été refusé par l'administrateur."));
            if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword()))
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(createErrorResponse("Email ou mot de passe incorrect"));

            String token = jwtUtil.generateToken(
                user.getEmail(), user.getRole(), user.getId(),
                user.getNomComplet(), user.getZoneId(),
                user.getAreaName(), user.getSiteName()
            );
            Map<String, Object> response = new HashMap<>();
            response.put("token",      token);
            response.put("role",       user.getRole());
            response.put("nomComplet", user.getNomComplet());
            response.put("email",      user.getEmail());
            response.put("userId",     user.getId());
            response.put("zoneId",     user.getZoneId());
            response.put("areaName",   user.getAreaName());
            response.put("siteName",   user.getSiteName());
            response.put("message",    "Authentification réussie");
            return ResponseEntity.ok(response);
=======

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

>>>>>>> origin/main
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
<<<<<<< HEAD
            String areaName = body.get("areaName") != null ? body.get("areaName").toString() : "";
            registrationService.approveRequest(id, zoneId, siteName, areaName);
            return ResponseEntity.ok(Map.of("message", "Utilisateur approuvé ."));
=======
            registrationService.approveRequest(id, zoneId, siteName);
            return ResponseEntity.ok(Map.of("message", "Utilisateur approuvé et créé."));
>>>>>>> origin/main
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
<<<<<<< HEAD
    
    @GetMapping("/sfm/area/{areaId}")
    public ResponseEntity<?> getAreaReportById(
            @PathVariable Long areaId,
            @RequestParam Long startDate,
            @RequestParam Long endDate) {
        try {
            // areas 10-29 → fake (FRANCE/AFRICA), 1-9 → real (TUNISIE)
            boolean isFake = areaId >= 10;
            String baseUrl = (isFake ? sfmFakeBase : sfmRealBase) + "/area";

            String url = UriComponentsBuilder
                .fromHttpUrl(baseUrl + "/" + areaId)
                .queryParam("startDate", startDate)
                .queryParam("endDate",   endDate)
                .toUriString();

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("Accept", "application/json");
            org.springframework.http.HttpEntity<Void> entity =
                new org.springframework.http.HttpEntity<>(headers);

            Object response = restTemplate.exchange(
                url,
                org.springframework.http.HttpMethod.GET,
                entity,
                Object.class
            ).getBody();

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Erreur SFM area: " + e.getMessage()));
        }
    }

    // ── SFM PROXY ──────────────────────────────────────────────
    @GetMapping("/sfm/zone/{zoneId}")
=======

    // ── SFM PROXY ──────────────────────────────────────────────
    @GetMapping("/sfm/{zoneId}")
>>>>>>> origin/main
    public ResponseEntity<?> getAreaReport(
            @PathVariable Long zoneId,
            @RequestParam Long startDate,
            @RequestParam Long endDate) {
        try {
<<<<<<< HEAD
            LocalDate start       = Instant.ofEpochMilli(startDate).atZone(ZoneOffset.UTC).toLocalDate();
            LocalDate end         = Instant.ofEpochMilli(endDate).atZone(ZoneOffset.UTC).toLocalDate();
            long      durationDays = start.until(end, java.time.temporal.ChronoUnit.DAYS) + 1;
            String    sfmBase     = getSfmBaseForZone(zoneId);  // ← dynamique

            if (durationDays <= 1) {
                String url = UriComponentsBuilder
                    .fromHttpUrl(sfmBase + "/" + zoneId)
                    .queryParam("startDate", startDate)
                    .queryParam("endDate",   endDate)
                    .toUriString();
                Object response = restTemplate.getForObject(url, Object.class);
                return ResponseEntity.ok(response);
            }

            double totalKwh = 0, totalCost = 0, totalCo2 = 0;
            long   validDays = 0;
            Map<String, Object>       lastResponse = null;
            List<Map<String, Object>> alerts       = new ArrayList<>();
            List<Map<String, Object>> equipMap     = new ArrayList<>();

            for (LocalDate day = start; !day.isAfter(end); day = day.plusDays(1)) {
                long dayStart = day.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
                long dayEnd   = day.atTime(23, 59, 59).toInstant(ZoneOffset.UTC).toEpochMilli();
                try {
                    String url = UriComponentsBuilder
                        .fromHttpUrl(sfmBase + "/" + zoneId)
                        .queryParam("startDate", dayStart)
                        .queryParam("endDate",   dayEnd)
                        .toUriString();

                    @SuppressWarnings("unchecked")
                    Map<String, Object> resp =
                        (Map<String, Object>) restTemplate.getForObject(url, Object.class);

                    if (resp != null && "success".equals(resp.get("status"))) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> gc = (Map<String, Object>) resp.get("globalConsumption");
                        if (gc != null) {
                            totalKwh  += toDouble(gc.get("totalKwh"));
                            totalCost += toDouble(gc.get("totalCostEur"));
                            totalCo2  += toDouble(gc.get("carbonFootprintKgCo2"));
                            validDays++;
                        }
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> dayAlerts =
                            (List<Map<String, Object>>) resp.get("alertsAndAnomalies");
                        if (dayAlerts != null && !dayAlerts.isEmpty()) alerts.addAll(dayAlerts);

                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> dayEquip =
                            (List<Map<String, Object>>) resp.get("equipmentConsumptions");
                        if (dayEquip != null && !dayEquip.isEmpty()) equipMap = dayEquip;

                        lastResponse = resp;
                    }
                } catch (Exception ignored) {}
            }

            if (lastResponse == null)
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(createErrorResponse("Aucune donnée SFM disponible pour cette période."));

            double avgDaily   = validDays > 0 ? totalKwh / validDays : 0;
            double costPerKwh = totalKwh  > 0 ? totalCost / totalKwh : 0.15;

            Map<String, Object> globalConsumption = new LinkedHashMap<>();
            globalConsumption.put("totalKwh",            totalKwh);
            globalConsumption.put("totalCostEur",         totalCost);
            globalConsumption.put("costPerKwh",           costPerKwh);
            globalConsumption.put("carbonFootprintKgCo2", totalCo2);
            globalConsumption.put("avgDailyKwh",          avgDaily);

            Map<String, Object> period = new LinkedHashMap<>();
            period.put("startDate",    start.toString());
            period.put("endDate",      end.toString());
            period.put("durationDays", durationDays);

            Map<String, Object> aggregated = new LinkedHashMap<>();
            aggregated.put("status",                "success");
            aggregated.put("areaInfo",              lastResponse.get("areaInfo"));
            aggregated.put("period",                period);
            aggregated.put("globalConsumption",     globalConsumption);
            aggregated.put("equipmentConsumptions", equipMap);
            aggregated.put("alertsAndAnomalies",    alerts);

            return ResponseEntity.ok(aggregated);

=======
            String url = UriComponentsBuilder
                .fromHttpUrl(SFM_BASE + "/" + zoneId)
                .queryParam("startDate", startDate)
                .queryParam("endDate",   endDate)
                .toUriString();

            Object response = restTemplate.getForObject(url, Object.class);
            return ResponseEntity.ok(response);
>>>>>>> origin/main
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorResponse("Erreur SFM: " + e.getMessage()));
        }
    }
<<<<<<< HEAD


=======
>>>>>>> origin/main
    @GetMapping("/sfm/site/{siteName}")
    public ResponseEntity<?> getSiteReport(
            @PathVariable String siteName,
            @RequestParam Long startDate,
            @RequestParam Long endDate) {
        try {
<<<<<<< HEAD
            String decoded = URLDecoder.decode(siteName, StandardCharsets.UTF_8).trim();

            boolean isFake = sfmFakeSites.stream()
                .anyMatch(s -> s.trim().equalsIgnoreCase(decoded));
            String baseUrl = isFake ? sfmFakeBase : sfmRealBase;

            // ✅ Construire l'URI sans double-encodage
            java.net.URI uri = new java.net.URI(
                baseUrl + "/" + decoded.replace(" ", "%20")
                + "?startDate=" + startDate
                + "&endDate="   + endDate
            );

            System.out.println("[SFM URL] → " + uri);

            Object response = restTemplate.getForObject(uri, Object.class);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("[SFM ERROR] " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Erreur SFM: " + e.getMessage()));
        }
    }

    private double toDouble(Object val) {
        if (val == null) return 0.0;
        return ((Number) val).doubleValue();
    }

=======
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

>>>>>>> origin/main
    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        return error;
    }
}