# SFM Fake API

Serveur API factice (mock) qui émule l'API externe SFM Technologies pour les sites **SFM FRANCE** et **SFM AFRICA**.

Il reproduit exactement la structure de `SfmResponseDTO` attendue par le service `EnergyService.java`.

---

## 🚀 Démarrage

```bash
npm install
node index.js
# Le serveur démarre sur le port 9090
```

---

## 🔗 URL de base

```
http://localhost:9090/sfmconnect/api/v1/ai-agent/energy-report
```

---

## 📋 Endpoints

### GET `/:siteName`

Retourne le rapport énergétique complet pour un site donné sur une période.

**Paramètres :**

| Paramètre   | Type   | Description                         |
|-------------|--------|-------------------------------------|
| `siteName`  | path   | Nom du site (URL encodé)            |
| `startDate` | query  | Date de début (epoch milliseconds)  |
| `endDate`   | query  | Date de fin (epoch milliseconds)    |

**Sites disponibles :**
- `SFM%20FRANCE`
- `SFM%20AFRICA`

**Exemples :**
```bash
# SFM FRANCE - rapport du mois de mai 2025
curl "http://localhost:9090/sfmconnect/api/v1/ai-agent/energy-report/SFM%20FRANCE?startDate=1746057600000&endDate=1748649600000"

# SFM AFRICA
curl "http://localhost:9090/sfmconnect/api/v1/ai-agent/energy-report/SFM%20AFRICA?startDate=1746057600000&endDate=1748649600000"
```

---

## ⚙️ Configuration Spring Boot

Dans votre `application.properties`, pour pointer vers ce mock :

```properties
# Pour SFM FRANCE
sfm.api.base-url=http://localhost:9090/sfmconnect/api/v1/ai-agent/energy-report
sfm.api.site-name=SFM FRANCE

# Pour SFM AFRICA
sfm.api.base-url=http://localhost:9090/sfmconnect/api/v1/ai-agent/energy-report
sfm.api.site-name=SFM AFRICA
```

Vous pouvez aussi passer le site dynamiquement via l'endpoint `/energy/report/{siteName}`.

---

## 📊 Structure de la réponse

```json
{
  "status": "success",
  "timestamp": "2025-05-15T10:00:00Z",
  "reportId": "RPT-FR-1747296000000",
  "siteInfo": {
    "siteId": 2,
    "siteName": "SFM FRANCE",
    "address": "12 Rue de la Paix, 75001 Paris, France",
    "type": "BUREAU",
    "surface": 3200.0,
    "totalDevices": 148,
    "nbrEmployees": 210
  },
  "period": {
    "startDate": "2025-05-01",
    "endDate": "2025-05-31",
    "durationDays": 30
  },
  "globalConsumption": {
    "totalKwh": 14511.55,
    "totalCostEur": 2612.08,
    "costPerKwh": 0.18,
    "carbonFootprintKgCo2": 741.54,
    "avgDailyKwh": 483.72
  },
  "equipmentConsumptions": [ /* 6 équipements */ ],
  "trendsComparison": {
    "vsLastMonth": { "consumptionChange": "+5.2%", "costChange": "+5.2%" },
    "vsLastYear": { "consumptionChange": "-8.7%", "costChange": "-6.3%" }
  },
  "alertsAndAnomalies": [ /* 5 alertes / anomalies */ ],
  "areas": [ /* 4 zones */ ]
}
```

---

## 🏭 Données par site

### SFM FRANCE
- **Type :** Bureaux, Paris
- **Surface :** 3 200 m²  
- **Appareils :** 148  
- **Employés :** 210  
- **Coût kWh :** 0,18 €  
- **Empreinte carbone :** faible (mix nucléaire français)
- **Équipements :** Climatisation, Éclairage LED, Serveurs, Ascenseurs, Compresseurs, Chaufferie Gaz
- **Alertes :** 5 (1 critique — Chaufferie Gaz)

### SFM AFRICA
- **Type :** Site Industriel, Dakar (Sénégal)
- **Surface :** 5 800 m²  
- **Appareils :** 97  
- **Employés :** 145  
- **Coût kWh :** 0,16 €  
- **Empreinte carbone :** élevée (diesel + réseau local)
- **Équipements :** Groupe Électrogène, Climatisation, Panneaux Solaires, Éclairage, Pompes, Atelier, UPS
- **Alertes :** 6 (1 critique — Pompes surchauffe)
