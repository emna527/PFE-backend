/**
 * Fake data generator for SFM FRANCE
 */

function generateEquipmentConsumptions() {
  return [
    {
      equipmentName: "Climatisation Centrale",
      designation: "CVC-FRANCE-001",
      serialNumber: "FR-CVC-2021-0048",
      consumptionKwh: 4120.5,
      percentage: 28.4,
      costEur: 742.89,
      status: "NORMAL"
    },
    {
      equipmentName: "Éclairage LED Bureaux",
      designation: "ECL-FRANCE-002",
      serialNumber: "FR-ECL-2022-0112",
      consumptionKwh: 2350.0,
      percentage: 16.2,
      costEur: 423.0,
      status: "NORMAL"
    },
    {
      equipmentName: "Serveurs Salle Informatique",
      designation: "SRV-FRANCE-003",
      serialNumber: "FR-SRV-2020-0076",
      consumptionKwh: 3850.75,
      percentage: 26.5,
      costEur: 693.14,
      status: "WARNING"
    },
    {
      equipmentName: "Ascenseurs (x3)",
      designation: "ASC-FRANCE-004",
      serialNumber: "FR-ASC-2019-0033",
      consumptionKwh: 980.0,
      percentage: 6.7,
      costEur: 176.4,
      status: "NORMAL"
    },
    {
      equipmentName: "Compresseurs d'Air",
      designation: "COMP-FRANCE-005",
      serialNumber: "FR-COMP-2021-0025",
      consumptionKwh: 1560.3,
      percentage: 10.7,
      costEur: 280.85,
      status: "NORMAL"
    },
    {
      equipmentName: "Chaufferie Gaz",
      designation: "CHAUF-FRANCE-006",
      serialNumber: "FR-CHF-2018-0009",
      consumptionKwh: 1650.0,
      percentage: 11.5,
      costEur: 297.0,
      status: "CRITICAL"
    }
  ];
}

function generateAlertsAndAnomalies() {
  return [
    {
      type: "ANOMALIE",
      severity: "CRITIQUE",
      date: "2025-05-01T08:32:00Z",
      equipment: "Chaufferie Gaz",
      description: "Consommation anormalement élevée détectée — +47% vs la moyenne des 30 derniers jours. Possible fuite ou défaillance du brûleur.",
      recommendation: "Inspection immédiate par un technicien certifié. Vérifier le circuit de combustion et les capteurs de débit."
    },
    {
      type: "ALERTE",
      severity: "HAUTE",
      date: "2025-05-03T14:15:00Z",
      equipment: "Serveurs Salle Informatique",
      description: "Pic de consommation anormal entre 02h00 et 04h00 — charge inattendue en dehors des heures ouvrées (+38%).",
      recommendation: "Auditer les tâches planifiées et vérifier la politique de mise en veille des serveurs. Contacter l'équipe DSI."
    },
    {
      type: "ALERTE",
      severity: "MOYENNE",
      date: "2025-05-07T10:00:00Z",
      equipment: "Climatisation Centrale",
      description: "Dégradation progressive des performances — COP réduit de 12% depuis 15 jours. Filtres potentiellement encrassés.",
      recommendation: "Planifier une maintenance préventive. Nettoyage des filtres et vérification du fluide frigorigène."
    },
    {
      type: "ANOMALIE",
      severity: "BASSE",
      date: "2025-05-10T09:45:00Z",
      equipment: "Éclairage LED Bureaux",
      description: "Détecteurs de présence défaillants en zone C — éclairage allumé en continu le week-end.",
      recommendation: "Remplacement des capteurs de présence défectueux dans la zone C (3e étage). Intervention planifiable."
    },
    {
      type: "ALERTE",
      severity: "HAUTE",
      date: "2025-05-12T16:30:00Z",
      equipment: "Compresseurs d'Air",
      description: "Vibrations excessives détectées sur COMP-FRANCE-005. Indicateur de défaillance mécanique imminente.",
      recommendation: "Arrêt préventif recommandé. Vérification des roulements et courroies de transmission."
    }
  ];
}

function generateSiteData(startDate, endDate) {
  const start = new Date(parseInt(startDate));
  const end = new Date(parseInt(endDate));
  const durationDays = Math.max(1, Math.round((end - start) / (1000 * 60 * 60 * 24)));

  const totalKwh = +(14511.55 * (durationDays / 30)).toFixed(2);
  const costPerKwh = 0.18;
  const totalCostEur = +(totalKwh * costPerKwh).toFixed(2);
  const carbonFootprint = +(totalKwh * 0.0511).toFixed(2); // France: faible grâce au nucléaire
  const avgDailyKwh = +(totalKwh / durationDays).toFixed(2);

  return {
    status: "success",
    timestamp: new Date().toISOString(),
    reportId: `RPT-FR-${Date.now()}`,
    siteInfo: {
      siteId: 2,
      siteName: "SFM FRANCE",
      address: "12 Rue de la Paix, 75001 Paris, France",
      type: "BUREAU",
      surface: 3200.0,
      totalDevices: 148,
      nbrEmployees: 210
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
        consumptionChange: "+5.2%",
        costChange: "+5.2%"
      },
      vsLastYear: {
        consumptionChange: "-8.7%",
        costChange: "-6.3%"
      }
    },
    alertsAndAnomalies: generateAlertsAndAnomalies(),
    areas: [
      { id: 10, name: "Zone Administrative" },
      { id: 11, name: "Salle Serveurs" },
      { id: 12, name: "Espace Commun" },
      { id: 13, name: "Atelier Technique" }
    ]
  };
}

module.exports = { generateSiteData };
