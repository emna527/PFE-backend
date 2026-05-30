package com.energy.report.service;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.energy.report.DTO.AggregationDTO;
import com.energy.report.DTO.SfmResponseDTO;
import com.energy.report.DTO.SiteFeignDTO;
import com.energy.report.DTO.SiteTotalDTO;
import com.energy.report.DTO.ZoneFeignDTO;
import com.energy.report.DTO.ZoneTotalDTO;
import com.energy.report.client.SiteClient;
import com.energy.report.client.ZoneClient;
import com.energy.report.entities.Consommation;
import com.energy.report.entities.EnergyReportHistory;
import com.energy.report.repository.ConsommationRepository;
import com.energy.report.repository.EnergyReportRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class EnergyService {
    @Autowired private RestTemplate           restTemplate;
    @Autowired private EnergyReportRepository reportRepository;
    @Autowired private ConsommationRepository consommationRepository;
    @Autowired private SiteClient         siteClient;
    @Autowired private ZoneClient             zoneClient;
    @Autowired private ObjectMapper           objectMapper;

    @Value("${user.service.url:http://localhost:8081}")
    private String userServiceUrl;
    @Value("${sfm.fake.base-url}")
    private String sfmFakeBaseUrl;
    @Value("${sfm.fake.sites}")
    private String sfmFakeSites;
    @Value("${sfm.api.base-url}")
    private String sfmBaseUrl;
    @Value("${sfm.api.site-name}")
    private String sfmSiteName;

    private URI buildUri(String rawUrl) {
        try { return new URI(rawUrl); }
        catch (Exception e) { throw new RuntimeException("URL invalide: " + rawUrl, e); }
    }

    private org.springframework.http.HttpEntity<Void> buildHeaders() {
        org.springframework.http.HttpHeaders h = new org.springframework.http.HttpHeaders();
        h.set("Accept", "application/json");
        return new org.springframework.http.HttpEntity<>(h);
    }

    private String resolveBaseUrl(String siteName) {
        if (siteName == null) return sfmBaseUrl;
        for (String fake : sfmFakeSites.split(",")) {
            if (fake.trim().equalsIgnoreCase(siteName.trim())) return sfmFakeBaseUrl;
        }
        return sfmBaseUrl;
    }


    public SfmResponseDTO fetchAndSaveReport(String siteName, Long startDate, Long endDate) {
        try {
            String nameToUse = (siteName == null || siteName.isEmpty())
                    ? sfmSiteName.trim() : siteName.trim();

            LocalDate localStart = Instant.ofEpochMilli(startDate)
                    .atZone(ZoneOffset.UTC).toLocalDate();
            LocalDate localEnd = Instant.ofEpochMilli(endDate)
                    .atZone(ZoneOffset.UTC).toLocalDate();

            String baseUrl     = resolveBaseUrl(nameToUse);
            String encodedName = nameToUse.replace(" ", "%20");
            String rawUrl      = baseUrl + "/" + encodedName
                    + "?startDate=" + startDate + "&endDate=" + endDate;

            System.out.println("URL appelée: " + rawUrl);

            SfmResponseDTO response = restTemplate.exchange(
                    buildUri(rawUrl), HttpMethod.GET,
                    buildHeaders(), SfmResponseDTO.class).getBody();

            if (response == null || !"success".equals(response.getStatus()))
                throw new RuntimeException("Réponse API invalide");

            LocalDate dateConsommation = localStart;
            long days = ChronoUnit.DAYS.between(localStart, localEnd) + 1;

            Consommation.TypePeriode type =
                (days <= 1)  ? Consommation.TypePeriode.JOURNALIER   :
                (days <= 7)  ? Consommation.TypePeriode.HEBDOMADAIRE :
                (days <= 31) ? Consommation.TypePeriode.MENSUEL      :
                               Consommation.TypePeriode.ANNUEL;

            final SiteFeignDTO site = siteClient.findOrCreate(
            		nameToUse,
            		response.getSiteInfo() != null ? response.getSiteInfo().getAddress()      : null,
            	    response.getSiteInfo() != null ? response.getSiteInfo().getType()         : null,
            		response.getSiteInfo() != null ? response.getSiteInfo().getSurface()      : null,
            		response.getSiteInfo() != null ? response.getSiteInfo().getTotalDevices() : null
            		);
                   

            if (response.getAreas() != null) {
                response.getAreas().forEach(area -> {
                    String zoneName  = area.getName().trim();
                    Long   sfmAreaId = ((Number) area.getId()).longValue();

                    ZoneFeignDTO.ZoneFindOrCreateRequest zoneReq = new ZoneFeignDTO.ZoneFindOrCreateRequest();
                    zoneReq.setAreaName(zoneName);
                    zoneReq.setSiteId(site.getId());
                    zoneReq.setSfmAreaId(sfmAreaId);

                    ZoneFeignDTO.ZoneResponse zone = zoneClient.findOrCreate(zoneReq);
                    Long zoneId = zone.getAreaId();

                    try {
                        String areaUrl = baseUrl + "/area/" + area.getId()
                            + "?startDate=" + startDate + "&endDate=" + endDate;

                        SfmResponseDTO areaReport = restTemplate.exchange(
                                buildUri(areaUrl), HttpMethod.GET,
                                buildHeaders(), SfmResponseDTO.class).getBody();

                        if (areaReport != null && "success".equals(areaReport.getStatus())) {

                            if (areaReport.getAreaInfo() != null) {
                                SfmResponseDTO.AreaInfoDTO info = areaReport.getAreaInfo();
                                ZoneFeignDTO.ZoneFindOrCreateRequest update = new ZoneFeignDTO.ZoneFindOrCreateRequest();
                                update.setAreaName(zoneName);
                                update.setSiteId(site.getId());
                                update.setSfmAreaId(sfmAreaId);
                                update.setSurface(info.getSurface()            != null ? info.getSurface()            : 0.0);
                                update.setNbrPeople(info.getNbrPeople()        != null ? info.getNbrPeople()          : 0);
                                update.setNbrDevices(info.getTotalDevices()    != null ? info.getTotalDevices()       : 0);
                                update.setNbrEquipments(info.getNbrEquipments()!= null ? info.getNbrEquipments()      : 0);
                                zone   = zoneClient.findOrCreate(update);
                                zoneId = zone.getAreaId();
                            }

                            if (areaReport.getGlobalConsumption() != null) {
                                boolean exists = consommationRepository
                                    .existsBySiteAndZoneIdAndStartDateAndEndDate(
                                        site.getId(), zoneId, localStart, localEnd);
                                if (!exists) {
                                	consommationRepository.save(Consommation.builder()
                                		    .siteId(site.getId())
                                		    .zoneId(zoneId)
                                        .totalKwh(areaReport.getGlobalConsumption().getTotalKwh() != null
                                            ? areaReport.getGlobalConsumption().getTotalKwh() : 0.0)
                                        .totalCostEur(areaReport.getGlobalConsumption().getTotalCostEur())
                                        .costPerKwh(areaReport.getGlobalConsumption().getCostPerKwh())
                                        .carbonFootprintKgCo2(areaReport.getGlobalConsumption().getCarbonFootprintKgCo2())
                                        .avgDailyKwh(areaReport.getGlobalConsumption().getAvgDailyKwh())
                                        .dateConsommation(dateConsommation)
                                        .typePeriode(type)
                                        .startDate(localStart).endDate(localEnd)
                                        .build());

                                    System.out.println("Zone [" + zoneName + "] sauvegardée : "
                                        + areaReport.getGlobalConsumption().getTotalKwh() + " kWh");

                                    saveDailyEntries(site, zoneId,
                                        areaReport.getGlobalConsumption(), localStart, localEnd);
                                }
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Erreur zone [" + zoneName + "]: " + e.getMessage());
                    }
                });
            }

            // ── Anti-doublon site ──────────────────────────────────
            boolean siteConsoExists = consommationRepository.existsBySiteIdAndStartDateAndEndDate(site.getId(), localStart, localEnd);

            if (!siteConsoExists) {
                consommationRepository.save(Consommation.builder()
                    .siteId(site.getId())
                    .totalKwh(response.getGlobalConsumption().getTotalKwh() != null
                        ? response.getGlobalConsumption().getTotalKwh() : 0.0)
                    .totalCostEur(response.getGlobalConsumption().getTotalCostEur())
                    .costPerKwh(response.getGlobalConsumption().getCostPerKwh())
                    .carbonFootprintKgCo2(response.getGlobalConsumption().getCarbonFootprintKgCo2())
                    .avgDailyKwh(response.getGlobalConsumption().getAvgDailyKwh())
                    .dateConsommation(dateConsommation)
                    .typePeriode(type)
                    .startDate(localStart).endDate(localEnd)
                    .build());
            }

            // ── Trends ────────────────────────────────────────────
            SfmResponseDTO.TrendsDTO trends = computeTrends(nameToUse, startDate, endDate,
                    response.getGlobalConsumption().getTotalKwh(),
                    response.getGlobalConsumption().getTotalCostEur());
            response.setTrendsComparison(trends);

            // ── Historique ────────────────────────────────────────
            boolean alreadyExists = reportRepository
                .existsBySiteNameAndStartDateAndEndDate(nameToUse, startDate, endDate);
            if (!alreadyExists) {
                reportRepository.save(EnergyReportHistory.builder()
                    .siteName(nameToUse).startDate(startDate).endDate(endDate)
                    .totalKwh(response.getGlobalConsumption().getTotalKwh())
                    .totalCostEur(response.getGlobalConsumption().getTotalCostEur())
                    .carbonFootprintKgCo2(response.getGlobalConsumption().getCarbonFootprintKgCo2())
                    .avgDailyKwh(response.getGlobalConsumption().getAvgDailyKwh())
                    .durationDays((int) days)
                    .rawResponse(objectMapper.writeValueAsString(response))
                    .fetchedAt(LocalDateTime.now()).status("success")
                    .build());
            } else {
                System.out.println("Rapport déjà existant pour "
                    + nameToUse + " [" + startDate + " → " + endDate + "] — ignoré.");
            }

            return response;
        } catch (Exception e) {
            throw new RuntimeException("Erreur API: " + e.getMessage());
        }
    }

    // ── Trends ────────────────────────────────────────────────────

    private SfmResponseDTO.TrendsDTO computeTrends(String siteName,
            Long startDate, Long endDate, double currentKwh, Double currentCostNullable) {
        double currentCost = currentCostNullable != null ? currentCostNullable : 0.0;
        SfmResponseDTO.TrendsDTO trends = new SfmResponseDTO.TrendsDTO();
        boolean hasData = false;

        var lastMonthOpt = reportRepository
                .findTopBySiteNameAndEndDateLessThanOrderByEndDateDesc(siteName, startDate);
        if (lastMonthOpt.isPresent()) {
            EnergyReportHistory prev = lastMonthOpt.get();
            if (prev.getTotalKwh() != null && prev.getTotalKwh() != 0.0) {
                trends.setVsLastMonth(buildChangeDTO(currentKwh, currentCost,
                        prev.getTotalKwh(), prev.getTotalCostEur()));
                hasData = true;
            }
        }

        long oneYearAgo = startDate - 365L * 24 * 60 * 60 * 1000;
        long margin     = 15L * 24 * 60 * 60 * 1000;
        List<EnergyReportHistory> lastYearResults = reportRepository
                .findClosestToStartDate(siteName, oneYearAgo,
                        oneYearAgo - margin, oneYearAgo + margin);
        if (!lastYearResults.isEmpty()) {
            EnergyReportHistory prev = lastYearResults.get(0);
            if (prev.getTotalKwh() != null && prev.getTotalKwh() != 0.0) {
                trends.setVsLastYear(buildChangeDTO(currentKwh, currentCost,
                        prev.getTotalKwh(), prev.getTotalCostEur()));
                hasData = true;
            }
        }
        return hasData ? trends : null;
    }

    private SfmResponseDTO.TrendsDTO.ChangeDTO buildChangeDTO(
            double currentKwh, double currentCost,
            double previousKwh, Double previousCostNullable) {
        double kwhVar  = Math.round(((currentKwh - previousKwh) / previousKwh * 100) * 10.0) / 10.0;
        double prevCost = previousCostNullable != null ? previousCostNullable : 0.0;
        double costVar  = prevCost != 0.0
                ? Math.round(((currentCost - prevCost) / prevCost * 100) * 10.0) / 10.0 : 0.0;
        SfmResponseDTO.TrendsDTO.ChangeDTO dto = new SfmResponseDTO.TrendsDTO.ChangeDTO();
        dto.setConsumptionChange((kwhVar  >= 0 ? "+" : "") + kwhVar  + "%");
        dto.setCostChange(       (costVar >= 0 ? "+" : "") + costVar + "%");
        return dto;
    }

    // ── Totaux Site ───────────────────────────────────────────────

    public SiteTotalDTO getSiteTotal(String siteName, LocalDate start, LocalDate end) {
        SiteFeignDTO site = siteClient.findBySiteName(siteName);
        if (site == null) throw new RuntimeException("Site non trouvé : " + siteName);
        List<Object[]> result = consommationRepository.findDailyAggregation(site.getId(), start, end);
        double totalKwh  = result.stream().mapToDouble(r -> ((Number) r[1]).doubleValue()).sum();
        double totalCost = result.stream()
                .mapToDouble(r -> r[2] != null ? ((Number) r[2]).doubleValue() : 0.0).sum();
        long days = ChronoUnit.DAYS.between(start, end) + 1;

        List<ZoneTotalDTO> zonesBreakdown = zoneClient.getZonesBySite(site.getId()).stream()
                .map(z -> buildZoneTotal(z.getAreaId(), z.getAreaName(), start, end))
                .collect(Collectors.toList());

        return SiteTotalDTO.builder()
                .siteName(siteName).startDate(start).endDate(end)
                .totalKwh(totalKwh).totalCostEur(totalCost)
                .avgDailyKwh(days > 0 ? totalKwh / days : 0.0)
                .zonesBreakdown(zonesBreakdown).build();
    }

    // ── Totaux Zone ───────────────────────────────────────────────

    public ZoneTotalDTO getZoneTotal(Long areaId, LocalDate start, LocalDate end) {
        Long realAreaId;
        try {
            ZoneFeignDTO.ZoneResponse zone = zoneClient.getZoneBySfmAreaId(areaId);
            realAreaId = zone.getAreaId();
        } catch (Exception e) {
            realAreaId = areaId;
        }
        ZoneFeignDTO.ZoneResponse zone = zoneClient.getZoneById(realAreaId);
        return buildZoneTotal(zone.getAreaId(), zone.getAreaName(), start, end);
    }

    private ZoneTotalDTO buildZoneTotal(Long zoneId, String areaName,
                                        LocalDate start, LocalDate end) {
        List<Object[]> result = consommationRepository.findZoneTotal(zoneId, start, end);
        double totalKwh = 0, totalCost = 0, carbon = 0;

        if (!result.isEmpty() && result.get(0)[0] != null) {
            Object[] row = result.get(0);
            totalKwh  = row[0] != null ? ((Number) row[0]).doubleValue() : 0.0;
            totalCost = row[1] != null ? ((Number) row[1]).doubleValue() : 0.0;
            carbon    = row[2] != null ? ((Number) row[2]).doubleValue() : 0.0;
        } else {
            List<Consommation> entries = consommationRepository
                    .findZonePeriodEntries(zoneId, start, end);
            if (!entries.isEmpty()) {
                Consommation best = entries.stream()
                        .filter(c -> start.equals(c.getStartDate()) && end.equals(c.getEndDate()))
                        .findFirst().orElse(entries.get(0));
                totalKwh  = best.getTotalKwh()            != null ? best.getTotalKwh()            : 0.0;
                totalCost = best.getTotalCostEur()         != null ? best.getTotalCostEur()         : 0.0;
                carbon    = best.getCarbonFootprintKgCo2() != null ? best.getCarbonFootprintKgCo2() : 0.0;
            }
        }

        long days = ChronoUnit.DAYS.between(start, end) + 1;
        return ZoneTotalDTO.builder()
                .areaId(zoneId).areaName(areaName)
                .startDate(start).endDate(end)
                .totalKwh(totalKwh).totalCostEur(totalCost)
                .carbonFootprintKgCo2(carbon)
                .avgDailyKwh(days > 0 ? totalKwh / days : 0.0).build();
    }

    // ── Entrées journalières ──────────────────────────────────────

    private void saveDailyEntries(SiteFeignDTO site, Long zoneId,
                                   SfmResponseDTO.GlobalConsumptionDTO gc,
                                   LocalDate start, LocalDate end) {
        long totalDays = ChronoUnit.DAYS.between(start, end) + 1;
        if (totalDays <= 1) return;

        double kwhPerDay  = gc.getTotalKwh()            != null ? gc.getTotalKwh()             / totalDays : 0;
        double costPerDay = gc.getTotalCostEur()         != null ? gc.getTotalCostEur()          / totalDays : 0;
        double co2PerDay  = gc.getCarbonFootprintKgCo2() != null ? gc.getCarbonFootprintKgCo2() / totalDays : 0;

        start.datesUntil(end.plusDays(1)).forEach(day -> {
            boolean exists = consommationRepository
                .existsBySiteAndZoneIdAndStartDateAndEndDate(site.getId(), zoneId, day, day);
            if (!exists) {
                consommationRepository.save(Consommation.builder()
                    .siteId(site.getId())
                    .zoneId(zoneId)
                    .totalKwh(kwhPerDay).totalCostEur(costPerDay)
                    .costPerKwh(gc.getCostPerKwh())
                    .carbonFootprintKgCo2(co2PerDay).avgDailyKwh(kwhPerDay)
                    .dateConsommation(day)
                    .typePeriode(Consommation.TypePeriode.JOURNALIER)
                    .startDate(day).endDate(day).build());
            }
        });
    }

    // ── Agrégations Zone ──────────────────────────────────────────

    public List<AggregationDTO> getZoneDailyAggregation(Long areaId, LocalDate start, LocalDate end) {
        // Résoudre sfmAreaId → realAreaId (même logique que getZoneTotal)
        Long realAreaId;
        try {
            ZoneFeignDTO.ZoneResponse zone = zoneClient.getZoneBySfmAreaId(areaId);
            realAreaId = zone.getAreaId();
        } catch (Exception e) {
            realAreaId = areaId; // fallback
        }

        return consommationRepository.findZoneDailyAggregation(realAreaId, start, end).stream()
                .map(row -> AggregationDTO.builder()
                        .label(row[0].toString())
                        .totalKwh(((Number) row[1]).doubleValue())
                        .totalCostEur(row[2] != null ? ((Number) row[2]).doubleValue() : 0.0).build())
                .collect(Collectors.toList());
    }

    public List<AggregationDTO> getZoneMonthlyAggregation(Long areaId, int annee) {
        // Supprimer sfmAreaId — utiliser areaId directement
        String[] mois = {"Jan","Fév","Mar","Avr","Mai","Jun","Jul","Aoû","Sep","Oct","Nov","Déc"};
        return consommationRepository.findZoneMonthlyAggregation(areaId, annee).stream()
                .map(row -> AggregationDTO.builder()
                        .label(mois[((Number) row[0]).intValue() - 1])
                        .totalKwh(((Number) row[1]).doubleValue())
                        .totalCostEur(row[2] != null ? ((Number) row[2]).doubleValue() : 0.0)
                        .avgKwh(row[3]       != null ? ((Number) row[3]).doubleValue() : 0.0)
                        .carbonFootprint(row[4] != null ? ((Number) row[4]).doubleValue() : 0.0).build())
                .collect(Collectors.toList());
    }

    // ── Agrégations Site ──────────────────────────────────────────

    public List<AggregationDTO> getDailyAggregation(String siteName, LocalDate start, LocalDate end) {
    	SiteFeignDTO site = siteClient.findBySiteName(siteName);
    	if (site == null) throw new RuntimeException("Site non trouvé : " + siteName);
        return consommationRepository.findDailyAggregation(site.getId(), start, end).stream()
                .map(row -> AggregationDTO.builder()
                        .label(row[0].toString())
                        .totalKwh(((Number) row[1]).doubleValue())
                        .totalCostEur(row[2] != null ? ((Number) row[2]).doubleValue() : 0.0).build())
                .collect(Collectors.toList());
    }

    public List<AggregationDTO> getWeeklyAggregation(String siteName, int annee) {
    	SiteFeignDTO site = siteClient.findBySiteName(siteName);
    	if (site == null) throw new RuntimeException("Site non trouvé : " + siteName);
        return consommationRepository.findWeeklyAggregation(site.getId(), annee).stream()
                .map(row -> AggregationDTO.builder()
                        .label("Semaine " + row[0].toString())
                        .totalKwh(((Number) row[3]).doubleValue())
                        .totalCostEur(row[4] != null ? ((Number) row[4]).doubleValue() : 0.0).build())
                .collect(Collectors.toList());
    }

    public List<AggregationDTO> getMonthlyAggregation(String siteName, int annee) {
    	SiteFeignDTO site = siteClient.findBySiteName(siteName);
    	if (site == null) throw new RuntimeException("Site non trouvé : " + siteName);
        String[] mois = {"Jan","Fév","Mar","Avr","Mai","Jun","Jul","Aoû","Sep","Oct","Nov","Déc"};
        return consommationRepository.findMonthlyAggregation(site.getId(), annee).stream()
                .map(row -> AggregationDTO.builder()
                        .label(mois[((Number) row[0]).intValue() - 1])
                        .totalKwh(((Number) row[1]).doubleValue())
                        .totalCostEur(row[2] != null ? ((Number) row[2]).doubleValue() : 0.0)
                        .avgKwh(row[3]       != null ? ((Number) row[3]).doubleValue() : 0.0)
                        .carbonFootprint(row[4] != null ? ((Number) row[4]).doubleValue() : 0.0).build())
                .collect(Collectors.toList());
    }

    public List<AggregationDTO> getYearlyAggregation(String siteName) {
    	SiteFeignDTO site = siteClient.findBySiteName(siteName);
    	if (site == null) throw new RuntimeException("Site non trouvé : " + siteName);
        return consommationRepository.findYearlyAggregation(site.getId()).stream()
                .map(row -> AggregationDTO.builder()
                        .label(row[0].toString())
                        .totalKwh(((Number) row[1]).doubleValue())
                        .totalCostEur(row[2] != null ? ((Number) row[2]).doubleValue() : 0.0)
                        .avgKwh(row[3]       != null ? ((Number) row[3]).doubleValue() : 0.0)
                        .carbonFootprint(row[4] != null ? ((Number) row[4]).doubleValue() : 0.0).build())
                .collect(Collectors.toList());
    }

    // ── Historique ────────────────────────────────────────────────

    public List<EnergyReportHistory> getAllHistory() {
        return reportRepository.findAllByOrderByFetchedAtDesc();
    }

    public List<EnergyReportHistory> getHistory(String siteName) {
        return reportRepository.findBySiteNameOrderByFetchedAtDesc(siteName);
    }

    public EnergyReportHistory getLatestReport(String siteName) {
        return reportRepository.findTopBySiteNameOrderByFetchedAtDesc(siteName);
    }

    public List<EnergyReportHistory> getHistoryByPeriod(String siteName, Long startDate, Long endDate) {
        return reportRepository.findBySiteNameAndStartDateBetween(siteName, startDate, endDate);
    }

    // ── Zones (délégation) ────────────────────────────────────────

    public ZoneFeignDTO.ZoneResponse getZoneById(Long zoneId) {
        return zoneClient.getZoneById(zoneId);
    }

    public List<ZoneFeignDTO.ZoneResponse> getAllZones() {
        return zoneClient.getAllZones();
    }

    public List<ZoneFeignDTO.ZoneResponse> getZonesBySite(Long siteId) {
        return zoneClient.getZonesBySite(siteId);
    }

    public List<ZoneFeignDTO.ZoneResponse> getZonesBySiteName(String siteName) {
    	SiteFeignDTO site = siteClient.findBySiteName(siteName);
    	if (site == null) throw new RuntimeException("Site non trouvé : " + siteName);
        return zoneClient.getZonesBySite(site.getId());
    }

    public Long getSiteIdByName(String siteName) {
        SiteFeignDTO site = siteClient.findBySiteName(siteName);
        return site != null ? site.getId() : null;
    }

    public String getSiteNameByZoneId(Long zoneId) { 
        ZoneFeignDTO.ZoneResponse zone = zoneClient.getZoneById(zoneId);
        SiteFeignDTO site = siteClient.findById(zone.getSiteId());
        if (site == null) throw new RuntimeException("Site non trouvé pour zone: " + zoneId);
        return site.getSiteName();
    }

    public ZoneFeignDTO.ZoneResponse syncZone(Long zoneId, Long startDate, Long endDate) {
        ZoneFeignDTO.ZoneResponse zone = zoneClient.getZoneById(zoneId);
        fetchAndSaveReport("area/" + zone.getSfmAreaId(), startDate, endDate);
        return zoneClient.getZoneById(zoneId);
    }

    // ── Historique zone ───────────────────────────────────────────

 // ── Historique zone ───────────────────────────────────────────

    public List<Map<String, Object>> getZoneHistory(Long zoneIdFromToken) {
        // zoneIdFromToken = sfmAreaId (ex: 4) → résoudre vers area_id réel (ex: 80)
        Long realAreaId;
        try {
            ZoneFeignDTO.ZoneResponse zone = zoneClient.getZoneBySfmAreaId(zoneIdFromToken);
            realAreaId = zone.getAreaId();
            System.out.println(">>> getZoneHistory sfmId=" + zoneIdFromToken + " → realAreaId=" + realAreaId);
        } catch (Exception e) {
            System.out.println(">>> getZoneHistory sfmId=" + zoneIdFromToken + " non trouvé, utilisation directe");
            realAreaId = zoneIdFromToken;
        }

        return consommationRepository.findByZoneId(realAreaId).stream().map(c -> {
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("id",                   c.getId());
            m.put("dateConsommation",     c.getDateConsommation());
            m.put("totalKwh",             c.getTotalKwh());
            m.put("totalCostEur",         c.getTotalCostEur());
            m.put("costPerKwh",           c.getCostPerKwh());
            m.put("carbonFootprintKgCo2", c.getCarbonFootprintKgCo2());
            m.put("avgDailyKwh",          c.getAvgDailyKwh());
            m.put("typePeriode",          c.getTypePeriode());
            m.put("startDate",            c.getStartDate());
            m.put("endDate",              c.getEndDate());
            return m;
        }).collect(Collectors.toList());
    }

    // ── Anomalies ─────────────────────────────────────────────────

    public List<Map<String, String>> detectZoneAnomalies(Long zoneId, String areaName) {
        List<Map<String, String>> anomalies = new ArrayList<>();

        List<Consommation> latest = consommationRepository
            .findLatestJournalierByZone(zoneId, PageRequest.of(0, 1));
        if (latest.isEmpty()) return anomalies;

        Consommation last = latest.get(0);
        double lastKwh    = last.getTotalKwh()            != null ? last.getTotalKwh()            : 0;
        double lastAvgDay = last.getAvgDailyKwh()         != null ? last.getAvgDailyKwh()         : 0;
        double lastCo2    = last.getCarbonFootprintKgCo2()!= null ? last.getCarbonFootprintKgCo2(): 0;

        LocalDate since = last.getDateConsommation().minusDays(30);
        List<Consommation> history = consommationRepository.findZoneJournalierSince(zoneId, since);

        double avgKwh = history.stream()
            .filter(c -> !c.getId().equals(last.getId()))
            .mapToDouble(c -> c.getTotalKwh() != null ? c.getTotalKwh() : 0)
            .average().orElse(0);

        double avgCo2 = history.stream()
            .filter(c -> !c.getId().equals(last.getId()))
            .mapToDouble(c -> c.getCarbonFootprintKgCo2() != null ? c.getCarbonFootprintKgCo2() : 0)
            .average().orElse(0);

        if (avgKwh > 0 && lastKwh > avgKwh * 1.5) {
            double pct = Math.round((lastKwh / avgKwh - 1) * 1000) / 10.0;
            Map<String, String> a = new HashMap<>();
            a.put("type",        "OVERCONSUMPTION");
            a.put("severity",    "HIGH");
            a.put("zoneName",    areaName);
            a.put("date",        last.getDateConsommation().toString());
            a.put("description", String.format(
                "Consommation anormalement élevée : %.1f kWh le %s " +
                "(moyenne 30 j : %.1f kWh, soit +%.1f%%)",
                lastKwh, last.getDateConsommation(), avgKwh, pct));
            anomalies.add(a);
        }

        if (lastAvgDay > 50.0) {
            Map<String, String> a = new HashMap<>();
            a.put("type",        "DAILY_HIGH");
            a.put("severity",    lastAvgDay > 80.0 ? "HIGH" : "MEDIUM");
            a.put("zoneName",    areaName);
            a.put("date",        last.getDateConsommation().toString());
            a.put("description", String.format(
                "Consommation journalière élevée : %.1f kWh/jour (seuil : 50 kWh/jour)", lastAvgDay));
            anomalies.add(a);
        }

        boolean co2AboveThreshold = lastCo2 > 30.0;
        boolean co2SpikeVsHistory = avgCo2 > 0 && lastCo2 > avgCo2 * 1.5;
        if (co2AboveThreshold || co2SpikeVsHistory) {
            Map<String, String> a = new HashMap<>();
            a.put("type",        "CARBON");
            a.put("severity",    "MEDIUM");
            a.put("zoneName",    areaName);
            a.put("date",        last.getDateConsommation().toString());
            a.put("description", String.format(
                "Empreinte carbone élevée : %.2f kg CO₂ le %s " +
                "(seuil : 30 kg, moyenne 30 j : %.2f kg)",
                lastCo2, last.getDateConsommation(), avgCo2));
            anomalies.add(a);
        }

        return anomalies;
    }

    public List<Map<String, String>> detectAnomalies(String siteName) {
        List<Map<String, String>> all = new ArrayList<>();
        try {
        	SiteFeignDTO site = siteClient.findBySiteName(siteName);
        	if (site == null) return all;
            zoneClient.getZonesBySite(site.getId()).forEach(z ->
                all.addAll(detectZoneAnomalies(z.getAreaId(), z.getAreaName())));
        } catch (Exception e) {
            System.err.println("detectAnomalies error: " + e.getMessage());
        }
        return all;
    }

    public List<Map<String, String>> getAnomalies(String siteName) {
        return detectAnomalies(siteName);
    }
}