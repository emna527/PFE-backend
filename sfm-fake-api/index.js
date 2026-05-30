const express = require("express");
const app = express();

app.use(express.json());

const BASE = "/sfmconnect/api/v1/ai-agent/energy-report";

// ── Données des sites ──────────────────────────────────────────
const SITES = {
  "sfm france": {
    siteId:   2,
    siteName: "SFM FRANCE",
    address:  "12 Rue de la Paix, Paris",
    type:     "Bureaux",
    surface:  1200,
    totalDevices: 48,
    nbrEmployees: 120,
    areas: [10, 11, 12, 13]
  },
  "sfm africa": {
    siteId:   3,
    siteName: "SFM AFRICA",
    address:  "45 Avenue Habib Bourguiba, Tunis",
    type:     "Industriel",
    surface:  2400,
    totalDevices: 96,
    nbrEmployees: 250,
    areas: [20, 21, 22, 23, 24]
  }
};

const AREA_NAMES = {
  10: "Zone Administrative",
  11: "Salle Serveurs",
  12: "Espace Commun",
  13: "Atelier Technique",
  20: "Zone de Production",
  21: "Zone Administrative",
  22: "Entrepôt & Logistique",
  23: "Centrale Énergie",
  24: "Atelier Maintenance"
};

// Équipements par zone — même structure que SFM TUNISIE
const EQUIPMENT_TEMPLATES = {
  10: [
    { name: "Climatisation",     designation: "Climatisation",      serial: "0001.0010.0010", puissanceW: 3500 },
    { name: "Éclairage LED",     designation: "Éclairage",          serial: "0002.0010.0020", puissanceW: 800  },
    { name: "PC Bureautique",    designation: "Informatique",       serial: "0003.0010.0030", puissanceW: 450  },
  ],
  11: [
    { name: "Serveur Rack 1",    designation: "Serveur",            serial: "0001.0011.0010", puissanceW: 5000 },
    { name: "Serveur Rack 2",    designation: "Serveur",            serial: "0002.0011.0020", puissanceW: 5000 },
    { name: "Climatisation",     designation: "Climatisation",      serial: "0003.0011.0030", puissanceW: 7000 },
    { name: "UPS",               designation: "Alimentation",       serial: "0004.0011.0040", puissanceW: 2000 },
  ],
  12: [
    { name: "Éclairage LED",     designation: "Éclairage",          serial: "0001.0012.0010", puissanceW: 1200 },
    { name: "Climatisation",     designation: "Climatisation",      serial: "0002.0012.0020", puissanceW: 2500 },
    { name: "Cafetière Pro",     designation: "Électroménager",     serial: "0003.0012.0030", puissanceW: 1800 },
  ],
  13: [
    { name: "Tour CNC",          designation: "Machine-outil",      serial: "0001.0013.0010", puissanceW: 12000 },
    { name: "Compresseur Air",   designation: "Compresseur",        serial: "0002.0013.0020", puissanceW: 7500  },
    { name: "Éclairage Atelier", designation: "Éclairage",          serial: "0003.0013.0030", puissanceW: 2000  },
    { name: "Climatisation",     designation: "Climatisation",      serial: "0004.0013.0040", puissanceW: 4000  },
  ],
  20: [
    { name: "Climatisation",     designation: "Climatisation",      serial: "0001.0020.0010", puissanceW: 8000  },
    { name: "Convoyeur",         designation: "Manutention",        serial: "0002.0020.0020", puissanceW: 15000 },
    { name: "Compresseur",       designation: "Compresseur Air",    serial: "0003.0020.0030", puissanceW: 11000 },
    { name: "Éclairage Usine",   designation: "Éclairage",          serial: "0004.0020.0040", puissanceW: 3500  },
    { name: "Robot Assemblage",  designation: "Robot industriel",   serial: "0005.0020.0050", puissanceW: 20000 },
  ],
  21: [
    { name: "Climatisation",     designation: "Climatisation",      serial: "0001.0021.0010", puissanceW: 3500 },
    { name: "Éclairage LED",     designation: "Éclairage",          serial: "0002.0021.0020", puissanceW: 900  },
    { name: "PC Bureautique",    designation: "Informatique",       serial: "0003.0021.0030", puissanceW: 500  },
  ],
  22: [
    { name: "Chariot Élévateur", designation: "Manutention",        serial: "0001.0022.0010", puissanceW: 18000 },
    { name: "Éclairage Entrepôt",designation: "Éclairage",          serial: "0002.0022.0020", puissanceW: 4000  },
    { name: "Climatisation",     designation: "Climatisation",      serial: "0003.0022.0030", puissanceW: 6000  },
  ],
  23: [
    { name: "Groupe Électrogène",designation: "Générateur",         serial: "0001.0023.0010", puissanceW: 50000 },
    { name: "Transformateur",    designation: "Électrique",         serial: "0002.0023.0020", puissanceW: 30000 },
    { name: "Tableau Élec.",     designation: "Distribution",       serial: "0003.0023.0030", puissanceW: 5000  },
  ],
  24: [
    { name: "Tour CNC",          designation: "Machine-outil",      serial: "0001.0024.0010", puissanceW: 12000 },
    { name: "Compresseur Air",   designation: "Compresseur",        serial: "0002.0024.0020", puissanceW: 8000  },
    { name: "Poste Soudure",     designation: "Soudage",            serial: "0003.0024.0030", puissanceW: 6000  },
    { name: "Éclairage Atelier", designation: "Éclairage",          serial: "0004.0024.0040", puissanceW: 2000  },
  ]
};

