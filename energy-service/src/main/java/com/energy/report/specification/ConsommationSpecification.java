package com.energy.report.specification;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.energy.report.entities.Consommation;
import com.energy.report.entities.Consommation.TypePeriode;

public class ConsommationSpecification {

    public static Specification<Consommation> hasSiteId(Long siteId) {
        return (root, query, cb) -> {
            if (siteId == null) return cb.conjunction();
            return cb.equal(root.get("site").get("id"), siteId);
        };
    }

    public static Specification<Consommation> hasSiteName(String siteName) {
        return (root, query, cb) -> {
            if (siteName == null || siteName.isEmpty()) return cb.conjunction();
            return cb.equal(root.get("site").get("siteName"), siteName);
        };
    }
 // CORRECT — zoneId est maintenant un simple Long
    public static Specification<Consommation> hasZoneId(Long zoneId) {
        return (root, query, cb) -> {
            if (zoneId == null) return cb.conjunction();
            return cb.equal(root.get("zoneId"), zoneId); // ← direct
        };
    }

   
    public static Specification<Consommation> hasTypePeriode(TypePeriode typePeriode) {
        return (root, query, cb) -> {
            if (typePeriode == null) return cb.conjunction();
            return cb.equal(root.get("typePeriode"), typePeriode);
        };
    }

    public static Specification<Consommation> dateEntre(LocalDate start, LocalDate end) {
        return (root, query, cb) -> {
            if (start == null && end == null) return cb.conjunction();
            if (start == null) return cb.lessThanOrEqualTo(root.get("dateConsommation"), end);
            if (end == null) return cb.greaterThanOrEqualTo(root.get("dateConsommation"), start);
            return cb.between(root.get("dateConsommation"), start, end);
        };
    }

    public static Specification<Consommation> hasEquipment(String equipmentName) {
        return (root, query, cb) -> {
            if (equipmentName == null || equipmentName.isEmpty()) return cb.conjunction();
            return cb.like(cb.lower(root.get("equipmentName")),
                    "%" + equipmentName.toLowerCase() + "%");
        };
    }

    public static Specification<Consommation> kwhSuperieurA(Double minKwh) {
        return (root, query, cb) -> {
            if (minKwh == null) return cb.conjunction();
            return cb.greaterThanOrEqualTo(root.get("totalKwh"), minKwh);
        };
    }

    public static Specification<Consommation> kwhInferieurA(Double maxKwh) {
        return (root, query, cb) -> {
            if (maxKwh == null) return cb.conjunction();
            return cb.lessThanOrEqualTo(root.get("totalKwh"), maxKwh);
        };
    }

    public static Specification<Consommation> hasSource(String source) {
        return (root, query, cb) -> {
            if (source == null || source.isEmpty()) return cb.conjunction();
            return cb.equal(root.get("source"), source);
        };
    }

    // ← zoneId ajouté comme 3ème paramètre
    public static Specification<Consommation> filtresDynamiques(
            Long siteId,
            String siteName,
            Long zoneId,
            TypePeriode typePeriode,
            LocalDate start,
            LocalDate end,
            String equipmentName,
            Double minKwh,
            Double maxKwh,
            String source) {

        return Specification
                .where(hasSiteId(siteId))
                .and(hasSiteName(siteName))
                .and(hasZoneId(zoneId))
                .and(hasTypePeriode(typePeriode))
                .and(dateEntre(start, end))
                .and(hasEquipment(equipmentName))
                .and(kwhSuperieurA(minKwh))
                .and(kwhInferieurA(maxKwh))
                .and(hasSource(source));
    }
}