package com.energy.report.controller;

import com.energy.report.DTO.SfmResponseDTO;
import com.energy.report.DTO.ZoneFeignDTO;
import com.energy.report.entities.EnergyReportHistory;
import com.energy.report.service.EnergyService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.energy.report.DTO.ZoneTotalDTO;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/energy")
@CrossOrigin(origins = "http://localhost:4200")
public class EnergyController {

    @Autowired
    private EnergyService energyService;

    // ── Helpers JWT ───────────────────────────────────────────────

    private String getRole(HttpServletRequest req) {
        Object role = req.getAttribute("role");
        return role != null ? role.toString() : null;
    }

    private Long getZoneId(HttpServletRequest req) {
        Object zoneId = req.getAttribute("zoneId");
        return zoneId != null ? ((Number) zoneId).longValue() : null;
    }

    private String getSiteName(HttpServletRequest req) {
        Object siteName = req.getAttribute("siteName");
        return siteName != null ? siteName.toString() : null;
    }

    private boolean isSiteAccessForbidden(HttpServletRequest req, String requestedSite) {
        String role     = getRole(req);
        String siteName = getSiteName(req);

        if (role == null) return true;
        if ("SUB_ADMIN".equals(role)) return false;
        if ("USER".equals(role)) return true;
        if (siteName == null || siteName.isBlank()) return false;
        return !siteName.trim().equalsIgnoreCase(requestedSite.trim());
    }

    /**
     * Vérifie qu'une zone appartient au site de l'ADMIN connecté.
     * Utilise ZoneFeignDTO.ZoneResponse au lieu de l'ancienne entité Zone.
     */
    private boolean isZoneForbidden(ZoneFeignDTO.ZoneResponse zone, String userSite) {
        if (zone == null) return true;
        String siteName = energyService.getSiteNameByZoneId(zone.getAreaId());
        return siteName == null || !siteName.equalsIgnoreCase(userSite);
    }

    // ── API SFM ───────────────────────────────────────────────────

