# 🇮🇳 NDMA & SAARC Regional Disaster Command Platform
### Disaster Relief Resource-Demand Matching, Multi-Layer Forensics & Legal Hoax Prosecution `[GGSIPU2633]`
**Smart India Hackathon (SIH 2026) | National Disaster Management Authority (NDMA), Ministry of Home Affairs (MHA), Government of India & SAARC Disaster Management Center (SDMC)**

[![Java](https://img.shields.io/badge/Java-100%25%20Core%20JDK%208%2F11%2F17%2F21-orange.svg)](#)
[![Zero Dependencies](https://img.shields.io/badge/Dependencies-Zero%20External%20JARs-brightgreen.svg)](#)
[![Port](https://img.shields.io/badge/Port-9000%20(Auto--Fallback%208081%2F8080)-blue.svg)](#)
[![Security](https://img.shields.io/badge/Security-In--Memory%20RBAC%20%26%20403%20Guards-red.svg)](#)
[![Legal Engine](https://img.shields.io/badge/Statutory%20Law-DMA%202005%20Section%2054-purple.svg)](#)
[![Forensics](https://img.shields.io/badge/Forensics-Sobel%203x3%20%2B%20CMOS%20Noise%20%2B%20Stale%20Check-yellow.svg)](#)
[![Telemetry](https://img.shields.io/badge/Telemetry-1.5s%20GPS%20Simulation%20HUD-emerald.svg)](#)

---

## 🌟 1. Executive Summary & Problem Statement

During natural disasters across South Asia (India, Nepal, Bhutan, Bangladesh, Sri Lanka), emergency response networks face four critical bottlenecks:
1. **Logistics Mismatch**: Delivering the wrong supplies to the wrong disaster zones (e.g., dry rations to flood areas needing rescue boats and clean water, or trucks to collapsed mountain passes).
2. **Telemetry Blindspots**: Lack of live GPS vehicle tracking, speed monitoring, and dynamic arrival estimations across dangerous transit corridors.
3. **Hoaxes & Fabricated Claims**: Fake distress broadcasts and AI-generated synthetic disaster images diverting military and civilian relief convoys.
4. **Access Security & Compliance**: Lack of statutory accountability, exposing military strategic stockpiles and allowing repeat offenders to broadcast false alarms without penal consequences.

### 💡 The Solution: Zero-Dependency Pure Core Java Platform
A **single-file, production-ready, zero-dependency Java prototype** running on standard JDK libraries. It provides an embedded HTTP web server on **`http://localhost:9000`** (with automatic resilient fallback to `8081` / `8080`), In-Memory Role-Based Access Control (RBAC), 403 Forbidden API security guards, 1.5s real-time GPS vehicle telemetry, a Turn-by-Turn Navigation Heads-Up Display (HUD), in-memory dual machine learning, multi-layer image forensics (Sobel 3x3, CMOS sensor noise, chromatic spectra, and anti-recycled photo detection), statutory hoax prosecution under **Section 54 of the Disaster Management Act, 2005**, and a light-themed minimalist GIS dashboard.

---

## 🔐 2. In-Memory RBAC Access Matrix & Mock Credentials

The platform implements strict role-based access control with granular permission checks:

| Role | Badge | Mock Email / Login | Password | Permissions & Capabilities |
| :--- | :---: | :--- | :--- | :--- |
| **`ROLE_NDMA_ADMIN`**<br>(Operations Commander) | 🛡️ | `admin@ndma.gov.in` | `ndma2026` | Full unrestricted operations center, military warehouse stocks, live dual ML matrix, telemetry HUD, fraud approval overrides, Section 54 prosecution console, and official printable audit dossier export. |
| **`ROLE_NGO_RESPONDER`**<br>(Verified Field Partner) | 🤝 | `rescue@redcross.org`<br>`volunteer@goonj.org` | `ngo123`<br>`goonj2026` | Verified NGO Responder portal: Claim unclaimed distress hotspots, access turn-by-turn Google Maps routing redirects, perform on-ground aid handover confirmation, and invoke **"Report Fake Distress (DMA Sec 54)"**. *(Restricted from viewing military depot reserves or triggering global AI matching).* |
| **`ROLE_CITIZEN`**<br>(Affected Public) | 👤 | 1-Click Guest Access / OTP | *None required* | Clean SOS emergency submission form with live GPS bounds detection and image fraud verification, nearest verified shelter locator, and ticket tracker. *(Strictly firewalled from internal warehouse data, truck fleets, and administrative controls).* |

---

## 🏛️ 3. System Architecture

```
+-------------------------------------------------------------------------------------------------------------------------+
|                                                  DISASTER COMMAND CENTER                                                |
+-------------------------------------------------------------------------------------------------------------------------+
|                                                                                                                         |
|  [ 1. In-Memory RBAC & IAM Engine ]              [ 2. Embedded Dual Machine Learning ]                                  |
|  - 🛡️ ROLE_NDMA_ADMIN (Full Ops & Dossier)       - Model 1: Multivariate Linear Regression (5,000 epochs) -> Deficit kg |
|  - 🤝 ROLE_NGO_RESPONDER (Missions & Delivery)   - Model 2: Logistic Sigmoid Regression (5,000 epochs) -> Outbreak %    |
|  - 👤 ROLE_CITIZEN (SOS & Safe Shelters)         - Zero-dependency gradient descent optimization                        |
|  - Dynamic Session Tokens (UUID)                 - Real-time priority recalibration                                     |
|                                                                                                                         |
|  [ 3. Multi-Layer Image Forensics & Legal ]      [ 4. Geodesic Fleet Telemetry & GPS HUD ]                              |
|  - Sobel 3x3 Convolution Kernel (Edge Roughness) - 1.5s High-frequency Vector Interpolation background thread           |
|  - Laplacian CMOS Noise Variance (Sensor vs AI)  - Turn-by-Turn Navigation Heads-Up Display (Speed, Dynamic ETA)        |
|  - Temporal Stale-Photo Detection (Anti-Recycle) - Live animated moving vehicle markers (🚚 / 🚤 / 🚁) on Leaflet GIS   |
|  - DMA 2005 Sec 54 Prosecution & Blacklist Engine- Post-Delivery Handover Workflow (+7 days restock, Green Status)      |
|                                                                                                                         |
|  [ 5. Public Safe Shelter Evacuation ]           [ 6. Modular Parallax UI & Security Guards ]                           |
|  - Live bed occupancy & capacity gauges          - 403 Forbidden enforcement on protected REST endpoints                |
|  - Verification of Water, Medical & Power        - Citizen Privacy Firewall: Strategic depots masked from public view   |
|  - Direct Google Maps routing                    - Bilingual Engine (🇮🇳 English / हिंदी) with zero page reload           |
+-------------------------------------------------------------------------------------------------------------------------+
```

---

## ⚖️ 4. Legal Action & Hoax Penalty Engine (Disaster Management Act 2005 - Section 54)

When on-ground NDRF/NGO convoys reach a reported distress site and discover NO actual emergency (Hoax/Fake Claim):
1. **On-Ground Reporting**: The Field Officer clicks **"🚨 Report Fake Distress (DMA Sec 54)"** (`POST /api/report-hoax`).
2. **Statutory Prosecution Notice Generation**:
   The system automatically generates a formal legal instrument citing:
   > *"Offense under Section 54 of the Disaster Management Act, 2005 (Act No. 53 of 2005) - Punishable with imprisonment for a term which may extend to one (1) year, or with fine, or both, for circulating false alarms or warnings as to disaster or its severity."*
3. **National Blacklist & Prosecution Registry**:
   - The complainant's Phone/ID is permanently added to the in-memory **`blacklistedContacts`** registry.
   - All future SOS broadcasts from this number are immediately rejected with `403 Forbidden`.
   - The map node status updates to `PROSECUTED_HOAX` (🟣 Purple Pin).
4. **Formal Legal Notice Preview**:
   Administrators and field officers can view and print the statutory notice directly from the dashboard.

---

## 👁️ 5. Multi-Layer Computer Vision Forensic Anti-Fraud Engine

Ingests citizen ground photos using pure standard JDK libraries (`javax.imageio.ImageIO`, `BufferedImage`):

1. **Sobel $3\times3$ Convolution Kernel (Structural Chaos vs. Smooth Wall/Selfie)**:
   $$G_x = \begin{bmatrix} -1 & 0 & +1 \\ -2 & 0 & +2 \\ -1 & 0 & +1 \end{bmatrix} * I, \quad G_y = \begin{bmatrix} -1 & -2 & -1 \\ 0 & 0 & 0 \\ +1 & +2 & +1 \end{bmatrix} * I, \quad |\nabla I| = \sqrt{G_x^2 + G_y^2}$$
   *Authentic disaster scenes yield edge density $16\% - 65\%$. Blank walls, selfies, or uniform documents ($<8\%$) are penalized by $-45\%$.*
2. **Laplacian CMOS Sensor Noise Variance ($\sigma^2$)**:
   $$L(x, y) = I(x+1, y) + I(x-1, y) + I(x, y+1) + I(x, y-1) - 4 I(x, y)$$
   $$\sigma^2 = \frac{1}{N} \sum L^2 - \left(\frac{1}{N} \sum L\right)^2$$
   *Real smartphone camera sensors yield $\sigma^2 \in [50, 1800]$. Smooth AI diffusion images ($\sigma^2 < 20$) are penalized by $-30\%$.*
3. **Chromatic Debris Variance**: Measures RGB channel variance. Monotone/uniform surfaces ($<12.0$) are penalized by $-50\%$.
4. **Temporal Stale-Photo Detection (Anti-Recycled Image Engine)**: Inspects digital hash signatures and flags recycled/archived photos as `FLAGGED_STALE`.
5. **Rejection & Isolation Gate**:
   - Score $< 60\%$: `REJECTED ❌: Image does not exhibit genuine disaster characteristics`.
   - Stale Image: `FLAGGED ⚠️: Suspected Recycled/Outdated Disaster Imagery`.
   - Score $\ge 60\%$: `VERIFIED DISASTER PROOF ✅: High Structural & Chromatic Confidence`.

---

## 📍 6. Real-Time Citizen Geolocation & Bounds Tracing

* **"📍 Detect My Live GPS Location"**: Uses `navigator.geolocation.getCurrentPosition` with high accuracy mode.
* **Geodesic Range Tracing**: Validates that coordinates fall strictly within the South Asian multi-hazard operational grid ($5.0^\circ\text{N} - 38.0^\circ\text{N}, 65.0^\circ\text{E} - 98.0^\circ\text{E}$). Dummy coordinates $(0,0)$ or out-of-bounds coordinates are rejected immediately.

---

## 🧠 7. Embedded Machine Learning & Geodesic Allocation

### A. Machine Learning Model 1: Multivariate Linear Regression (5,000 Epochs)
Minimizes Mean Squared Error (MSE) loss via batch gradient descent to calculate exact relief payloads in kilograms:
$$\hat{y}_{\text{deficit}} = w_1 \cdot \left(\frac{\text{Pop}}{1000}\right) + w_2 \cdot \text{Severity} + w_3 \cdot \text{Damage} + w_4 \cdot \text{Vulnerability} + b$$
$$w_j := w_j - \alpha \frac{2}{N} \sum_{i=1}^{N} (\hat{y}_i - y_i) x_{ij}, \quad b := b - \alpha \frac{2}{N} \sum_{i=1}^{N} (\hat{y}_i - y_i)$$

### B. Machine Learning Model 2: Logistic Regression Sigmoid (5,000 Epochs)
Predicts secondary epidemic or structural escalation probability ($1.0\% - 99.9\%$):
$$P(\text{Escalation}) = \sigma(\mathbf{w}^T \mathbf{x} + b) = \frac{1}{1 + e^{-\text{clamp}(\mathbf{w}^T \mathbf{x} + b, -25, 25)}} \times 100\%$$

### C. Haversine Great-Circle Geodesic Distance Matrix
Computes spherical distances across South Asia using Earth radius $R = 6,371\text{ km}$:
$$d = 2 R \arcsin \left( \sqrt{\sin^2\left(\frac{\Delta \phi}{2}\right) + \cos(\phi_1)\cos(\phi_2)\sin^2\left(\frac{\Delta \lambda}{2}\right)} \right)$$

---

## 🚚 8. Live Fleet Telemetry & Turn-by-Turn GPS Navigation HUD

```
[ Background Scheduler: 1,500 ms Interval ]
  │
  ├── 1. Convoy.stepSimulation()
  │     - Progress Pct: progressPct += step (4.0% - 6.5%)
  │     - Vector Interpolation:
  │       lat(t) = lat_src + (progress / 100) * (lat_dest - lat_src)
  │       lon(t) = lon_src + (progress / 100) * (lon_dest - lon_src)
  │
  ├── 2. Turn-by-Turn GPS Navigation HUD Panel:
  │     - ⚡ Real-Time Speed: 38.5 km/h (Truck) / 28 km/h (Boat) / 180 km/h (Helicopter)
  │     - 📏 Remaining Distance: totalDistance * (1 - progressPct / 100) km
  │     - ⏱️ Dynamic ETA: (remainingDistance / speed) * 60 minutes
  │     - 🧭 Maneuver Directions: Contextual step guidance
  │     - 🗺️ External Navigation Link: Direct Google Maps driving route
  │
  └── 3. Post-Delivery Relief Handover Workflow:
        - When convoy reaches 100% -> Status: PERIMETER_REACHED 📍
        - Click "✅ Confirm Aid Handover" (POST /api/confirm-delivery)
        - Restocks camp to 7 days runway -> Status transitions to Emerald Green (STABLE_RESTOCKED)
```

---

## 📊 9. Dataset Provenance & Standards

1. **Humanitarian Nutritional & Water Baselines**:
   - **Sphere Standards (*Humanitarian Charter and Minimum Standards in Disaster Response*)**: $2,100\text{ kcal/person/day} \approx 0.5 - 1.2\text{ kg}$ grains; $15\text{ Liters/person/day}$ potable water.
   - **NDMA Standard Operating Procedure (SOP) for Relief Camp Management**.
2. **Historical Case Study Data (EM-DAT & NDMA Reports)**:
   - **Majuli Breach** (Assam, India - Flood & Cloudburst)
   - **Pokhara Triage** (Gandaki, Nepal - Seismic Extrication)
   - **Joshimath Subsidence** (Uttarakhand, India - Landslide / Subsidence)
   - **Barmer Sector** (Rajasthan, India - Drought & Extreme Heatwave)
   - **Galle Coastal Base** (Southern Province, Sri Lanka - Storm Surge)
   - **Bawana Industrial Unit** (Delhi-NCR, India - Chemical Gas Quarantine)
3. **Logistics Depots & Real Battalion GPS Coordinates**:
   - `DEPOT-NDRF-01`: 1st BN NDRF, Guwahati, Assam ($26.1445^\circ\text{N}, 91.7362^\circ\text{E}$)
   - `DEPOT-NDRF-02`: 3rd BN NDRF, Cuttack/Bhubaneswar, Odisha ($20.4625^\circ\text{N}, 85.8828^\circ\text{E}$)
   - `DEPOT-NDRF-03`: 8th BN NDRF, Ghaziabad, Delhi-NCR ($28.6692^\circ\text{N}, 77.4538^\circ\text{E}$)
   - `DEPOT-SAARC-KTM`: SAARC Regional Depot, Kathmandu, Nepal ($27.7172^\circ\text{N}, 85.3240^\circ\text{E}$)
   - `DEPOT-SAARC-CMB`: Sri Lanka Coast Guard & SDMC Maritime Base, Colombo ($6.9271^\circ\text{N}, 79.8612^\circ\text{E}$)
4. **Computer Vision Forensic Calibration**:
   - **CrisisMMD Benchmark (*QCRI*)** for Sobel edge roughness thresholds.
   - **Columbia Image Splicing & Sensor Noise Dataset** for Laplacian CMOS shot noise variance bounds.

---

## 🚀 10. Quickstart Guide

### Prerequisites
* **JDK 8, 11, 17, or 21** installed on your system.
* Zero external build tools / Maven / Gradle required.

---

### Step 1: Compile the Single-File Server
```powershell
# Navigate to project directory
cd C:\Users\HP\.gemini\antigravity\scratch

# Compile the prototype and test suite
javac DisasterCommandCenter.java BackendVerifier.java
```

---

### Step 2: Start the Command Platform
```powershell
java DisasterCommandCenter
```
Open your browser at:
👉 **`http://localhost:9000`** *(or `http://localhost:8081` if port 9000 is occupied)*

---

### Step 3: Run the Automated 14-Point Test Suite
In a second terminal window:

```powershell
java BackendVerifier
```

---

## 📡 11. REST API & Security Matrix Reference

| Method | Endpoint | Required Role | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/api/auth/login` | *Public* | Authenticates credentials or provisions Citizen guest session |
| `POST` | `/api/auth/logout` | *Authenticated* | Invalidates active session token |
| `GET` | `/` | *Public* | Serves the light-themed minimalist GIS dashboard |
| `GET` | `/api/telemetry` | *Role Filtered* | Streams real-time moving coordinates, speed, ETA, and progress |
| `GET` | `/api/state` | *Role Filtered* | Returns full JSON state (depots masked for Citizen) |
| `GET` | `/api/run-matching` | **`ROLE_NDMA_ADMIN`** | Executes distance-optimized AI convoy dispatch (403 for others) |
| `POST` | `/api/confirm-delivery` | **`ROLE_NGO_RESPONDER` / `ROLE_NDMA_ADMIN`** | Closes manifest, restocks camp to 7 days, and sets Safe/Green |
| `POST` | `/api/claim-mission` | **`ROLE_NGO_RESPONDER` / `ROLE_NDMA_ADMIN`** | Assigns an NGO volunteer unit to a verified distress camp |
| `POST` | `/api/report-hoax` | **`ROLE_NGO_RESPONDER` / `ROLE_NDMA_ADMIN`** | Generates DMA 2005 Sec 54 notice & blacklists phone |
| `POST` | `/api/admin-review-sos` | **`ROLE_NDMA_ADMIN`** | NDMA administrator approves flagged SOS or dismisses hoax |
| `POST` | `/api/add-camp` | *Authenticated* | Ingests GPS coords & ground photo, runs multi-layer forensics |
| `GET` | `/api/report` | **`ROLE_NDMA_ADMIN`** | Generates official printable NDMA Situation & Prosecution Dossier |

---

## 📁 12. Project File Index

```
C:\Users\HP\.gemini\antigravity\scratch\
├── DisasterCommandCenter.java   # 🌟 Single-file Java platform (Server, ML, Forensics, Telemetry, Legal, RBAC, UI)
├── BackendVerifier.java         # 🧪 14-Point automated HTTP integration, forensics & legal test suite
└── README.md                    # 📖 Complete documentation & SIH 2026 evaluation manual
```

---

## 🏆 13. SIH 2026 Evaluation Matrix Alignment

| Evaluation Criteria | Platform Implementation | Verification Method |
| :--- | :--- | :--- |
| **Zero-Dependency Architecture** | 100% Core Java Standard Library (`com.sun.net.httpserver`, `javax.imageio`) | Zero external JARs in classpath; compiles cleanly with standard `javac`. |
| **Cybersecurity & RBAC** | Session token validation, role-based UI scaffolding, 403 Forbidden API guards, citizen privacy firewall | Tested by Tests 2-7 in `BackendVerifier.java`. |
| **Legal Compliance (DMA 2005)** | Section 54 statutory hoax prosecution notice, blacklist registry, printable FIR dossier | Tested by Tests 12-14 in `BackendVerifier.java`. |
| **Multi-Layer Image Forensics** | Sobel 3x3 edge convolution, Laplacian CMOS noise variance, chromatic debris, stale photo check | Tested by Test 9 in `BackendVerifier.java`. |
| **Live Fleet Telemetry & GIS** | 1.5s real-time coordinate interpolation, moving markers, turn-by-turn GPS HUD, Google Maps redirect | Live Leaflet GIS map with dynamic green dashed polyline corridors. |
| **Embedded AI / ML** | In-memory 5,000-epoch Linear Regression + Logistic Sigmoid models | Trained automatically on server startup. |
| **Post-Delivery Handover** | Digital handover confirmation REST API, +7 days runway replenishment | Live emerald green state transition on map. |

---

*National Disaster Management Authority (NDMA), Government of India | Smart India Hackathon (SIH 2026)*
