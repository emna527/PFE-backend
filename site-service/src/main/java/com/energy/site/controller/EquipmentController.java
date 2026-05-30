package com.energy.site.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.energy.site.DTO.ZoneDTO;
import com.energy.site.service.ZoneService;

import java.util.Map;

@RestController
@RequestMapping("/equipments")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class EquipmentController {

    private final ZoneService zoneService;

    @PutMapping("/{equipId}/toggle-status")
    public ResponseEntity<?> toggleStatus(@PathVariable Long equipId) {
        try {
            return ResponseEntity.ok(zoneService.toggleEquipmentStatus(equipId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{equipId}")
    public ResponseEntity<?> deleteEquipment(@PathVariable Long equipId) {
        try {
            zoneService.deleteEquipment(equipId);
            return ResponseEntity.ok(Map.of("message", "Équipement supprimé"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}