package com.energy.report.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.energy.report.dto.CreateReclamationDTO;
import com.energy.report.dto.UpdateReclamationDTO;
import com.energy.report.entity.Reclamation;
import com.energy.report.entity.Reclamation.ReclamationStatus;
import com.energy.report.repository.ReclamationRepository;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class ReclamationService {

    @Autowired private ReclamationRepository repo;
    @Autowired private EmailService           emailService;

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${auth.service.url}")
    private String authServiceUrl;

    // ── Submit ────────────────────────────────────────────────────
    public Reclamation submit(CreateReclamationDTO dto, HttpServletRequest request) {
        Reclamation r = new Reclamation();
        r.setUserId(((Number) request.getAttribute("userId")).longValue());
        r.setNomComplet((String) request.getAttribute("nomComplet"));
        r.setEmail((String)     request.getAttribute("email"));
        r.setZoneName((String)  request.getAttribute("zoneName"));
        r.setSiteName((String)  request.getAttribute("siteName"));
        r.setType(dto.getType());
        r.setDescription(dto.getDescription());
        Reclamation saved = repo.save(r);

        // ── Notifier les admins du site par email ─────────────────
        notifyAdmins(saved);

        return saved;
    }

    private void notifyAdmins(Reclamation r) {
        try {
            String token = ""; // pas nécessaire — endpoint interne
            String url   = authServiceUrl + "/user/admins-by-site?siteName="
                           + java.net.URLEncoder.encode(r.getSiteName() != null ? r.getSiteName() : "", "UTF-8");

            ResponseEntity<List<Map<String, Object>>> resp = restTemplate.exchange(
                url, HttpMethod.GET,
                new HttpEntity<>(new HttpHeaders()),
                new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );

            if (resp.getBody() != null) {
                resp.getBody().forEach(admin -> {
                    String adminEmail = (String) admin.get("email");
                    String adminNom   = (String) admin.get("nomComplet");
                    if (adminEmail != null) {
                        emailService.notifyAdminNewReclamation(
                            adminEmail, adminNom != null ? adminNom : "Admin",
                            r.getNomComplet(), r.getEmail(),
                            r.getSiteName(), r.getZoneName(),
                            r.getType() != null ? r.getType().name() : "AUTRE",
                            r.getDescription()
                        );
                    }
                });
            }
        } catch (Exception e) {
            System.err.println("[ReclamationService] Notification admin échouée: " + e.getMessage());
        }
    }

    // ── Get mine ──────────────────────────────────────────────────
    public List<Reclamation> getMine(HttpServletRequest request) {
        Long userId = ((Number) request.getAttribute("userId")).longValue();
        return repo.findByUserId(userId);
    }

    // ── Get all ───────────────────────────────────────────────────
    public List<Reclamation> getAll(HttpServletRequest request) {
        String role     = (String) request.getAttribute("role");
        String siteName = (String) request.getAttribute("siteName");
        if ("SUB_ADMIN".equals(role)) return repo.findAll();
        if (siteName != null && !siteName.isBlank()) return repo.findBySiteName(siteName);
        return repo.findAll();
    }

    // ── Update status ─────────────────────────────────────────────
    public Reclamation updateStatus(Long id, UpdateReclamationDTO dto) {
        Reclamation r = repo.findById(id)
            .orElseThrow(() -> new RuntimeException("Réclamation non trouvée"));

        r.setStatus(dto.getStatus());
        r.setAdminNote(dto.getAdminNote());

        if (dto.getStatus() == ReclamationStatus.RESOLUE ||
            dto.getStatus() == ReclamationStatus.REJETEE) {
            r.setResolvedAt(LocalDateTime.now());

            // ── Notifier le user du résultat ──────────────────────
            if (r.getEmail() != null) {
                emailService.notifyUserReclamationResolved(
                    r.getEmail(), r.getNomComplet(),
                    dto.getStatus().name(), dto.getAdminNote(),
                    r.getSiteName()
                );
            }
        }
        return repo.save(r);
    }

    // ── Delete ────────────────────────────────────────────────────
    public void delete(Long id) { repo.deleteById(id); }
}