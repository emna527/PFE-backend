package com.energy.site.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.energy.site.DTO.ZoneDTO;
import com.energy.site.service.ZoneService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/zones")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ZoneController {

    private final ZoneService zoneService;

    // ── Zones ─────────────────────────────────────────────────────

    @GetMapping("/all")
    public ResponseEntity<?> getAllZones() {
        return ResponseEntity.ok(zoneService.getAllZones());
    }

    @GetMapping("/by-site/{siteId}")
    public ResponseEntity<?> getZonesBySite(@PathVariable Long siteId) {
        return ResponseEntity.ok(zoneService.getZonesBySite(siteId));
    }

    @GetMapping("/{zoneId}")
    public ResponseEntity<?> getZoneById(@PathVariable Long zoneId) {
        try {
            return ResponseEntity.ok(zoneService.getZoneById(zoneId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/by-sfm/{sfmAreaId}")
    public ResponseEntity<?> getZoneBySfmAreaId(@PathVariable Long sfmAreaId) {
        try {
            return ResponseEntity.ok(zoneService.getZoneBySfmAreaId(sfmAreaId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/find-or-create")
    public ResponseEntity<?> findOrCreate(@RequestBody ZoneDTO.ZoneFindOrCreateRequest req) {
        try {
            return ResponseEntity.ok(zoneService.findOrCreateZone(req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> addZone(@RequestBody ZoneDTO.ZoneRequest req) {
        try {
            return ResponseEntity.ok(zoneService.addZone(req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{zoneId}")
    public ResponseEntity<?> updateZone(@PathVariable Long zoneId,
                                        @RequestBody ZoneDTO.ZoneRequest req) {
        try {
            return ResponseEntity.ok(zoneService.updateZone(zoneId, req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{zoneId}")
    public ResponseEntity<?> deleteZone(@PathVariable Long zoneId) {
        try {
            zoneService.deleteZone(zoneId);
            return ResponseEntity.ok(Map.of("message", "Zone supprimée"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{zoneId}/toggle-status")
    public ResponseEntity<?> toggleStatus(@PathVariable Long zoneId) {
        try {
            return ResponseEntity.ok(zoneService.toggleZoneStatus(zoneId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/by-site/{siteId}/sync-sfm")
    public ResponseEntity<?> syncSfmAreaIds(@PathVariable Long siteId,
                                             @RequestBody List<Map<String, Object>> payload) {
        try {
            return ResponseEntity.ok(zoneService.syncSfmAreaIds(siteId, payload));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── Équipements ───────────────────────────────────────────────

    @GetMapping("/{zoneId}/equipments")
    public ResponseEntity<?> getEquipments(@PathVariable Long zoneId) {
        try {
            return ResponseEntity.ok(zoneService.getEquipmentsByZone(zoneId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{zoneId}/equipments")
    public ResponseEntity<?> addEquipment(@PathVariable Long zoneId,
                                          @RequestBody ZoneDTO.EquipmentRequest req) {
        try {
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
}