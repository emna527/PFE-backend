package com.energy.report.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.energy.report.service.MlService;

@RestController
@RequestMapping("/api/ml")
@CrossOrigin("*")
public class MlController {

    @Autowired
    private MlService mlService;

    @GetMapping("/predict")
    public String predict(@RequestParam(defaultValue = "7") int days) {
        return mlService.getPredictions(days);
    }

    @GetMapping("/anomalies")
    public String anomalies(@RequestParam(required = false) Integer zoneId,
                            @RequestParam(defaultValue = "90") int days) {
        return mlService.getAnomalies(zoneId, days);
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String siteName,
                            @RequestParam(required = false) Integer zoneId) {
        if (zoneId != null) return mlService.getZoneDashboard(zoneId);
        return mlService.getDashboard(siteName);
    }

    @PostMapping("/train")
    public String train(@RequestParam(required = false) Integer zoneId,
                        @RequestParam(defaultValue = "90") int days) {
        return mlService.trainModel(zoneId, days);
    }

    @GetMapping("/alerts")
    public String alerts(@RequestParam(required = false) String siteName,
                         @RequestParam(required = false) Integer zoneId) {
        if (zoneId != null) return mlService.getZoneAlerts(zoneId);
        return mlService.getAlerts(siteName);
    }

    @GetMapping("/recommendations")
    public String recommendations(@RequestParam(required = false) Integer zoneId,
                                  @RequestParam(defaultValue = "30") int days) {
        return mlService.getRecommendations(zoneId, days);
    }

    @GetMapping("/zone/anomalies")
    public String zoneAnomalies(@RequestParam Integer zoneId,
                                @RequestParam(defaultValue = "90") int days) {
        return mlService.getAnomalies(zoneId, days);
    }

    @GetMapping("/zone/recommendations")
    public String zoneRecommendations(@RequestParam Integer zoneId,
                                      @RequestParam(defaultValue = "30") int days) {
        return mlService.getRecommendations(zoneId, days);
    }
}