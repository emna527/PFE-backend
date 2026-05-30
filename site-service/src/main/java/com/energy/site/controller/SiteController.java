package com.energy.site.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.energy.site.DTO.CreateSiteRequest;
import com.energy.site.DTO.ZoneDTO;
import com.energy.site.entities.Site;
import com.energy.site.entities.Zone;
import com.energy.site.service.SiteManagementService;
import com.energy.site.service.ZoneService;

import java.util.*;

@RestController
@RequestMapping("/sites")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SiteController {

    private final SiteManagementService siteService;
    private final ZoneService zoneService;

    private String getRole(HttpServletRequest req) {
        Object r = req.getAttribute("role");
        return r != null ? r.toString() : "";
    }

    private String getSiteName(HttpServletRequest req) {
        Object s = req.getAttribute("siteName");
        return s != null ? s.toString() : "";
    }

    private boolean isOwnSite(HttpServletRequest req, Site site) {
        return site.getSiteName().trim().equalsIgnoreCase(getSiteName(req).trim());
    }

    // ── appel inter-service sans JWT ──────────────────────────────
    private boolean isInternalCall(HttpServletRequest req) {
        String role = getRole(req);
        return role == null || role.isBlank();
    }

    // ── Sites ─────────────────────────────────────────────────────

    @GetMapping("/all")
    public ResponseEntity<?> getAll(HttpServletRequest req) {
        String role     = getRole(req);
        String siteName = getSiteName(req);

        // ← appel inter-service sans JWT OU SUB_ADMIN → tout retourner
        if (isInternalCall(req) || "SUB_ADMIN".equals(role)) {
            return ResponseEntity.ok(siteService.getAllSites());
        }

        // ADMIN → son site uniquement
        if (role.startsWith("ADMIN")) {
            if (siteName == null || siteName.isBlank()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Site non défini pour cet utilisateur"));
            }
            Optional<Site> found = siteService.getSiteByName(siteName);
            if (found.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Site introuvable: " + siteName));
            }
            return ResponseEntity.ok(List.of(found.get()));
        }

        // USER → son site via sa zone
        if ("USER".equals(role)) {
            Object zoneIdObj = req.getAttribute("zoneId");
            if (zoneIdObj == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Zone non définie pour cet utilisateur"));
            }
            Long zoneId = Long.parseLong(zoneIdObj.toString());
            Zone zone   = siteService.getZoneById(zoneId);
            Site site   = siteService.getSiteById(zone.getSiteId());
            return ResponseEntity.ok(List.of(site));
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(Map.of("error", "Accès refusé"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id, HttpServletRequest req) {
        try {
            // ← appel inter-service sans JWT → autoriser
            if (isInternalCall(req)) {
                return ResponseEntity.ok(siteService.getSiteById(id));
            }
            Site site = siteService.getSiteById(id);
            if (!isOwnSite(req, site) && !"SUB_ADMIN".equals(getRole(req)))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Accès refusé"));
            return ResponseEntity.ok(site);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody CreateSiteRequest req) {
        try {
            Site created = siteService.createSite(req);
            return ResponseEntity.ok(Map.of(
                "message",  "Site créé avec succès",
                "siteId",   created.getId(),
                "siteName", created.getSiteName()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @RequestBody CreateSiteRequest req,
                                    HttpServletRequest request) {
        try {
            Site site = siteService.getSiteById(id);
            if (!"SUB_ADMIN".equals(getRole(request)) && !isOwnSite(request, site))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Accès refusé"));
            return ResponseEntity.ok(siteService.updateSite(id, req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            siteService.deleteSite(id);
            return ResponseEntity.ok(Map.of("message", "Site supprimé"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── Import zones ──────────────────────────────────────────────

    @PostMapping("/{siteId}/zones/import")
    public ResponseEntity<?> importZones(@PathVariable Long siteId,
                                         @RequestBody List<CreateSiteRequest.ZoneRequest> zonesReq,
                                         HttpServletRequest request) {
        try {
            Site site = siteService.getSiteById(siteId);
            if (!isInternalCall(request) && !isOwnSite(request, site))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Accès refusé"));

            List<Zone> existing = siteService.getZonesBySite(siteId);
            if (!existing.isEmpty()) return ResponseEntity.ok(existing);

            List<Zone> imported = zonesReq.stream()
                .map(zr -> siteService.addZone(siteId, zr)).toList();
            return ResponseEntity.ok(imported);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── Zones ─────────────────────────────────────────────────────

    @GetMapping("/{siteId}/zones")
    public ResponseEntity<?> getZones(@PathVariable Long siteId, HttpServletRequest req) {
        try {
            Site site = siteService.getSiteById(siteId);
            String role        = getRole(req);
            String reqSiteName = getSiteName(req);

            System.out.println("DEBUG getZones → role=" + role 
                + " | reqSiteName=" + reqSiteName 
                + " | site.getSiteName()=" + site.getSiteName()
                + " | isOwnSite=" + isOwnSite(req, site));

            if (isInternalCall(req) || "SUB_ADMIN".equals(role)) {
                return ResponseEntity.ok(siteService.getZonesBySite(siteId));
            }
            if (!isOwnSite(req, site))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Accès refusé"));
            return ResponseEntity.ok(siteService.getZonesBySite(siteId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{siteId}/zones/sync-sfm")
    public ResponseEntity<?> syncSfmAreaIds(@PathVariable Long siteId,
                                             @RequestBody List<Map<String, Object>> payload,
                                             HttpServletRequest request) {
        try {
            Site site = siteService.getSiteById(siteId);
            if (!isInternalCall(request) && !isOwnSite(request, site)
                    && !"SUB_ADMIN".equals(getRole(request)))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Accès refusé"));
            return ResponseEntity.ok(siteService.syncSfmAreaIds(siteId, payload));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{siteId}/zones")
    public ResponseEntity<?> addZone(@PathVariable Long siteId,
                                     @RequestBody CreateSiteRequest.ZoneRequest req,
                                     HttpServletRequest request) {
        try {
            if (!isInternalCall(request)) {
                Site site = siteService.getSiteById(siteId);
                if (!isOwnSite(request, site))
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé"));
            }
            return ResponseEntity.ok(siteService.addZone(siteId, req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/zones/{zoneId}")
    public ResponseEntity<?> updateZone(@PathVariable Long zoneId,
                                        @RequestBody CreateSiteRequest.ZoneRequest req,
                                        HttpServletRequest request) {
        try {
            if (!isInternalCall(request)) {
                Zone zone = siteService.getZoneById(zoneId);
                Site site = siteService.getSiteById(zone.getSiteId());
                if (!isOwnSite(request, site))
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé"));
            }
            return ResponseEntity.ok(siteService.updateZone(zoneId, req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/zones/{zoneId}")
    public ResponseEntity<?> deleteZone(@PathVariable Long zoneId,
                                         HttpServletRequest request) {
        try {
            if (!isInternalCall(request)) {
                Zone zone = siteService.getZoneById(zoneId);
                Site site = siteService.getSiteById(zone.getSiteId());
                if (!isOwnSite(request, site))
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé"));
            }
            siteService.deleteZone(zoneId);
            return ResponseEntity.ok(Map.of("message", "Zone supprimée"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/zones/{zoneId}/toggle-status")
    public ResponseEntity<?> toggleZoneStatus(@PathVariable Long zoneId,
                                               HttpServletRequest request) {
        try {
            if (!isInternalCall(request)) {
                Zone zone = siteService.getZoneById(zoneId);
                Site site = siteService.getSiteById(zone.getSiteId());
                if (!isOwnSite(request, site))
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé"));
            }
            return ResponseEntity.ok(siteService.toggleZoneStatus(zoneId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/zones/{zoneId}/equipments")
    public ResponseEntity<?> getEquipments(@PathVariable Long zoneId,
                                           HttpServletRequest request) {
        try {
            if (!isInternalCall(request)) {
                Zone zone = siteService.getZoneById(zoneId);
                Site site = siteService.getSiteById(zone.getSiteId());
                if (!isOwnSite(request, site))
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé"));
            }
            return ResponseEntity.ok(zoneService.getEquipmentsByZone(zoneId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/zones/{zoneId}/equipments")
    public ResponseEntity<?> addEquipment(@PathVariable Long zoneId,
                                          @RequestBody ZoneDTO.EquipmentRequest req,
                                          HttpServletRequest request) {
        try {
            if (!isInternalCall(request)) {
                Zone zone = siteService.getZoneById(zoneId);
                Site site = siteService.getSiteById(zone.getSiteId());
                if (!isOwnSite(request, site))
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé"));
            }
            return ResponseEntity.ok(zoneService.addEquipment(zoneId, req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/equipments/{equipId}/toggle-status")
    public ResponseEntity<?> toggleEquipmentStatus(@PathVariable Long equipId) {
        try {
            return ResponseEntity.ok(zoneService.toggleEquipmentStatus(equipId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/equipments/{equipId}")
    public ResponseEntity<?> deleteEquipment(@PathVariable Long equipId) {
        try {
            zoneService.deleteEquipment(equipId);
            return ResponseEntity.ok(Map.of("message", "Équipement supprimé"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}