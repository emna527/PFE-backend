package com.energy.site.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.energy.site.DTO.ZoneDTO;
import com.energy.site.entities.Equipment;
import com.energy.site.entities.Zone;
import com.energy.site.repository.EquipmentRepository;
import com.energy.site.repository.ZoneRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ZoneService {

    private final ZoneRepository      zoneRepo;
    private final EquipmentRepository equipRepo;

    // ── Zones ─────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Zone> getAllZones() {
        return zoneRepo.findAll();
    }

    @Transactional(readOnly = true)
    public List<Zone> getZonesBySite(Long siteId) {
        return zoneRepo.findBySiteId(siteId);
    }

    @Transactional(readOnly = true)
    public Zone getZoneById(Long zoneId) {
        return zoneRepo.findByAreaId(zoneId)
            .orElseThrow(() -> new RuntimeException("Zone non trouvée: " + zoneId));
    }

    @Transactional(readOnly = true)
    public Zone getZoneBySfmAreaId(Long sfmAreaId) {
        return zoneRepo.findBySfmAreaId(sfmAreaId)
            .orElseThrow(() -> new RuntimeException("Zone SFM non trouvée: " + sfmAreaId));
    }

    @Transactional
    public Zone findOrCreateZone(ZoneDTO.ZoneFindOrCreateRequest req) {
        if (req.getSfmAreaId() != null) {
            var byId = zoneRepo.findBySfmAreaId(req.getSfmAreaId());
            if (byId.isPresent()) {
                Zone z = byId.get();
                syncZoneInfo(z, req);
                return zoneRepo.save(z);
            }
        }
        if (req.getSiteId() != null && req.getAreaName() != null) {
            var byName = zoneRepo.findBySiteIdAndAreaName(req.getSiteId(), req.getAreaName().trim());
            if (byName.isPresent()) {
                Zone z = byName.get();
                syncZoneInfo(z, req);
                return zoneRepo.save(z);
            }
        }
        Zone newZone = Zone.builder()
            .areaName(req.getAreaName() != null ? req.getAreaName().trim() : "Zone inconnue")
            .siteId(req.getSiteId())
            .sfmAreaId(req.getSfmAreaId())
            .surface(req.getSurface()       != null ? req.getSurface()       : 0.0)
            .nbrPeople(req.getNbrPeople()   != null ? req.getNbrPeople()     : 0)
            .nbrDevices(req.getNbrDevices() != null ? req.getNbrDevices()    : 0)
            .nbrEquipments(req.getNbrEquipments() != null ? req.getNbrEquipments() : 0)
            .build();
        return zoneRepo.save(newZone);
    }

    private void syncZoneInfo(Zone zone, ZoneDTO.ZoneFindOrCreateRequest req) {
        if (req.getSfmAreaId()     != null) zone.setSfmAreaId(req.getSfmAreaId());
        if (req.getAreaName()      != null) zone.setAreaName(req.getAreaName().trim());
        if (req.getSiteId()        != null) zone.setSiteId(req.getSiteId());
        if (req.getSurface()       != null) zone.setSurface(req.getSurface());
        if (req.getNbrPeople()     != null) zone.setNbrPeople(req.getNbrPeople());
        if (req.getNbrDevices()    != null) zone.setNbrDevices(req.getNbrDevices());
        if (req.getNbrEquipments() != null) zone.setNbrEquipments(req.getNbrEquipments());
    }

    @Transactional
    public Zone addZone(ZoneDTO.ZoneRequest req) {
        Zone zone = Zone.builder()
            .areaName(req.getName())
            .surface(req.getSurface())
            .nbrPeople(req.getNbrPeople() != null ? req.getNbrPeople() : 0)
            .sfmAreaId(req.getSfmAreaId())
            .siteId(req.getSiteId())
            .build();

        Zone savedZone = zoneRepo.save(zone);

        if (req.getEquipments() != null && !req.getEquipments().isEmpty()) {
            List<Equipment> equips = req.getEquipments().stream().map(er ->
                Equipment.builder()
                    .name(er.getName())
                    .designation(er.getDesignation())
                    .serialNumber(er.getSerialNumber())
                    .puissanceW(er.getPuissanceW())
                    .zone(savedZone)
                    .build()
            ).collect(Collectors.toList());
            equipRepo.saveAll(equips);
        }
        return zoneRepo.findByAreaId(savedZone.getAreaId()).orElse(savedZone);
    }

    @Transactional
    public Zone updateZone(Long zoneId, ZoneDTO.ZoneRequest req) {
        Zone zone = getZoneById(zoneId);
        if (req.getName()          != null) zone.setAreaName(req.getName());
        if (req.getNbrPeople()     != null) zone.setNbrPeople(req.getNbrPeople());
        if (req.getNbrEquipments() != null) zone.setNbrEquipments(req.getNbrEquipments());
        if (req.getStatus()        != null) zone.setStatus(req.getStatus());
        return zoneRepo.save(zone);
    }

    @Transactional
    public void deleteZone(Long zoneId) {
        equipRepo.deleteByZoneAreaId(zoneId);
        zoneRepo.deleteById(zoneId);
    }

    @Transactional
    public Zone toggleZoneStatus(Long zoneId) {
        Zone zone = getZoneById(zoneId);
        String newStatus = "INACTIVE".equals(zone.getStatus()) ? "ACTIVE" : "INACTIVE";
        zone.setStatus(newStatus);

        String equipStatus = "INACTIVE".equals(newStatus) ? "BLOCKED" : "ACTIVE";
        List<Equipment> equips = equipRepo.findByZoneAreaId(zoneId);
        equips.forEach(eq -> eq.setStatus(equipStatus));
        equipRepo.saveAll(equips);

        return zoneRepo.save(zone);
    }

    @Transactional
    public List<Zone> syncSfmAreaIds(Long siteId, List<Map<String, Object>> payload) {
        List<Zone> zones = zoneRepo.findBySiteId(siteId);
        payload.forEach(p -> {
            String name    = (String) p.get("name");
            Object sfmRaw  = p.get("sfmAreaId");
            Long sfmAreaId = sfmRaw != null ? ((Number) sfmRaw).longValue() : null;
            zones.stream()
                .filter(z -> z.getAreaName().equalsIgnoreCase(name) && z.getSfmAreaId() == null)
                .findFirst()
                .ifPresent(z -> {
                    z.setSfmAreaId(sfmAreaId);
                    zoneRepo.save(z);
                });
        });
        return zoneRepo.findBySiteId(siteId);
    }

    // ── Équipements ───────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Equipment> getEquipmentsByZone(Long zoneId) {
        return equipRepo.findByZoneAreaId(zoneId);
    }

    @Transactional(readOnly = true)
    public Equipment getEquipmentById(Long equipId) {
        return equipRepo.findById(equipId)
            .orElseThrow(() -> new RuntimeException("Équipement non trouvé: " + equipId));
    }

    @Transactional
    public Equipment addEquipment(Long zoneId, ZoneDTO.EquipmentRequest req) {
        Zone zone = getZoneById(zoneId);
        return equipRepo.save(Equipment.builder()
            .name(req.getName())
            .designation(req.getDesignation())
            .serialNumber(req.getSerialNumber())
            .puissanceW(req.getPuissanceW())
            .zone(zone)
            .build());
    }

    @Transactional
    public Equipment toggleEquipmentStatus(Long equipId) {
        Equipment eq = getEquipmentById(equipId);
        String newStatus = "BLOCKED".equals(eq.getStatus()) ? "ACTIVE" : "BLOCKED";
        eq.setStatus(newStatus);
        return equipRepo.save(eq);
    }

    @Transactional
    public void deleteEquipment(Long equipId) {
        equipRepo.deleteById(equipId);
    }
}