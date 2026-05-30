package com.energy.site.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.energy.site.DTO.CreateSiteRequest;
import com.energy.site.DTO.ZoneDTO;
import com.energy.site.entities.Site;
import com.energy.site.entities.Zone;
import com.energy.site.repository.SiteRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SiteManagementService {

    private final SiteRepository siteRepo;
    private final ZoneService    zoneService; 

    // ── Sites ─────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Site> getAllSites() {
        return siteRepo.findAll();
    }

    @Transactional(readOnly = true)
    public Site getSiteById(Long id) {
        return siteRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Site non trouvé: " + id));
    }

    @Transactional(readOnly = true)
    public Optional<Site> getSiteByName(String siteName) {
        if (siteName == null) return Optional.empty();
        return siteRepo.findBySiteName(siteName.trim());
    }

    @Transactional
    public Site createSite(CreateSiteRequest req) {
        if (siteRepo.findBySiteName(req.getSiteName()).isPresent())
            throw new RuntimeException("Site déjà existant: " + req.getSiteName());

        Site site = Site.builder()
            .siteName(req.getSiteName().trim())
            .address(req.getAddress())
            .type(req.getType())
            .surface(req.getSurface())
            .nbrEmployees(req.getNbrEmployees())
            .build();

        Site savedSite = siteRepo.save(site);

        if (req.getZones() != null) {
            req.getZones().forEach(zr -> {
                ZoneDTO.ZoneRequest zoneReq = new ZoneDTO.ZoneRequest();
                zoneReq.setName(zr.getName());
                zoneReq.setSurface(zr.getSurface());
                zoneReq.setNbrPeople(zr.getNbrPeople());
                zoneReq.setSfmAreaId(zr.getSfmAreaId());
                zoneReq.setSiteId(savedSite.getId());
                if (zr.getEquipments() != null) {
                    zoneReq.setEquipments(zr.getEquipments().stream().map(er -> {
                        ZoneDTO.EquipmentRequest eq = new ZoneDTO.EquipmentRequest();
                        eq.setName(er.getName());
                        eq.setDesignation(er.getDesignation());
                        eq.setSerialNumber(er.getSerialNumber());
                        eq.setPuissanceW(er.getPuissanceW());
                        return eq;
                    }).collect(Collectors.toList()));
                }
                zoneService.addZone(zoneReq); // ✅ appel direct
            });
        }
        return savedSite;
    }

    @Transactional
    public Site updateSite(Long id, CreateSiteRequest req) {
        Site site = getSiteById(id);
        if (req.getSiteName()     != null) site.setSiteName(req.getSiteName().trim());
        if (req.getAddress()      != null) site.setAddress(req.getAddress());
        if (req.getType()         != null) site.setType(req.getType());
        if (req.getSurface()      != null) site.setSurface(req.getSurface());
        if (req.getNbrEmployees() != null) site.setNbrEmployees(req.getNbrEmployees());
        return siteRepo.save(site);
    }

    @Transactional
    public void deleteSite(Long id) {
        siteRepo.deleteById(id);
    }

    @Transactional
    public Site findOrCreateSite(String siteName) {
        return getSiteByName(siteName).orElseGet(() -> {
            CreateSiteRequest req = new CreateSiteRequest();
            req.setSiteName(siteName.trim());
            req.setAddress("");
            req.setType("Bureau");
            req.setSurface(0.0);
            req.setNbrEmployees(0);
            return createSite(req);
        });
    }

    // ── Zones (appel direct ZoneService) ──────────────────────────

    public List<Zone> getZonesBySite(Long siteId) {
        return zoneService.getZonesBySite(siteId); // ✅
    }

    public Zone getZoneById(Long zoneId) {
        return zoneService.getZoneById(zoneId); // ✅
    }

    public Zone addZone(Long siteId, CreateSiteRequest.ZoneRequest req) {
        ZoneDTO.ZoneRequest zoneReq = new ZoneDTO.ZoneRequest();
        zoneReq.setName(req.getName());
        zoneReq.setSurface(req.getSurface());
        zoneReq.setNbrPeople(req.getNbrPeople());
        zoneReq.setSfmAreaId(req.getSfmAreaId());
        zoneReq.setSiteId(siteId);
        if (req.getEquipments() != null) {
            zoneReq.setEquipments(req.getEquipments().stream().map(er -> {
                ZoneDTO.EquipmentRequest eq = new ZoneDTO.EquipmentRequest();
                eq.setName(er.getName());
                eq.setDesignation(er.getDesignation());
                eq.setSerialNumber(er.getSerialNumber());
                eq.setPuissanceW(er.getPuissanceW());
                return eq;
            }).collect(Collectors.toList()));
        }
        return zoneService.addZone(zoneReq); // ✅
    }

    public Zone updateZone(Long zoneId, CreateSiteRequest.ZoneRequest req) {
        ZoneDTO.ZoneRequest zoneReq = new ZoneDTO.ZoneRequest();
        zoneReq.setName(req.getName());
        zoneReq.setNbrPeople(req.getNbrPeople());
        zoneReq.setNbrEquipments(req.getNbrEquipments());
        zoneReq.setStatus(req.getStatus());
        return zoneService.updateZone(zoneId, zoneReq); // ✅
    }

    public void deleteZone(Long zoneId) {
        zoneService.deleteZone(zoneId); // ✅
    }

    public Zone toggleZoneStatus(Long zoneId) {
        return zoneService.toggleZoneStatus(zoneId); // ✅
    }

    public List<Zone> syncSfmAreaIds(Long siteId, List<Map<String, Object>> payload) {
        return zoneService.syncSfmAreaIds(siteId, payload); // ✅
    }
}