/**
 * Fake data generator for SFM AFRICA
 */

function generateEquipmentConsumptions() {
  return [
    {
      equipmentName: "Groupe Électrogène Principal",
      designation: "GEN-AFRICA-001",
      serialNumber: "AF-GEN-2020-0017",
      consumptionKwh: 5840.0,
      percentage: 34.1,
      costEur: 934.4,
      status: "WARNING"
    },
    {
      equipmentName: "Climatisation Split (x8)",
      designation: "CVC-AFRICA-002",
      serialNumber: "AF-CVC-2021-0055",
      consumptionKwh: 4210.5,
      percentage: 24.6,
      costEur: 673.68,
      status: "NORMAL"
    },
    {
      equipmentName: "Panneaux Solaires (Appoint)",
      designation: "SOL-AFRICA-003",
      serialNumber: "AF-SOL-2022-0003",
      consumptionKwh: -980.0, // production solaire (négative = injection réseau)
      percentage: -5.7,
      costEur: -156.8,
      status: "NORMAL"
    },
    {
      equipmentName: "Éclairage Général",
      designation: "ECL-AFRICA-004",
      serialNumber: "AF-ECL-2021-0088",
      consumptionKwh: 2100.0,
      percentage: 12.3,
      costEur: 336.0,
      status: "NORMAL"
    },
    {
      equipmentName: "Pompes à Eau Industrielles",
      designation: "PUMP-AFRICA-005",
      serialNumber: "AF-PMP-2019-0044",
      consumptionKwh: 1890.0,
      percentage: 11.0,
      costEur: 302.4,
      status: "CRITICAL"
    },
    {
      equipmentName: "Poste de Soudure & Atelier",
      designation: "ATEL-AFRICA-006",
      serialNumber: "AF-ATL-2020-0062",
      consumptionKwh: 3060.0,
      percentage: 17.9,
      costEur: 489.6,
      status: "NORMAL"
    },
    {
      equipmentName: "Système UPS / Onduleurs",
      designation: "UPS-AFRICA-007",
      serialNumber: "AF-UPS-2022-0011",
      consumptionKwh: 1010.0,
      percentage: 5.9,
      costEur: 161.6,
      status: "NORMAL"
    }
  ];
}

function generateAlertsAndAnomalies() {
  return [
    {
      type: "ANOMALIE",
      severity: "CRITIQUE",
      date: "2025-05-02T06:15:00Z",
      equipment: "Pompes à Eau Industrielles",
      description: "Surchauffe critique détectée sur PUMP-AFRICA-005 — température moteur à 94°C (seuil max : 80°C). Risque d'incendie.",
      recommendation: "Arrêt immédiat de la pompe. Vérification du refroidissement et du niveau d'huile. Ne pas redémarrer avant inspection technique."
    },
    {
      type: "ALERTE",
      severity: "HAUTE",
      date: "2025-05-04T18:00:00Z",
      equipment: "Groupe Électrogène Principal",
      description: "Consommation de carburant +31% — rendement dégradé. Possible encrassement des injecteurs ou qualité carburant insuffisante.",
      recommendation: "Vidange et nettoyage des injecteurs. Vérifier la qualité du diesel approvisionnement local. Maintenance planifiée urgente."
    },
    {
      type: "ANOMALIE",
      severity: "HAUTE",
      date: "2025-05-06T11:30:00Z",
      equipment: "Climatisation Split (x8)",
      description: "Unité #4 (salle de réunion B) détectée en court-cycle — démarrage/arrêt toutes les 3 minutes. Fuite de gaz frigorigène probable.",
      recommendation: "Arrêt de l'unité #4 et mise en quarantaine. Contrôle de la charge en réfrigérant par un technicien agréé."
    },
    {
      type: "ALERTE",
      severity: "MOYENNE",
      date: "2025-05-08T09:00:00Z",
      equipment: "Panneaux Solaires (Appoint)",
      description: "Production solaire réduite de 22% ce mois-ci — encrassement des panneaux probable lié aux tempêtes de sable.",
      recommendation: "Nettoyage préventif des panneaux photovoltaïques. Vérifier également les connexions des onduleurs solaires."
    },
    {
      type: "ANOMALIE",
      severity: "BASSE",
      date: "2025-05-11T14:00:00Z",
      equipment: "Système UPS / Onduleurs",
      description: "Batterie UPS-AFRICA-007 en dessous de 70% de capacité nominale — vieillissement prématuré possible (3 ans sur 5 de durée de vie).",
      recommendation: "Test de capacité batterie recommandé. Envisager le remplacement si la capacité tombe sous 60%."
    },
    {
      type: "ALERTE",
      severity: "HAUTE",
      date: "2025-05-13T07:45:00Z",
      equipment: "Poste de Soudure & Atelier",
      description: "Consommation nocturne anormale détectée entre 22h et 5h (équipements théoriquement éteints) — +850 kWh non justifiés.",
      recommendation: "Audit de sécurité accès atelier. Vérifier les disjoncteurs différentiels. Possible équipement laissé en fonctionnement."
    }
  ];
}

function generateSiteData(startDate, endDate) {
  const start = new Date(parseInt(startDate));
  const end = new Date(parseInt(endDate));
  const durationDays = Math.max(1, Math.round((end - start) / (1000 * 60 * 60 * 24)));

  const totalKwh = +(17130.5 * (durationDays / 30)).toFixed(2);
  const costPerKwh = 0.16;
  const totalCostEur = +(totalKwh * costPerKwh).toFixed(2);
  const carbonFootprint = +(totalKwh * 0.59).toFixed(2); // Afrique: mix énergie thermique / diesel
  const avgDailyKwh = +(totalKwh / durationDays).toFixed(2);

  return {
    status: "success",
    timestamp: new Date().toISOString(),
    reportId: `RPT-AF-${Date.now()}`,
    siteInfo: {
      siteId: 3,
      siteName: "SFM AFRICA",
      address: "Zone Industrielle Km 8, Route de Rufisque, Dakar, Sénégal",
      type: "INDUSTRIEL",
      surface: 5800.0,
      totalDevices: 97,
      nbrEmployees: 145
    },
    period: {
      startDate: start.toISOString().split("T")[0],
      endDate: end.toISOString().split("T")[0],
      durationDays
    },
    globalConsumption: {
      totalKwh,
      totalCostEur,
      costPerKwh,
      carbonFootprintKgCo2: carbonFootprint,
      avgDailyKwh
    },
    equipmentConsumptions: generateEquipmentConsumptions(),
    trendsComparison: {
      vsLastMonth: {
        consumptionChange: "+11.4%",
        costChange: "+11.4%"
      },
      vsLastYear: {
        consumptionChange: "+3.2%",
        costChange: "+5.8%"
      }
    },
    alertsAndAnomalies: generateAlertsAndAnomalies(),
    areas: [
      { id: 20, name: "Zone de Production" },
      { id: 21, name: "Zone Administrative" },
      { id: 22, name: "Entrepôt & Logistique" },
      { id: 23, name: "Centrale Énergie" },
      { id: 24, name: "Atelier Maintenance" }
    ]
  };
}

module.exports = { generateSiteData };