// ── Helpers ────────────────────────────────────────────────────
function parseMs(val) {
  return isNaN(Number(val)) ? new Date(val).getTime() : Number(val);
}

function getDays(startMs, endMs) {
  return Math.max(1, Math.round((endMs - startMs) / 86400000));
}

function seed(areaId, startMs) {
  return (areaId * 137 + Math.floor(startMs / 86400000)) % 1000;
}

function generateDailyData(startMs, endMs, baseKwh) {
  const days = getDays(startMs, endMs);
  const result = [];
  for (let i = 0; i < days; i++) {
    const d    = new Date(startMs + i * 86400000);
    const dow  = d.getDay();
    const isWE = dow === 0 || dow === 6;
    const rand = 0.85 + ((seed(i, startMs + i) % 30) / 100);
    result.push({
      date:  d.toISOString().split("T")[0],
      label: d.toISOString().split("T")[0],
      totalKwh:    Math.round(baseKwh * (isWE ? 0.4 : 1) * rand * 10) / 10,
      totalCostEur: Math.round(baseKwh * 0.18 * (isWE ? 0.4 : 1) * rand * 100) / 100
    });
  }
  return result;
}

// ── GET site report ────────────────────────────────────────────
app.get(`${BASE}/:siteName`, (req, res) => {
  const key = decodeURIComponent(req.params.siteName).trim().toLowerCase();
  const { startDate, endDate } = req.query;

  if (!startDate || !endDate)
    return res.status(400).json({ status: "error", message: "startDate and endDate required" });

  const site = SITES[key];
  if (!site)
    return res.status(404).json({ status: "error", message: `Site '${key}' not found` });

  const startMs = parseMs(startDate);
  const endMs   = parseMs(endDate);
  const days    = getDays(startMs, endMs);

  const s = seed(site.siteId, startMs);
  const totalKwh  = Math.round(site.areas.reduce((acc, aId) => {
    const base = 50 + (aId * 137 % 400);
    return acc + base * days * (0.8 + (seed(aId, startMs) % 40) / 100);
  }, 0) * 10) / 10;
  const costEur   = Math.round(totalKwh * 0.18 * 100) / 100;
  const co2       = Math.round(totalKwh * 0.233 * 100) / 100;
  const avgDaily  = Math.round((totalKwh / days) * 100) / 100;

  const startDateStr = new Date(startMs).toISOString().split("T")[0];
  const endDateStr   = new Date(endMs).toISOString().split("T")[0];

  // Tendance vs mois précédent
  const prevStartMs = startMs - 30 * 86400000;
  const prevTotalKwh = Math.round(site.areas.reduce((acc, aId) => {
    const base = 50 + (aId * 137 % 400);
    return acc + base * days * (0.8 + (seed(aId, prevStartMs) % 40) / 100);
  }, 0) * 10) / 10;
  const changePct = Math.round(((totalKwh - prevTotalKwh) / prevTotalKwh) * 1000) / 10;

  res.json({
    status: "success",
    siteInfo: {
      siteId:       site.siteId,
      siteName:     site.siteName,
      address:      site.address,
      type:         site.type,
      surface:      site.surface,
      totalDevices: site.totalDevices,
      nbrEmployees: site.nbrEmployees
    },
    period: {
      startDate:    startDateStr,
      endDate:      endDateStr,
      durationDays: days
    },
    globalConsumption: {
      totalKwh,
      totalCostEur:         costEur,
      costPerKwh:           0.18,
      carbonFootprintKgCo2: co2,
      avgDailyKwh:          avgDaily
    },
    trendsComparison: {
      vsLastMonth: {
        consumptionChange: (changePct >= 0 ? "+" : "") + changePct + "%",
        previousKwh:       prevTotalKwh
      }
    },
    areas: site.areas.map(aId => ({
      id:   aId,
      name: AREA_NAMES[aId] || `Zone ${aId}`
    })),
    alertsAndAnomalies: s % 3 === 0 ? [{
      equipment:      `Équipement ${site.areas[0]}-A`,
      severity:       "HAUTE",
      description:    "Consommation anormalement élevée — +47% vs moyenne des 30 derniers jours.",
      recommendation: "Vérifier le thermostat et les cycles de fonctionnement.",
      date:           endDateStr
    }] : []
  });
});

