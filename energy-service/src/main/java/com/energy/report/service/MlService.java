package com.energy.report.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;

@Service
public class MlService {

    @Autowired
    private RestTemplate restTemplate;

    private final String ML_BASE_URL = "http://localhost:8085/ml";

    public String getPredictions(int days) {
        return restTemplate.getForObject(ML_BASE_URL + "/predict?days=" + days, String.class);
    }

    public String getAnomalies(Integer zoneId, int days) {
        String url = ML_BASE_URL + "/anomalies?days=" + days
                   + (zoneId != null ? "&zone_id=" + zoneId : "");
        return restTemplate.getForObject(url, String.class);
    }

    public String getDashboard(String siteName) {
        try {
            String url = ML_BASE_URL + "/dashboard"
                       + (siteName != null ? "?site_name=" + URLEncoder.encode(siteName, StandardCharsets.UTF_8) : "");
            return restTemplate.getForObject(url, String.class);
        } catch (Exception e) {
            return "{}";
        }
    }

    public String trainModel(Integer zoneId, int days) {
        String url = ML_BASE_URL + "/train?days=" + days
                   + (zoneId != null ? "&zone_id=" + zoneId : "");
        return restTemplate.postForObject(url, null, String.class);
    }

    public String getAlerts(String siteName) {
        try {
            String url = ML_BASE_URL + "/alerts"
                       + (siteName != null ? "?site_name=" + URLEncoder.encode(siteName, StandardCharsets.UTF_8) : "");
            return restTemplate.getForObject(url, String.class);
        } catch (Exception e) {
            return "{}";
        }
    }

    public String getRecommendations(Integer zoneId, int days) {
        String url = ML_BASE_URL + "/recommendations?days=" + days
                   + (zoneId != null ? "&zone_id=" + zoneId : "");
        return restTemplate.getForObject(url, String.class);
    }
    
    public String getZoneDashboard(Integer zoneId) {
        try {
            return restTemplate.getForObject(
                ML_BASE_URL + "/dashboard?zone_id=" + zoneId, String.class);
        } catch (Exception e) { return "{}"; }
    }

    public String getZoneAlerts(Integer zoneId) {
        try {
            return restTemplate.getForObject(
                ML_BASE_URL + "/alerts?zone_id=" + zoneId, String.class);
        } catch (Exception e) { return "{}"; }
    }
}