package com.energy.report.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.energy.report.DTO.SiteFeignDTO;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SiteClient {

    private final RestTemplate restTemplate;

    @Value("${site.service.url}")
    private String siteServiceUrl;

    private HttpEntity<Void> internalHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-Service", "energy-service");
        return new HttpEntity<>(headers);
    }

    public SiteFeignDTO findBySiteName(String siteName) {
        try {
            ResponseEntity<List<SiteFeignDTO>> response = restTemplate.exchange(
                siteServiceUrl + "/sites/all",
                HttpMethod.GET,
                internalHeaders(),
                new ParameterizedTypeReference<List<SiteFeignDTO>>() {}
            );
            if (response.getBody() == null) return null;
            return response.getBody().stream()
                .filter(s -> s.getSiteName().equalsIgnoreCase(siteName.trim()))
                .findFirst().orElse(null);
        } catch (Exception e) {
            System.err.println("SiteClient.findBySiteName error: " + e.getMessage());
            return null;
        }
    }

    public SiteFeignDTO findById(Long id) {
        try {
            return restTemplate.getForObject(
                siteServiceUrl + "/sites/" + id,
                SiteFeignDTO.class);
        } catch (Exception e) {
            System.err.println("SiteClient.findById error: " + e.getMessage());
            return null;
        }
    }

    // ← appelé dans EnergyService.fetchAndSaveReport
    public SiteFeignDTO findOrCreate(String siteName, String address,
                                      String type, Double surface,
                                      Integer totalDevices) {
        try {
            SiteFeignDTO existing = findBySiteName(siteName);
            if (existing != null) return existing;

            java.util.Map<String, Object> req = new java.util.HashMap<>();
            req.put("siteName",     siteName);
            req.put("address",      address  != null ? address      : "");
            req.put("type",         type     != null ? type         : "Bureau");
            req.put("surface",      surface  != null ? surface      : 0.0);
            req.put("totalDevices", totalDevices != null ? totalDevices : 0);

            return restTemplate.postForObject(
                siteServiceUrl + "/sites/create",
                req, SiteFeignDTO.class);
        } catch (Exception e) {
            System.err.println("SiteClient.findOrCreate error: " + e.getMessage());
            return null;
        }
    }

    public List<SiteFeignDTO> getAllSites() {
        try {
            ResponseEntity<List<SiteFeignDTO>> response = restTemplate.exchange(
                siteServiceUrl + "/sites/all",
                HttpMethod.GET,
                internalHeaders(),
                new ParameterizedTypeReference<List<SiteFeignDTO>>() {}
            );
            return response.getBody();
        } catch (Exception e) {
            System.err.println("SiteClient.getAllSites error: " + e.getMessage());
            return List.of();
        }
    }

    // ← appelé dans SiteManagementService de energy-service
    public Long getSiteIdByName(String siteName) {
        SiteFeignDTO site = findBySiteName(siteName);
        return site != null ? site.getId() : null;
    }
}