// ── GET area report ────────────────────────────────────────────
app.get(`${BASE}/area/:areaId`, (req, res) => {
  const areaId = parseInt(req.params.areaId);
  const { startDate, endDate } = req.query;

  if (!startDate || !endDate)
    return res.status(400).json({ status: "error", message: "startDate and endDate required" });

  const startMs = parseMs(startDate);
  const endMs   = parseMs(endDate);
  const days    = getDays(startMs, endMs);

  const isFrance = areaId >= 10 && areaId <= 19;
  const isAfrica = areaId >= 20 && areaId <= 29;
  if (!isFrance && !isAfrica)
    return res.status(404).json({ status: "error", message: `Area ${areaId} not found` });

  const siteId   = isFrance ? 2 : 3;
  const siteName = isFrance ? "SFM FRANCE" : "SFM AFRICA";

  const s        = seed(areaId, startMs);
  const base     = 50 + (areaId * 137 % 400);
  const totalKwh = Math.round(base * days * (0.8 + (s % 40) / 100) * 10) / 10;
  const costEur  = Math.round(totalKwh * 0.18 * 100) / 100;
  const co2      = Math.round(totalKwh * 0.233 * 100) / 100;
  const avgDaily = Math.round((totalKwh / days) * 100) / 100;

  const startDateStr = new Date(startMs).toISOString().split("T")[0];
  const endDateStr   = new Date(endMs).toISOString().split("T")[0];

  const templates = EQUIPMENT_TEMPLATES[areaId] || [
    { name: "Équipement A", designation: "Général", serial: `0001.${String(areaId).padStart(4,'0')}.0010`, puissanceW: 1000 },
    { name: "Équipement B", designation: "Général", serial: `0002.${String(areaId).padStart(4,'0')}.0020`, puissanceW: 800  },
    { name: "Équipement C", designation: "Général", serial: `0003.${String(areaId).padStart(4,'0')}.0030`, puissanceW: 600  },
  ];

  // Répartition de la conso entre équipements
  const pcts = templates.length === 1 ? [1]
    : templates.length === 2 ? [0.6, 0.4]
    : templates.length === 3 ? [0.40, 0.35, 0.25]
    : templates.length === 4 ? [0.35, 0.30, 0.20, 0.15]
    : [0.30, 0.25, 0.20, 0.15, 0.10];

  const equipmentConsumptions = templates.map((eq, i) => {
    const pct = pcts[i] || 0.10;
    return {
      equipmentName:  eq.name,
      designation:    eq.designation,
      serialNumber:   eq.serial,
      puissanceW:     eq.puissanceW,
      consumptionKwh: Math.round(totalKwh * pct * 10) / 10,
      percentage:     Math.round(pct * 1000) / 10,
      costEur:        Math.round(costEur * pct * 100) / 100,
      status:         (i === 0 && s % 3 === 0) ? "WARNING" : "operational"
    };
  });

  // Anomalies
  const anomalies = [];
  if (s % 3 === 0) anomalies.push({
    equipment:      templates[0].name,
    severity:       s % 5 === 0 ? "CRITIQUE" : "HAUTE",
    description:    "Consommation anormalement élevée — +47% vs moyenne des 30 derniers jours.",
    recommendation: "Vérifier le thermostat et les cycles de fonctionnement.",
    date:           endDateStr
  });
  if (s % 7 === 0) anomalies.push({
    equipment:      templates[Math.min(1, templates.length - 1)].name,
    severity:       "MOYENNE",
    description:    "Pic de consommation entre 02h00 et 04h00 — charge inattendue hors heures ouvrées.",
    recommendation: "Vérifier les planifications automatiques.",
    date:           endDateStr
  });

  res.json({
    status: "success",
    areaInfo: {
      areaId,
      areaName:      AREA_NAMES[areaId] || `Zone ${areaId}`,
      siteId,
      siteName,
      nbrEquipments: templates.length,
      nbrPeople:     10 + (areaId % 50),
      totalDevices:  8  + (areaId % 30),
      surface:       100 + (areaId % 500)
    },
    period: {
      startDate:    startDateStr,
      endDate:      endDateStr,
      durationDays: days
    },
    globalConsumption: {
      totalKwh,
      totalCostEur:         costEur,
      costPerKwh:           0.18,
      carbonFootprintKgCo2: co2,
      avgDailyKwh:          avgDaily
    },
    equipmentConsumptions,
    alertsAndAnomalies: anomalies
  });
});

// ── GET daily aggregation par site ────────────────────────────
app.get(`${BASE}/daily/:siteName`, (req, res) => {
  const key = decodeURIComponent(req.params.siteName).trim().toLowerCase();
  const { start, end } = req.query;
  const site = SITES[key];
  if (!site) return res.status(404).json({ status: "error", message: "Site not found" });

  const startMs  = parseMs(start || Date.now() - 7 * 86400000);
  const endMs    = parseMs(end   || Date.now());
  const baseKwh  = site.areas.reduce((acc, aId) => acc + 50 + (aId * 137 % 400), 0) / site.areas.length;

  res.json(generateDailyData(startMs, endMs, baseKwh));
});

// ── Health check ───────────────────────────────────────────────
app.get("/health", (_req, res) => res.json({ status: "ok", sites: Object.keys(SITES) }));

const PORT = process.env.PORT || 9090;
app.listen(PORT, () => {
  console.log(`\n🟢  SFM Fake API running on port ${PORT}`);
  console.log(`    Sites  : SFM FRANCE (areas 10-13), SFM AFRICA (areas 20-24)`);
  console.log(`    Base   : ${BASE}\n`);
});