    @GetMapping("/report/{siteName}")
    public ResponseEntity<?> getReport(
            @PathVariable String siteName,
            @RequestParam Long startDate,
            @RequestParam Long endDate,
            HttpServletRequest req) {
        try {
            if (isSiteAccessForbidden(req, siteName))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé à ce site"));
            SfmResponseDTO report = energyService.fetchAndSaveReport(siteName, startDate, endDate);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/report/area/{areaId}")
    public ResponseEntity<?> getAreaReport(
            @PathVariable Long areaId,
            @RequestParam Long startDate,
            @RequestParam Long endDate) {
        try {
            SfmResponseDTO report = energyService.fetchAndSaveReport(
                "area/" + areaId, startDate, endDate);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── ADMIN — Site ──────────────────────────────────────────────

    @GetMapping("/site/{siteName}/total")
    public ResponseEntity<?> getSiteTotal(
            @PathVariable String siteName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            HttpServletRequest req) {
        try {
            if (isSiteAccessForbidden(req, siteName))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé à ce site"));
            return ResponseEntity.ok(energyService.getSiteTotal(siteName, start, end));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/site/{siteName}/daily")
    public ResponseEntity<?> getSiteDailyAggregation(
            @PathVariable String siteName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            HttpServletRequest req) {
        try {
            if (isSiteAccessForbidden(req, siteName))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé à ce site"));
            return ResponseEntity.ok(energyService.getDailyAggregation(siteName, start, end));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/site/{siteName}/monthly")
    public ResponseEntity<?> getSiteMonthlyAggregation(
            @PathVariable String siteName,
            @RequestParam int annee,
            HttpServletRequest req) {
        try {
            if (isSiteAccessForbidden(req, siteName))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé à ce site"));
            return ResponseEntity.ok(energyService.getMonthlyAggregation(siteName, annee));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/site/{siteName}/yearly")
    public ResponseEntity<?> getSiteYearlyAggregation(
            @PathVariable String siteName,
            HttpServletRequest req) {
        try {
            if (isSiteAccessForbidden(req, siteName))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé à ce site"));
            return ResponseEntity.ok(energyService.getYearlyAggregation(siteName));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── USER — Zone ───────────────────────────────────────────────

    @GetMapping("/zone/my")
    public ResponseEntity<?> getMyZone(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            HttpServletRequest req) {
        try {
            String role     = getRole(req);
            Long   zoneId   = getZoneId(req);
            String siteName = getSiteName(req);

            // USER → sa zone spécifique
            if ("USER".equals(role)) {
                if (zoneId == null)
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of("error", "Aucune zone assignée à ce compte"));
                return ResponseEntity.ok(energyService.getZoneTotal(zoneId, start, end));
            }

            // ADMIN → total de son site
            if (siteName == null || siteName.isBlank())
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Site non défini"));
            return ResponseEntity.ok(energyService.getSiteTotal(siteName, start, end));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/zone/{zoneId}/total")
    public ResponseEntity<?> getZoneTotal(
            @PathVariable Long zoneId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            HttpServletRequest req) {
        try {
            String role       = getRole(req);
            Long   userZoneId = getZoneId(req);
            String userSite   = getSiteName(req);

            if ("USER".equals(role) && !zoneId.equals(userZoneId))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé à cette zone"));

            // ← ZoneFeignDTO.ZoneResponse au lieu de Zone
            if (role != null && role.startsWith("ADMIN") && !"SUB_ADMIN".equals(role)) {
                ZoneFeignDTO.ZoneResponse zone = energyService.getZoneById(zoneId);
                if (isZoneForbidden(zone, userSite))
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of("error", "Cette zone n'appartient pas à votre site"));
            }
            return ResponseEntity.ok(energyService.getZoneTotal(zoneId, start, end));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/zone/{zoneId}/daily")
    public ResponseEntity<?> getZoneDailyAggregation(
            @PathVariable Long zoneId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            HttpServletRequest req) {
        try {
            String role       = getRole(req);
            Long   userZoneId = getZoneId(req);
            String userSite   = getSiteName(req);

            if ("USER".equals(role) && !zoneId.equals(userZoneId))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé à cette zone"));

            if (role != null && role.startsWith("ADMIN") && !"SUB_ADMIN".equals(role)) {
                ZoneFeignDTO.ZoneResponse zone = energyService.getZoneById(zoneId);
                if (isZoneForbidden(zone, userSite))
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of("error", "Cette zone n'appartient pas à votre site"));
            }
            return ResponseEntity.ok(energyService.getZoneDailyAggregation(zoneId, start, end));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/zone/{zoneId}/monthly")
    public ResponseEntity<?> getZoneMonthlyAggregation(
            @PathVariable Long zoneId,
            @RequestParam int annee,
            HttpServletRequest req) {
        try {
            String role       = getRole(req);
            Long   userZoneId = getZoneId(req);
            String userSite   = getSiteName(req);

            if ("USER".equals(role) && !zoneId.equals(userZoneId))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé à cette zone"));

            if (role != null && role.startsWith("ADMIN") && !"SUB_ADMIN".equals(role)) {
                ZoneFeignDTO.ZoneResponse zone = energyService.getZoneById(zoneId);
                if (isZoneForbidden(zone, userSite))
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of("error", "Cette zone n'appartient pas à votre site"));
            }
            return ResponseEntity.ok(energyService.getZoneMonthlyAggregation(zoneId, annee));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── Historique ────────────────────────────────────────────────

    @GetMapping("/history/all")
    public ResponseEntity<?> getAllHistory(HttpServletRequest req) {
        String role     = getRole(req);
        String siteName = getSiteName(req);

        if (role != null && role.startsWith("ADMIN") && !"SUB_ADMIN".equals(role)) {
            if (siteName == null)
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé"));
            return ResponseEntity.ok(energyService.getHistory(siteName));
        }
        return ResponseEntity.ok(energyService.getAllHistory());
    }

    @GetMapping("/history/{siteName}")
    public ResponseEntity<?> getHistory(
            @PathVariable String siteName,
            HttpServletRequest req) {
        if (isSiteAccessForbidden(req, siteName))
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Accès refusé à ce site"));
        return ResponseEntity.ok(energyService.getHistory(siteName));
    }

    @GetMapping("/latest/{siteName}")
    public ResponseEntity<?> getLatest(
            @PathVariable String siteName,
            HttpServletRequest req) {
        if (isSiteAccessForbidden(req, siteName))
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Accès refusé à ce site"));
        EnergyReportHistory latest = energyService.getLatestReport(siteName);
        if (latest == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(latest);
    }

    @GetMapping("/history/{siteName}/period")
    public ResponseEntity<?> getHistoryByPeriod(
            @PathVariable String siteName,
            @RequestParam Long startDate,
            @RequestParam Long endDate,
            HttpServletRequest req) {
        if (isSiteAccessForbidden(req, siteName))
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Accès refusé à ce site"));
        return ResponseEntity.ok(
                energyService.getHistoryByPeriod(siteName, startDate, endDate));
    }

    // ── Agrégations ───────────────────────────────────────────────

    @GetMapping("/aggregation/daily/{siteName}")
    public ResponseEntity<?> getDailyAggregation(
            @PathVariable String siteName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            HttpServletRequest req) {
        try {
            if (isSiteAccessForbidden(req, siteName))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé à ce site"));
            return ResponseEntity.ok(energyService.getDailyAggregation(siteName, start, end));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/aggregation/weekly/{siteName}")
    public ResponseEntity<?> getWeeklyAggregation(
            @PathVariable String siteName,
            @RequestParam int annee,
            HttpServletRequest req) {
        try {
            if (isSiteAccessForbidden(req, siteName))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé à ce site"));
            return ResponseEntity.ok(energyService.getWeeklyAggregation(siteName, annee));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/aggregation/monthly/{siteName}")
    public ResponseEntity<?> getMonthlyAggregation(
            @PathVariable String siteName,
            @RequestParam int annee,
            HttpServletRequest req) {
        try {
            if (isSiteAccessForbidden(req, siteName))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé à ce site"));
            return ResponseEntity.ok(energyService.getMonthlyAggregation(siteName, annee));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/aggregation/yearly/{siteName}")
    public ResponseEntity<?> getYearlyAggregation(
            @PathVariable String siteName,
            HttpServletRequest req) {
        try {
            if (isSiteAccessForbidden(req, siteName))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé à ce site"));
            return ResponseEntity.ok(energyService.getYearlyAggregation(siteName));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── Zones ─────────────────────────────────────────────────────

    @GetMapping("/zone/sync/{zoneId}")
    public ResponseEntity<?> syncZone(
            @PathVariable Long zoneId,
            @RequestParam Long startDate,
            @RequestParam Long endDate) {
        try {
            // ← retourne ZoneFeignDTO.ZoneResponse au lieu de Zone
            ZoneFeignDTO.ZoneResponse saved = energyService.syncZone(zoneId, startDate, endDate);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/zone/all")
    public ResponseEntity<?> getAllZones(HttpServletRequest req) {
        String role     = getRole(req);
        String siteName = getSiteName(req);

        if (role != null && role.startsWith("ADMIN") && !"SUB_ADMIN".equals(role)) {
            if (siteName != null && !siteName.isBlank())
                return ResponseEntity.ok(energyService.getZonesBySiteName(siteName));
            return ResponseEntity.ok(energyService.getAllZones());
        }
        return ResponseEntity.ok(energyService.getAllZones());
    }

    @GetMapping("/zones/by-site/{siteName}")
    public ResponseEntity<?> getZonesBySiteName(
            @PathVariable String siteName,
            HttpServletRequest req) {
        try {
            String role       = getRole(req);
            String callerSite = getSiteName(req);

            if (role != null && role.startsWith("ADMIN") && !"SUB_ADMIN".equals(role)) {
                if (callerSite != null && !callerSite.isBlank()
                        && !callerSite.trim().equalsIgnoreCase(siteName.trim()))
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of("error", "Accès refusé : site non autorisé"));
            }
            return ResponseEntity.ok(energyService.getZonesBySiteName(siteName));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/zone/site/{siteId}")
    public ResponseEntity<?> getZonesBySite(
            @PathVariable Long siteId,
            HttpServletRequest req) {
        String role     = getRole(req);
        String siteName = getSiteName(req);

        if (role != null && role.startsWith("ADMIN") && !"SUB_ADMIN".equals(role)) {
            Long userSiteId = energyService.getSiteIdByName(siteName);
            if (userSiteId == null || !userSiteId.equals(siteId))
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Accès refusé à ce site"));
        }
        return ResponseEntity.ok(energyService.getZonesBySite(siteId));
    }

    @GetMapping("/anomalies/{siteName}")
    public ResponseEntity<?> getAnomalies(
            @PathVariable String siteName,
            HttpServletRequest req) {
        if (isSiteAccessForbidden(req, siteName))
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Accès refusé à ce site"));
        return ResponseEntity.ok(energyService.getAnomalies(siteName));
    }
    @GetMapping("/zone/my/history")
    public ResponseEntity<?> getMyZoneHistory(HttpServletRequest req) {
        String role   = getRole(req);
        Long   zoneId = getZoneId(req);

        // USER → historique de sa zone
        if ("USER".equals(role)) {
            if (zoneId == null)
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Aucune zone assignée"));
            return ResponseEntity.ok(energyService.getZoneHistory(zoneId));
        }

        // ADMIN → historique de son site
        String siteName = getSiteName(req);
        if (siteName == null || siteName.isBlank())
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Site non défini"));
        return ResponseEntity.ok(energyService.getHistory(siteName));
    }
}