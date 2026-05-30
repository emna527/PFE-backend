package com.energy.report.client;

import com.energy.report.DTO.ZoneFeignDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ← pointe vers site-service (8086) qui expose /zones/**
@FeignClient(name = "site-service-zones", url = "${zone.service.url:http://localhost:8086}")
public interface ZoneClient {

    @PostMapping("/zones/find-or-create")
    ZoneFeignDTO.ZoneResponse findOrCreate(
        @RequestBody ZoneFeignDTO.ZoneFindOrCreateRequest req);

    @GetMapping("/zones/{zoneId}")
    ZoneFeignDTO.ZoneResponse getZoneById(
        @PathVariable("zoneId") Long zoneId);

    @GetMapping("/zones/by-sfm/{sfmAreaId}")
    ZoneFeignDTO.ZoneResponse getZoneBySfmAreaId(
        @PathVariable("sfmAreaId") Long sfmAreaId);

    @GetMapping("/zones/by-site/{siteId}")
    List<ZoneFeignDTO.ZoneResponse> getZonesBySite(
        @PathVariable("siteId") Long siteId);

    @GetMapping("/zones/all")
    List<ZoneFeignDTO.ZoneResponse> getAllZones();

    @PostMapping("/zones")
    ZoneFeignDTO.ZoneResponse addZone(
        @RequestBody ZoneFeignDTO.ZoneFindOrCreateRequest req);

    @PutMapping("/zones/{zoneId}")
    ZoneFeignDTO.ZoneResponse updateZone(
        @PathVariable("zoneId") Long zoneId,
        @RequestBody ZoneFeignDTO.ZoneFindOrCreateRequest req);

    @DeleteMapping("/zones/{zoneId}")
    void deleteZone(
        @PathVariable("zoneId") Long zoneId);

    @PutMapping("/zones/{zoneId}/toggle-status")
    ZoneFeignDTO.ZoneResponse toggleStatus(
        @PathVariable("zoneId") Long zoneId);

    @PostMapping("/zones/by-site/{siteId}/sync-sfm")
    List<ZoneFeignDTO.ZoneResponse> syncSfmAreaIds(
        @PathVariable("siteId") Long siteId,
        @RequestBody List<Map<String, Object>> payload);

    @PostMapping("/zones/{zoneId}/equipments")
    ZoneFeignDTO.ZoneResponse addEquipment(
        @PathVariable("zoneId") Long zoneId,
        @RequestBody ZoneFeignDTO.ZoneFindOrCreateRequest req);
}