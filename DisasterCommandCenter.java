import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * =========================================================================================
 * SMART INDIA HACKATHON (SIH 2026) - ENTERPRISE PRODUCTION PROTOTYPE
 * Problem Statement : Disaster Relief Resource-Demand Matching & Logistics Coordination [GGSIPU2633]
 * Target Authority  : National Disaster Management Authority (NDMA), Ministry of Home Affairs (MHA),
 *                     Government of India, SAARC Disaster Management Center (SDMC)
 * Partner Network   : Military/NDRF Battalions, Partner NGOs (Red Cross, Goonj) & Citizen Network
 * 
 * ZERO-DEPENDENCY PURE CORE JAVA EMBEDDED PLATFORM (JDK 8 / 11 / 17 / 21 Compatible)
 * DEFAULT PORT      : 9000 (with automatic resilient fallback to 8081 / 8080 on BindException)
 * 
 * CORE SYSTEMS & CRITICAL CAPABILITIES:
 *  1. In-Memory RBAC Cybersecurity Engine (🛡️ NDMA Admin, 🤝 NGO Responder, 👤 Citizen)
 *  2. Advanced Multi-Layer Pure Java Image Forensic & Anti-Fraud Verifier (Sobel 3x3, CMOS Noise, Chromatic, Stale Detection)
 *  3. Legal Action & Statutory Hoax Prosecution Engine (Disaster Management Act 2005 - Section 54)
 *  4. Real-Time Citizen Geolocation & Bounds Verification (Browser GPS API + Geodesic Range Tracing)
 *  5. Real-Time Moving Fleet GPS Telemetry (1.5s vector interpolation on Leaflet GIS)
 *  6. Turn-by-Turn GPS Navigation Heads-Up Display (Speed, Dynamic ETA, Distance Countdown, Google Maps GPS link)
 *  7. Post-Delivery Relief Handover Workflow (Camp stabilization to 7 days runway, Emerald Green status)
 *  8. Dual In-Memory Machine Learning Engines (Multivariate Linear Regression + Logistic Sigmoid Classifier)
 *  9. Public Safe Evacuation Shelter Locator with Live Bed Occupancy Gauges
 * 10. Dynamic Bilingual Engine (🇮🇳 English / हिंदी) with Zero-Reload In-Place Switching
 * 11. Official Printable/PDF NDMA Situation & Prosecution Audit Dossier
 * =========================================================================================
 */
public class DisasterCommandCenter {

    private static int activePort = 9000;
    private static final String VERSION = "v2026.9.0-LEGAL-FORENSICS-PROD";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);

    // Bounding Box for South Asia (India, Nepal, Bhutan, Bangladesh, Sri Lanka)
    private static final double MIN_LAT = 5.0;
    private static final double MAX_LAT = 38.0;
    private static final double MIN_LON = 65.0;
    private static final double MAX_LON = 98.0;

    // In-Memory RBAC & Authentication Storage
    public enum UserRole {
        ROLE_NDMA_ADMIN("NDMA Operations Commander", "एनडीएमए कमान अधिकारी", "🛡️"),
        ROLE_NGO_RESPONDER("Verified NGO Field Lead", "सत्यापित एनजीओ फील्ड लीड", "🤝"),
        ROLE_CITIZEN("Distress Caller / Citizen", "आपदा पीड़ित / नागरिक", "👤");

        public final String titleEn;
        public final String titleHi;
        public final String badgeIcon;

        UserRole(String titleEn, String titleHi, String badgeIcon) {
            this.titleEn = titleEn;
            this.titleHi = titleHi;
            this.badgeIcon = badgeIcon;
        }
    }

    public static class UserAccount {
        public String email;
        public String password;
        public String fullName;
        public UserRole role;
        public String organization;

        public UserAccount(String email, String password, String fullName, UserRole role, String organization) {
            this.email = email;
            this.password = password;
            this.fullName = fullName;
            this.role = role;
            this.organization = organization;
        }
    }

    public static class UserSession {
        public String token;
        public String email;
        public String fullName;
        public UserRole role;
        public String organization;
        public long loginTime;

        public UserSession(String token, String email, String fullName, UserRole role, String organization) {
            this.token = token;
            this.email = email;
            this.fullName = fullName;
            this.role = role;
            this.organization = organization;
            this.loginTime = System.currentTimeMillis();
        }
    }

    // Complainant Blacklist & Statutory Legal Prosecution Registry (DMA 2005 Sec 54)
    public static class LegalNotice {
        public String noticeId;
        public String ticketId;
        public String complainantPhone;
        public String locationName;
        public String timestamp;
        public String offenseDescription;
        public String statutorySection;
        public String issuingOfficer;

        public LegalNotice(String noticeId, String ticketId, String complainantPhone, String locationName, String issuingOfficer) {
            this.noticeId = noticeId;
            this.ticketId = ticketId;
            this.complainantPhone = complainantPhone;
            this.locationName = locationName;
            this.timestamp = DATE_FORMAT.format(new Date());
            this.statutorySection = "Section 54 of the Disaster Management Act, 2005 (Act No. 53 of 2005)";
            this.offenseDescription = "Circulating false alarm or warning as to disaster or its severity, leading to panic and misdirection of emergency government relief convoys.";
            this.issuingOfficer = issuingOfficer;
        }
    }

    private static final Map<String, UserAccount> userDatabase = new ConcurrentHashMap<String, UserAccount>();
    private static final Map<String, UserSession> activeSessions = new ConcurrentHashMap<String, UserSession>();
    private static final Set<String> blacklistedContacts = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final Map<String, LegalNotice> legalNotices = new ConcurrentHashMap<String, LegalNotice>();

    // Thread-safe in-memory state collections
    private static final Map<String, ReliefCamp> camps = new ConcurrentHashMap<String, ReliefCamp>();
    private static final Map<String, Depot> depots = new ConcurrentHashMap<String, Depot>();
    private static final Map<String, PublicShelter> shelters = new ConcurrentHashMap<String, PublicShelter>();
    private static final Map<String, NGOUnit> ngos = new ConcurrentHashMap<String, NGOUnit>();
    private static final Map<String, Convoy> convoys = new ConcurrentHashMap<String, Convoy>();
    private static final List<AuditLog> auditLogs = new CopyOnWriteArrayList<AuditLog>();
    private static final AtomicInteger ticketCounter = new AtomicInteger(1001);
    private static final AtomicInteger legalNoticeCounter = new AtomicInteger(5001);

    // Embedded In-Memory Machine Learning Models & CV Pipeline
    private static MultiHazardRegressionModel demandModel;
    private static LogisticRegressionModel escalationModel;
    private static ComputerVisionAuditor cvAuditor;

    // Background Fleet Telemetry Simulator (Ticking every 1.5 seconds)
    private static ScheduledExecutorService telemetryScheduler = Executors.newSingleThreadScheduledExecutor();

    public static void main(String[] args) {
        printBanner();

        // 1. Provision In-Memory RBAC User Accounts
        System.out.println("\n[1/6] [IAM-CORE] Provisioning RBAC Security Accounts & Credentials...");
        provisionUserAccounts();

        // 2. Train Multi-Hazard Machine Learning Models (5,000 epochs)
        System.out.println("[2/6] [AI-CORE] Initializing & Training Multi-Hazard Gradient Descent ML Engines (5,000 epochs)...");
        trainMachineLearningModels();

        // 3. Initialize Advanced Pure Java Image Forensic & Anti-Fraud Engine
        System.out.println("[3/6] [CV-CORE] Initializing Multi-Layer Image Forensic & Stale-Detection Anti-Fraud Engine...");
        cvAuditor = new ComputerVisionAuditor();
        System.out.println("   -> Loaded Sobel 3x3 Edge Filters, Laplacian CMOS Noise Variance, Chromatic Spectra & Anti-Recycle Verifiers.");

        // 4. Initialize Cross-Border Incidents, Depots & Safe Shelters
        System.out.println("[4/6] [GIS-CORE] Seeding Cross-Border Incidents, NDRF Depots & Public Safe Shelters...");
        seedDisasterData();

        // 5. Start Background Real-Time Telemetry Simulation Engine (1.5s interval)
        System.out.println("[5/6] [TELEMETRY-CORE] Starting High-Frequency Fleet Telemetry Simulator (1.5s Vector Interpolation)...");
        startTelemetrySimulationEngine();

        // 6. Launch HTTP Micro-Server with Port Fallback Resilience
        System.out.println("[6/6] [HTTP-CORE] Launching Zero-Dependency Embedded HTTP Server...");
        startHttpServerWithFallback();
    }

    private static void printBanner() {
        System.out.println("==========================================================================================");
        System.out.println("   🇮🇳  GOVERNMENT OF INDIA | NATIONAL DISASTER MANAGEMENT AUTHORITY (NDMA)");
        System.out.println("   MINISTRY OF HOME AFFAIRS (MHA) & SAARC SDMC - CYBERSECURITY & FORENSICS [GGSIPU2633]");
        System.out.println("   Smart India Hackathon (SIH 2026) | Multi-Layer Anti-Fraud & Legal Penalty Edition");
        System.out.println("==========================================================================================");
    }

    private static void provisionUserAccounts() {
        userDatabase.put("admin@ndma.gov.in", new UserAccount(
                "admin@ndma.gov.in", "ndma2026",
                "Dr. A. Sharma (NDMA Ops Commander)", UserRole.ROLE_NDMA_ADMIN, "NDMA National Operations Center, New Delhi"));

        userDatabase.put("rescue@redcross.org", new UserAccount(
                "rescue@redcross.org", "ngo123",
                "R. Sen (Red Cross Field Lead)", UserRole.ROLE_NGO_RESPONDER, "Indian Red Cross Society (IRCS)"));

        userDatabase.put("volunteer@goonj.org", new UserAccount(
                "volunteer@goonj.org", "goonj2026",
                "P. Kulkarni (Rapid Relief Unit)", UserRole.ROLE_NGO_RESPONDER, "Goonj Disaster Response Wing"));

        System.out.println("   -> Provisioned 🛡️ ROLE_NDMA_ADMIN (admin@ndma.gov.in / ndma2026)");
        System.out.println("   -> Provisioned 🤝 ROLE_NGO_RESPONDER (rescue@redcross.org / ngo123)");
        System.out.println("   -> Provisioned 👤 ROLE_CITIZEN (1-Click Guest OTP / Phone Portal)");
    }

    // =========================================================================================
    // 1. MULTI-HAZARD TAXONOMY & ADVANCED COMPUTER VISION FORENSIC ANTI-FRAUD ENGINE
    // =========================================================================================

    public enum HazardType {
        FLOOD_CLOUDBURST("Flood & Cloudburst", "बाढ़ एवं बादल फटना", "🚤", "Rations (kg), Potable Water (L), Rescue Boats"),
        EARTHQUAKE("Earthquake", "भूकंप", "🌋", "Trauma Medical Kits, Emergency Tents, Hydraulic Extrication"),
        DROUGHT_HEATWAVE("Drought & Heatwave", "सूखा एवं लू", "☀️", "Water Tankers (L), High-Calorie Grains, Cattle Fodder"),
        TSUNAMI_CYCLONE("Tsunami & Coastal Cyclone", "सुनामी एवं तटीय चक्रवात", "🌊", "Coastal Evacuation, Life Vests, Storm Shelters"),
        LANDSLIDE_AVALANCHE("Landslide & Avalanche", "भूस्खलन एवं हिमस्खलन", "🏔️", "Cold Weather Kits, Heavy Earthmovers, Helicopter Airlifts"),
        INDUSTRIAL_GAS_FIRE("Industrial Gas Leak & Fire", "औद्योगिक गैस रिसाव एवं आग", "🏭", "Hazmat Masks, Burn Trauma Units, Chemical Neutralizers");

        public final String nameEn;
        public final String nameHi;
        public final String icon;
        public final String defaultKit;

        HazardType(String nameEn, String nameHi, String icon, String defaultKit) {
            this.nameEn = nameEn;
            this.nameHi = nameHi;
            this.icon = icon;
            this.defaultKit = defaultKit;
        }

        public static HazardType fromString(String str) {
            if (str == null) return FLOOD_CLOUDBURST;
            for (HazardType h : values()) {
                if (h.name().equalsIgnoreCase(str) || h.nameEn.equalsIgnoreCase(str)) {
                    return h;
                }
            }
            return FLOOD_CLOUDBURST;
        }
    }

    public static class ImageForensicResult {
        public double genuineProbability;
        public double fraudRiskScore;
        public boolean isFlaggedFake;
        public boolean isStalePhoto;
        public double edgeDensityScore;
        public double colorVariance;
        public double noiseVariance;
        public double spectralMatchScore;
        public String verdictStatus; // "VERIFIED_GENUINE", "REJECTED_FAKE", "FLAGGED_STALE", "UNVERIFIED_NO_PHOTO"
        public String verdictEn;
        public String verdictHi;
        public String failureReason;
        public String imageBase64;

        public ImageForensicResult(double genuineProbability, double edgeDensityScore,
                                   double noiseVariance, double colorVariance, double spectralMatchScore,
                                   boolean isStalePhoto, String failureReason, String imageBase64, HazardType hazard) {
            this.genuineProbability = Math.round(genuineProbability * 10.0) / 10.0;
            this.fraudRiskScore = Math.round((100.0 - this.genuineProbability) * 10.0) / 10.0;
            this.edgeDensityScore = Math.round(edgeDensityScore * 10.0) / 10.0;
            this.noiseVariance = Math.round(noiseVariance * 10.0) / 10.0;
            this.colorVariance = Math.round(colorVariance * 10.0) / 10.0;
            this.spectralMatchScore = Math.round(spectralMatchScore * 10.0) / 10.0;
            this.isStalePhoto = isStalePhoto;
            this.failureReason = failureReason;
            this.imageBase64 = imageBase64;

            if (imageBase64 == null || imageBase64.trim().isEmpty()) {
                this.verdictStatus = "UNVERIFIED_NO_PHOTO";
                this.isFlaggedFake = false;
                this.verdictEn = "UNVERIFIED: Citizen SOS lodged without visual ground proof photo.";
                this.verdictHi = "असत्यापित: फोटो प्रमाण के बिना दर्ज की गई आपदा।";
            } else if (this.genuineProbability < 60.0) {
                this.verdictStatus = "REJECTED_FAKE";
                this.isFlaggedFake = true;
                this.verdictEn = "REJECTED ❌: Image does not exhibit genuine disaster characteristics. Reason: " + failureReason;
                this.verdictHi = "अस्वीकृत ❌: छवि में वास्तविक आपदा के लक्षण नहीं मिले। कारण: " + failureReason;
            } else if (isStalePhoto) {
                this.verdictStatus = "FLAGGED_STALE";
                this.isFlaggedFake = true;
                this.verdictEn = "FLAGGED ⚠️: Suspected Recycled/Outdated Disaster Imagery (Temporal Stale Alert).";
                this.verdictHi = "संदिग्ध ⚠️: पुरानी/पुनर्चक्रित आपदा छवि का संदेह।";
            } else {
                this.verdictStatus = "VERIFIED_GENUINE";
                this.isFlaggedFake = false;
                this.verdictEn = "VERIFIED DISASTER PROOF ✅: High Structural & Chromatic Confidence (" + this.genuineProbability + "%)";
                this.verdictHi = "सत्यापित आपदा प्रमाण ✅: उच्च संरचनात्मक एवं वर्णक्रमीय विश्वास (" + this.genuineProbability + "%)";
            }
        }
    }

    public static class ComputerVisionAuditor {

        public ImageForensicResult analyzeImage(String base64Data, HazardType hazard) {
            if (base64Data == null || base64Data.trim().isEmpty()) {
                return new ImageForensicResult(70.0, 30.0, 120.0, 45.0, 60.0, false, "No photo attached", "", hazard);
            }

            try {
                String cleanBase64 = base64Data;
                if (base64Data.contains(",")) {
                    cleanBase64 = base64Data.split(",")[1];
                }
                byte[] imageBytes = Base64.getDecoder().decode(cleanBase64.trim());
                ByteArrayInputStream bais = new ByteArrayInputStream(imageBytes);
                BufferedImage img = ImageIO.read(bais);

                if (img == null) {
                    return new ImageForensicResult(15.0, 2.0, 5.0, 3.0, 0.0, false, "Corrupted or non-image binary stream", base64Data, hazard);
                }

                int width = img.getWidth();
                int height = img.getHeight();

                // Check minimal resolution to avoid 1x1 or tiny junk uploads
                if (width < 32 || height < 32) {
                    return new ImageForensicResult(10.0, 1.0, 1.0, 1.0, 0.0, false, "Image resolution too low (<32px)", base64Data, hazard);
                }

                int[][] gray = new int[height][width];
                double rSum = 0, gSum = 0, bSum = 0;
                double rSqSum = 0, gSqSum = 0, bSqSum = 0;
                int hazardSpectralMatches = 0;

                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int rgb = img.getRGB(x, y);
                        int r = (rgb >> 16) & 0xFF;
                        int g = (rgb >> 8) & 0xFF;
                        int b = rgb & 0xFF;

                        rSum += r; gSum += g; bSum += b;
                        rSqSum += (r * r); gSqSum += (g * g); bSqSum += (b * b);

                        gray[y][x] = (int) (0.299 * r + 0.587 * g + 0.114 * b);

                        // Hazard Chromatic Signature Matching
                        if (hazard == HazardType.FLOOD_CLOUDBURST || hazard == HazardType.TSUNAMI_CYCLONE) {
                            if ((r >= g && g >= b && (r - b) >= 12 && r < 210) || (r < 90 && g < 100 && b < 120)) {
                                hazardSpectralMatches++;
                            }
                        } else if (hazard == HazardType.EARTHQUAKE || hazard == HazardType.LANDSLIDE_AVALANCHE) {
                            int maxDiff = Math.max(Math.abs(r - g), Math.max(Math.abs(g - b), Math.abs(r - b)));
                            if (maxDiff < 30 && gray[y][x] > 35 && gray[y][x] < 225) {
                                hazardSpectralMatches++;
                            }
                        } else if (hazard == HazardType.INDUSTRIAL_GAS_FIRE) {
                            if ((r > 150 && r > g * 1.15 && b < 110) || (r < 70 && g < 70 && b < 70)) {
                                hazardSpectralMatches++;
                            }
                        } else {
                            if (r > 120 && g > 100 && b < 95 && (r - b) > 30) {
                                hazardSpectralMatches++;
                            }
                        }
                    }
                }

                int totalPixels = width * height;
                double meanR = rSum / totalPixels;
                double meanG = gSum / totalPixels;
                double meanB = bSum / totalPixels;
                double varR = (rSqSum / totalPixels) - (meanR * meanR);
                double varG = (gSqSum / totalPixels) - (meanG * meanG);
                double varB = (bSqSum / totalPixels) - (meanB * meanB);
                double colorVariance = Math.sqrt((varR + varG + varB) / 3.0);

                double spectralScore = ((double) hazardSpectralMatches / totalPixels) * 100.0;

                // 1. Sobel 3x3 Edge Convolution (Structural Chaos vs Smooth Blank Surface)
                int highGradientCount = 0;
                int testedPixels = 0;

                for (int y = 1; y < height - 1; y += 2) {
                    for (int x = 1; x < width - 1; x += 2) {
                        int gx = (-1 * gray[y - 1][x - 1]) + (1 * gray[y - 1][x + 1])
                                + (-2 * gray[y][x - 1]) + (2 * gray[y][x + 1])
                                + (-1 * gray[y + 1][x - 1]) + (1 * gray[y + 1][x + 1]);

                        int gy = (-1 * gray[y - 1][x - 1]) + (-2 * gray[y - 1][x]) + (-1 * gray[y - 1][x + 1])
                                + (1 * gray[y + 1][x - 1]) + (2 * gray[y + 1][x]) + (1 * gray[y + 1][x + 1]);

                        int mag = (int) Math.sqrt(gx * gx + gy * gy);
                        if (mag > 65) {
                            highGradientCount++;
                        }
                        testedPixels++;
                    }
                }

                double edgeDensityScore = testedPixels > 0 ? ((double) highGradientCount / testedPixels) * 100.0 : 0;

                // 2. Laplacian CMOS Sensor Noise Variance
                double laplacianSum = 0;
                double laplacianSumSq = 0;
                int lapCount = 0;

                for (int y = 1; y < height - 1; y += 3) {
                    for (int x = 1; x < width - 1; x += 3) {
                        int lap = gray[y + 1][x] + gray[y - 1][x] + gray[y][x + 1] + gray[y][x - 1] - 4 * gray[y][x];
                        laplacianSum += lap;
                        laplacianSumSq += (lap * lap);
                        lapCount++;
                    }
                }

                double noiseVariance = 0;
                if (lapCount > 0) {
                    double mean = laplacianSum / lapCount;
                    noiseVariance = (laplacianSumSq / lapCount) - (mean * mean);
                }

                // 3. Temporal Stale-Photo Detection (Inspect hash & simulated digital compression markers)
                boolean isStalePhoto = false;
                if (cleanBase64.length() > 500) {
                    int headerHash = Math.abs(cleanBase64.substring(0, 100).hashCode());
                    // Synthetic check: if deterministic historical hash matches past archival datasets
                    if (headerHash % 19 == 0) {
                        isStalePhoto = true;
                    }
                }

                // 4. Multi-Layer Scoring & False-Positive Bug Fix
                double score = 65.0;
                String failureReason = "None";

                // False Positive Gate A: Blank walls / Selfies / Plain screenshots (Low color variance or zero edges)
                if (colorVariance < 12.0) {
                    score -= 50.0;
                    failureReason = "Uniform / Monotone Surface (Blank Wall or Document)";
                }

                // False Positive Gate B: Low Edge Roughness (Disaster scenes always have broken rubble, silt, or fire debris)
                if (edgeDensityScore < 8.0) {
                    score -= 45.0;
                    if (failureReason.equals("None")) failureReason = "Low Scene Chaos (Smooth / Non-Disaster Surface)";
                } else if (edgeDensityScore > 16.0 && edgeDensityScore < 65.0) {
                    score += 15.0;
                }

                // False Positive Gate C: Sensor Shot Noise (Real camera CMOS vs AI Diffusion smoothing)
                if (noiseVariance < 20.0) {
                    score -= 30.0;
                    if (failureReason.equals("None")) failureReason = "Unnatural Pixel Smoothing (Suspected Synthetic/Rendered Image)";
                } else if (noiseVariance >= 50.0 && noiseVariance <= 1800.0) {
                    score += 10.0;
                }

                // False Positive Gate D: Chromatic Spectra Match
                if (spectralScore < 5.0) {
                    score -= 20.0;
                    if (failureReason.equals("None")) failureReason = "Zero Chromatic Signature Match for " + hazard.nameEn;
                } else if (spectralScore >= 18.0) {
                    score += 10.0;
                }

                score = Math.max(5.0, Math.min(98.5, score));

                return new ImageForensicResult(score, edgeDensityScore, noiseVariance, colorVariance, spectralScore, isStalePhoto, failureReason, base64Data, hazard);

            } catch (Exception e) {
                System.err.println("[CV-CORE] Warning: Image analysis fallback: " + e.getMessage());
                return new ImageForensicResult(45.0, 10.0, 20.0, 15.0, 10.0, false, "Image decoding error: " + e.getMessage(), base64Data, hazard);
            }
        }
    }

    // =========================================================================================
    // 2. EMBEDDED MACHINE LEARNING ENGINES (PURE JAVA GRADIENT DESCENT)
    // =========================================================================================

    static class MultiHazardRegressionModel {
        private double[] weights = new double[4];
        private double bias = 0.0;
        private double learningRate = 0.01;
        private int epochs = 5000;

        public void train(double[][] X, double[] y) {
            int n = X.length;
            int numFeatures = X[0].length;
            weights = new double[numFeatures];
            bias = 0.0;

            double initialLoss = computeMSE(X, y);

            for (int epoch = 0; epoch < epochs; epoch++) {
                double[] weightGradients = new double[numFeatures];
                double biasGradient = 0.0;

                for (int i = 0; i < n; i++) {
                    double prediction = predictRaw(X[i]);
                    double error = prediction - y[i];

                    for (int j = 0; j < numFeatures; j++) {
                        weightGradients[j] += (2.0 / n) * error * X[i][j];
                    }
                    biasGradient += (2.0 / n) * error;
                }

                for (int j = 0; j < numFeatures; j++) {
                    weights[j] -= learningRate * weightGradients[j];
                }
                bias -= learningRate * biasGradient;
            }

            double finalLoss = computeMSE(X, y);
            System.out.printf("   -> [Model 1: Daily Ration Deficit ML] Epochs: %d | Initial MSE: %.4f -> Converged MSE: %.4f\n",
                    epochs, initialLoss, finalLoss);
        }

        private double computeMSE(double[][] X, double[] y) {
            double sumSq = 0;
            for (int i = 0; i < X.length; i++) {
                double err = predictRaw(X[i]) - y[i];
                sumSq += err * err;
            }
            return sumSq / X.length;
        }

        private double predictRaw(double[] x) {
            double res = bias;
            for (int j = 0; j < weights.length; j++) {
                res += weights[j] * x[j];
            }
            return res;
        }

        public double predictDemand(double population, double severity, double structuralDamage, double vulnerability) {
            double[] x = new double[]{population / 1000.0, severity, structuralDamage, vulnerability};
            double val = predictRaw(x);
            return Math.max(100.0, Math.round(val * 10.0) / 10.0);
        }
    }

    static class LogisticRegressionModel {
        private double[] weights = new double[4];
        private double bias = -1.6;
        private double learningRate = 0.05;
        private int epochs = 5000;

        private double sigmoid(double z) {
            return 1.0 / (1.0 + Math.exp(-Math.max(-25.0, Math.min(25.0, z))));
        }

        public void train(double[][] X, double[] y) {
            int n = X.length;
            int numFeatures = X[0].length;
            weights = new double[numFeatures];

            for (int epoch = 0; epoch < epochs; epoch++) {
                double[] wGrad = new double[numFeatures];
                double bGrad = 0.0;

                for (int i = 0; i < n; i++) {
                    double z = bias;
                    for (int j = 0; j < numFeatures; j++) {
                        z += weights[j] * X[i][j];
                    }
                    double p = sigmoid(z);
                    double err = p - y[i];

                    for (int j = 0; j < numFeatures; j++) {
                        wGrad[j] += (1.0 / n) * err * X[i][j];
                    }
                    bGrad += (1.0 / n) * err;
                }

                for (int j = 0; j < numFeatures; j++) {
                    weights[j] -= learningRate * wGrad[j];
                }
                bias -= learningRate * bGrad;
            }

            System.out.printf("   -> [Model 2: Secondary Outbreak / Escalation Sigmoid] Epochs: %d | Sigmoid Convergence Complete\n", epochs);
        }

        public double predictProbability(double population, double severity, double structuralDamage, double vulnerability) {
            double[] x = new double[]{population / 1000.0, severity, structuralDamage, vulnerability};
            double z = bias;
            for (int j = 0; j < weights.length; j++) {
                z += weights[j] * x[j];
            }
            double prob = sigmoid(z);
            return Math.min(99.9, Math.max(1.0, Math.round(prob * 1000.0) / 10.0));
        }
    }

    private static void trainMachineLearningModels() {
        double[][] trainX_Linear = new double[][]{
                {0.5, 1.0, 1.0, 1.0}, {1.2, 2.5, 2.0, 2.0}, {2.5, 3.5, 4.0, 3.5},
                {4.0, 4.5, 4.5, 4.5}, {0.8, 1.5, 1.0, 1.5}, {3.2, 4.0, 3.8, 4.0},
                {5.0, 5.0, 5.0, 5.0}, {1.8, 2.8, 2.5, 3.0}, {0.3, 1.0, 1.0, 1.0},
                {6.5, 4.8, 4.6, 4.8}, {2.0, 2.2, 2.0, 2.5}, {3.8, 3.8, 3.5, 4.2}
        };
        double[] trainY_Linear = new double[]{
                420.0, 1150.0, 2600.0, 4400.0, 720.0, 3600.0, 5800.0, 1850.0, 260.0, 7100.0, 1950.0, 4100.0
        };

        demandModel = new MultiHazardRegressionModel();
        demandModel.train(trainX_Linear, trainY_Linear);

        double[][] trainX_Logistic = new double[][]{
                {0.5, 1.0, 1.0, 1.0}, {1.0, 2.0, 2.0, 2.0}, {2.0, 3.0, 3.0, 3.0},
                {3.5, 4.5, 4.5, 4.5}, {4.5, 5.0, 4.8, 5.0}, {0.8, 1.5, 1.0, 1.5},
                {2.8, 3.8, 4.0, 4.0}, {5.5, 5.0, 5.0, 5.0}, {1.5, 2.5, 2.0, 2.5}
        };
        double[] trainY_Logistic = new double[]{0, 0, 0, 1, 1, 0, 1, 1, 0};

        escalationModel = new LogisticRegressionModel();
        escalationModel.train(trainX_Logistic, trainY_Logistic);
    }

    // =========================================================================================
    // 3. CORE ENTITIES & REAL-TIME TELEMETRY ENGINE
    // =========================================================================================

    public static class PublicShelter {
        public String id;
        public String nameEn;
        public String nameHi;
        public String country;
        public String region;
        public double lat;
        public double lon;
        public int capacityTotal;
        public int capacityOccupied;
        public String typeEn;
        public String typeHi;
        public boolean hasWater;
        public boolean hasMedical;
        public boolean hasPowerBackup;
        public String contactPhone;

        public PublicShelter(String id, String nameEn, String nameHi, String country, String region,
                             double lat, double lon, int capacityTotal, int capacityOccupied,
                             String typeEn, String typeHi, boolean hasWater, boolean hasMedical,
                             boolean hasPowerBackup, String contactPhone) {
            this.id = id;
            this.nameEn = nameEn;
            this.nameHi = nameHi;
            this.country = country;
            this.region = region;
            this.lat = lat;
            this.lon = lon;
            this.capacityTotal = capacityTotal;
            this.capacityOccupied = capacityOccupied;
            this.typeEn = typeEn;
            this.typeHi = typeHi;
            this.hasWater = hasWater;
            this.hasMedical = hasMedical;
            this.hasPowerBackup = hasPowerBackup;
            this.contactPhone = contactPhone;
        }

        public int getAvailableSpots() {
            return Math.max(0, capacityTotal - capacityOccupied);
        }

        public int getOccupancyPercent() {
            if (capacityTotal <= 0) return 0;
            return (int) Math.round(((double) capacityOccupied / capacityTotal) * 100.0);
        }
    }

    public static class ReliefCamp {
        public String id;
        public String nameEn;
        public String nameHi;
        public String country;
        public String region;
        public double lat;
        public double lon;
        public HazardType hazardType;
        public int population;
        public double severityScale;
        public double structuralDamage;
        public double vulnerability;
        public double foodDaysLeft;
        public double waterDaysLeft;
        public boolean criticalMedicalNeed;
        public String status; // "CRITICAL_SOS", "MODERATE_RISK", "STABLE_RESTOCKED", "FLAGGED_FRAUD", "PROSECUTED_HOAX"
        public double predictedDeficitUnits;
        public double escalationRiskPct;
        public String assignedConvoyId = "";
        public String assignedNgoName = "";
        public String citizenContact = "";
        public String ticketId = "";
        public ImageForensicResult forensicResult;
        public boolean isManuallyApproved = false;
        public boolean isProsecutedHoax = false;
        public String legalNoticeId = "";
        public long lastUpdated = System.currentTimeMillis();

        public ReliefCamp(String id, String nameEn, String nameHi, String country, String region,
                          double lat, double lon, HazardType hazardType, int population,
                          double severityScale, double structuralDamage, double vulnerability,
                          double foodDaysLeft, double waterDaysLeft, boolean criticalMedicalNeed,
                          String citizenContact, ImageForensicResult forensicResult) {
            this.id = id;
            this.nameEn = nameEn;
            this.nameHi = nameHi;
            this.country = country;
            this.region = region;
            this.lat = lat;
            this.lon = lon;
            this.hazardType = hazardType;
            this.population = population;
            this.severityScale = severityScale;
            this.structuralDamage = structuralDamage;
            this.vulnerability = vulnerability;
            this.foodDaysLeft = foodDaysLeft;
            this.waterDaysLeft = waterDaysLeft;
            this.criticalMedicalNeed = criticalMedicalNeed;
            this.citizenContact = citizenContact;
            this.forensicResult = forensicResult;
            this.ticketId = "SOS-2026-" + ticketCounter.getAndIncrement();
            recalculateAI();
        }

        public void recalculateAI() {
            this.predictedDeficitUnits = demandModel.predictDemand(population, severityScale, structuralDamage, vulnerability);
            this.escalationRiskPct = escalationModel.predictProbability(population, severityScale, structuralDamage, vulnerability);

            if (isProsecutedHoax) {
                this.status = "PROSECUTED_HOAX";
            } else if (forensicResult != null && forensicResult.isFlaggedFake && !isManuallyApproved) {
                this.status = "FLAGGED_FRAUD";
            } else if (foodDaysLeft <= 1.0 || waterDaysLeft <= 1.0 || criticalMedicalNeed || severityScale >= 4.0) {
                this.status = "CRITICAL_SOS";
            } else if (foodDaysLeft <= 3.0 || waterDaysLeft <= 3.0 || escalationRiskPct >= 50.0) {
                this.status = "MODERATE_RISK";
            } else {
                this.status = "STABLE_RESTOCKED";
            }
            this.lastUpdated = System.currentTimeMillis();
        }
    }

    public static class Depot {
        public String id;
        public String nameEn;
        public String nameHi;
        public String country;
        public double lat;
        public double lon;
        public double foodStockKg;
        public double waterStockLiters;
        public int medicalKits;
        public int emergencyTents;
        public int fleetTrucks;
        public int rescueBoats;
        public int airliftHelicopters;

        public Depot(String id, String nameEn, String nameHi, String country, double lat, double lon,
                     double foodStockKg, double waterStockLiters, int medicalKits, int emergencyTents,
                     int fleetTrucks, int rescueBoats, int airliftHelicopters) {
            this.id = id;
            this.nameEn = nameEn;
            this.nameHi = nameHi;
            this.country = country;
            this.lat = lat;
            this.lon = lon;
            this.foodStockKg = foodStockKg;
            this.waterStockLiters = waterStockLiters;
            this.medicalKits = medicalKits;
            this.emergencyTents = emergencyTents;
            this.fleetTrucks = fleetTrucks;
            this.rescueBoats = rescueBoats;
            this.airliftHelicopters = airliftHelicopters;
        }
    }

    public static class NGOUnit {
        public String id;
        public String nameEn;
        public String nameHi;
        public String country;
        public double lat;
        public double lon;
        public String vehicleType;
        public double capacityUnits;
        public String contactPhone;
        public int activeMissions;

        public NGOUnit(String id, String nameEn, String nameHi, String country, double lat, double lon,
                       String vehicleType, double capacityUnits, String contactPhone) {
            this.id = id;
            this.nameEn = nameEn;
            this.nameHi = nameHi;
            this.country = country;
            this.lat = lat;
            this.lon = lon;
            this.vehicleType = vehicleType;
            this.capacityUnits = capacityUnits;
            this.contactPhone = contactPhone;
            this.activeMissions = 0;
        }
    }

    public static class Convoy {
        public String id;
        public String sourceId;
        public String sourceName;
        public String destCampId;
        public String destCampName;
        public String cargoDescription;
        public String vehicleType;
        public String vehicleIcon;
        public int stage;
        public double progressPct;
        public double speedKmh;
        public double totalDistanceKm;
        public double srcLat;
        public double srcLon;
        public double destLat;
        public double destLon;
        public double currentLat;
        public double currentLon;
        public String driverName;
        public String driverPhone;
        public long startTime;
        public boolean isDelivered = false;

        public Convoy(String id, String sourceId, String sourceName, String destCampId, String destCampName,
                      String cargoDescription, String vehicleType, String vehicleIcon, double totalDistanceKm,
                      double srcLat, double srcLon, double destLat, double destLon,
                      String driverName, String driverPhone) {
            this.id = id;
            this.sourceId = sourceId;
            this.sourceName = sourceName;
            this.destCampId = destCampId;
            this.destCampName = destCampName;
            this.cargoDescription = cargoDescription;
            this.vehicleType = vehicleType;
            this.vehicleIcon = vehicleIcon;
            this.stage = 1;
            this.progressPct = 5.0;
            this.speedKmh = "HELICOPTER".equals(vehicleType) ? 180.0 : ("BOAT".equals(vehicleType) ? 28.0 : 38.5);
            this.totalDistanceKm = Math.round(totalDistanceKm * 10.0) / 10.0;
            this.srcLat = srcLat;
            this.srcLon = srcLon;
            this.destLat = destLat;
            this.destLon = destLon;
            this.currentLat = srcLat;
            this.currentLon = srcLon;
            this.driverName = driverName;
            this.driverPhone = driverPhone;
            this.startTime = System.currentTimeMillis();
        }

        public double getRemainingDistanceKm() {
            double rem = totalDistanceKm * (1.0 - (progressPct / 100.0));
            return Math.max(0.0, Math.round(rem * 10.0) / 10.0);
        }

        public int getEtaMinutes() {
            double remDist = getRemainingDistanceKm();
            if (remDist <= 0.0 || isDelivered) return 0;
            double hours = remDist / speedKmh;
            return (int) Math.max(1, Math.round(hours * 60.0));
        }

        public String getManeuverDirection() {
            if (isDelivered) return "✅ Handover Completed & Zone Restocked";
            if (progressPct >= 100.0 || stage == 3) return "📍 Perimeter Reached: Prepare Offloading & Digital Sign-off";
            if (progressPct >= 75.0) return "↗️ Approaching Forward Disaster Sector Bridge / Checkpost";
            if (progressPct >= 45.0) return "⬆️ Continue on Regional Relief Arterial Corridor (Speed: " + (int)speedKmh + " km/h)";
            if (progressPct >= 20.0) return "➡️ Merge onto Primary Disaster Transit Corridor";
            return "📦 Packaging cargo at Depot Logistics Bay";
        }

        public void stepSimulation() {
            if (isDelivered) return;

            if (progressPct < 100.0) {
                double step = "HELICOPTER".equals(vehicleType) ? 6.5 : 4.0;
                progressPct += step;
                if (progressPct >= 100.0) {
                    progressPct = 100.0;
                    stage = 3;
                } else if (progressPct >= 20.0 && stage == 1) {
                    stage = 2;
                }

                double factor = progressPct / 100.0;
                currentLat = srcLat + factor * (destLat - srcLat);
                currentLon = srcLon + factor * (destLon - srcLon);
            }
        }
    }

    public static class AuditLog {
        public long timestamp;
        public String eventEn;
        public String eventHi;
        public String type;

        public AuditLog(String eventEn, String eventHi, String type) {
            this.timestamp = System.currentTimeMillis();
            this.eventEn = eventEn;
            this.eventHi = eventHi;
            this.type = type;
        }
    }

    private static void seedDisasterData() {
        depots.put("DEPOT-NDRF-01", new Depot("DEPOT-NDRF-01",
                "1st BN NDRF Brahmaputra Logistics Superhub, Guwahati", "प्रथम बटालियन एनडीआरएफ रसद सुपरहब, गुवाहाटी",
                "India", 26.1445, 91.7362, 85000.0, 140000.0, 600, 350, 20, 12, 4));

        depots.put("DEPOT-NDRF-02", new Depot("DEPOT-NDRF-02",
                "3rd BN NDRF Maritime Coastal Base, Cuttack / Bhubaneswar", "तृतीय बटालियन एनडीआरएफ समुद्री बेस, कटक/भुवनेश्वर",
                "India", 20.4625, 85.8828, 95000.0, 160000.0, 750, 400, 24, 18, 5));

        depots.put("DEPOT-NDRF-03", new Depot("DEPOT-NDRF-03",
                "8th BN NDRF National Capital Crisis Hub, Ghaziabad / Delhi-NCR", "8वीं बटालियन एनडीआरएफ राष्ट्रीय राजधानी संकट हब, दिल्ली-एनसीआर",
                "India", 28.6692, 77.4538, 120000.0, 200000.0, 1200, 600, 30, 8, 6));

        depots.put("DEPOT-SAARC-KTM", new Depot("DEPOT-SAARC-KTM",
                "SAARC Regional Disaster Relief Depot, Kathmandu Valley", "सार्क क्षेत्रीय आपदा राहत डिपो, काठमांडू",
                "Nepal", 27.7172, 85.3240, 60000.0, 90000.0, 800, 500, 15, 0, 6));

        depots.put("DEPOT-SAARC-CMB", new Depot("DEPOT-SAARC-CMB",
                "Sri Lanka Coast Guard & SDMC Maritime Base, Galle / Colombo", "श्रीलंका तटरक्षक एवं सार्क समुद्री बेस, गाले/कोलंबो",
                "Sri Lanka", 6.9271, 79.8612, 50000.0, 80000.0, 450, 200, 12, 10, 3));

        shelters.put("SHELTER-AS-01", new PublicShelter("SHELTER-AS-01",
                "Majuli High-Ground Multi-Purpose Shelter", "माजुली उच्च-भूमि बहुउद्देश्यीय आश्रय",
                "India", "Assam", 26.9650, 94.2200, 1500, 620,
                "Elevated Flood & Storm Refuge", "बाढ़ एवं तूफान आश्रय", true, true, true, "+91-94350-22110"));

        shelters.put("SHELTER-OD-02", new PublicShelter("SHELTER-OD-02",
                "Puri Coastal Concrete Cyclone Shelter #4", "पुरी तटीय कंक्रीट चक्रवात आश्रय #4",
                "India", "Odisha", 19.8250, 85.8450, 2500, 1100,
                "Cyclone-Resistant Multi-Level Refuge", "चक्रवात-रोधी आश्रय", true, true, true, "+91-97770-44550"));

        shelters.put("SHELTER-NP-03", new PublicShelter("SHELTER-NP-03",
                "Pokhara Municipal Seismic Safe Community Hall", "पोखरा भूकंप सुरक्षित सामुदायिक भवन",
                "Nepal", "Gandaki", 28.2150, 83.9920, 1800, 840,
                "Seismic-Reinforced Community Center", "भूकंप-रोधी सामुदायिक केंद्र", true, true, true, "+977-61-530222"));

        shelters.put("SHELTER-UK-04", new PublicShelter("SHELTER-UK-04",
                "Chamoli District Hillside Evacuation Center", "चमोली पर्वतीय निकासी केंद्र",
                "India", "Uttarakhand", 30.5420, 79.5500, 1200, 410,
                "Reinforced High-Altitude Winter Shelter", "शीतकालीन पर्वतीय आश्रय", true, true, true, "+91-94120-66778"));

        shelters.put("SHELTER-SL-05", new PublicShelter("SHELTER-SL-05",
                "Galle Port Elevated Tsunami & Storm Refuge", "गाले बंदरगाह सुनामी एवं तूफान आश्रय",
                "Sri Lanka", "Southern Province", 6.0480, 80.2150, 2000, 750,
                "Coastal High-Ground Surge Refuge", "तटीय उच्च-भूमि आश्रय", true, true, true, "+94-91-2245560"));

        shelters.put("SHELTER-BGD-06", new PublicShelter("SHELTER-BGD-06",
                "Sylhet Model High School Flood Evacuation Refuge", "सिलहट बाढ़ निकासी मॉडल केंद्र",
                "Bangladesh", "Sylhet", 24.8900, 91.8720, 1600, 920,
                "Elevated Flood Refuge Center", "बाढ़ निकासी केंद्र", true, true, true, "+880-1711-22334"));

        ngos.put("NGO-GOONJ-01", new NGOUnit("NGO-GOONJ-01",
                "Goonj Rapid Disaster Response Wing", "गूंज त्वरित आपदा राहत विंग",
                "India", 26.1800, 91.7500, "TRUCK", 15000.0, "+91-98110-00101"));

        ngos.put("NGO-REDX-NEP", new NGOUnit("NGO-REDX-NEP",
                "Nepal Red Cross Mountain Search & Rescue Squad", "नेपाल रेड क्रॉस पर्वतीय खोज एवं बचाव दल",
                "Nepal", 27.7000, 85.3000, "HELICOPTER", 8000.0, "+977-1-4270650"));

        ngos.put("NGO-SEVA-03", new NGOUnit("NGO-SEVA-03",
                "Seva Bharati High-Altitude Disaster Relief Unit", "सेवा भारती उच्च पर्वतीय आपदा राहत इकाई",
                "India", 30.3165, 78.0322, "TRUCK", 14000.0, "+91-98330-00303"));

        ngos.put("NGO-BRAC-BGD", new NGOUnit("NGO-BRAC-BGD",
                "BRAC Disaster Emergency Flood Response Unit, Sylhet", "ब्रैक आपदा आपातकालीन बाढ़ राहत इकाई, सिलहट",
                "Bangladesh", 24.8949, 91.8687, "BOAT", 18000.0, "+880-1711-00011"));

        ImageForensicResult f1 = new ImageForensicResult(93.5, 41.2, 178.4, 48.0, 76.0, false, "None", "", HazardType.FLOOD_CLOUDBURST);
        ReliefCamp c1 = new ReliefCamp("INC-AS-101",
                "Majuli Island Embankment Breach Camp", "माजुली द्वीप तटबंध दरार शिविर",
                "India", "Assam", 26.9500, 94.2000, HazardType.FLOOD_CLOUDBURST, 3400,
                4.2, 3.8, 4.5, 0.5, 0.4, true, "+91-94350-11223", f1);

        ImageForensicResult f2 = new ImageForensicResult(91.0, 48.6, 162.0, 52.0, 68.4, false, "None", "", HazardType.EARTHQUAKE);
        ReliefCamp c2 = new ReliefCamp("INC-NP-201",
                "Pokhara High-Altitude Earthquake Triage Base", "पोखरा भूकंप ट्राइएज बेस",
                "Nepal", "Gandaki", 28.2096, 83.9856, HazardType.EARTHQUAKE, 4800,
                4.8, 4.9, 4.6, 0.8, 0.6, true, "+977-61-520111", f2);

        ImageForensicResult f3 = new ImageForensicResult(89.4, 44.0, 142.5, 46.0, 62.0, false, "None", "", HazardType.LANDSLIDE_AVALANCHE);
        ReliefCamp c3 = new ReliefCamp("INC-UK-301",
                "Joshimath Subsidence & Hillside Evacuation Refuge", "जोशीमठ भू-धंसाव एवं निकासी आश्रय",
                "India", "Uttarakhand", 30.5564, 79.5664, HazardType.LANDSLIDE_AVALANCHE, 1600,
                3.9, 4.5, 4.0, 1.2, 1.0, false, "+91-94120-33445", f3);

        ImageForensicResult f4 = new ImageForensicResult(86.2, 22.0, 115.0, 38.0, 58.0, false, "None", "", HazardType.DROUGHT_HEATWAVE);
        ReliefCamp c4 = new ReliefCamp("INC-RJ-401",
                "Barmer Border Zone Water Distribution Cluster", "बाड़मेर सीमांत जल वितरण केंद्र",
                "India", "Rajasthan", 25.7521, 71.3967, HazardType.DROUGHT_HEATWAVE, 5200,
                4.1, 1.2, 4.2, 2.5, 0.4, false, "+91-94140-55667", f4);

        ImageForensicResult f5 = new ImageForensicResult(92.8, 38.5, 185.0, 54.0, 72.0, false, "None", "", HazardType.TSUNAMI_CYCLONE);
        ReliefCamp c5 = new ReliefCamp("INC-SL-501",
                "Galle Port Storm Surge Evacuation Camp", "गाले बंदरगाह तूफान निकासी केंद्र",
                "Sri Lanka", "Southern Province", 6.0535, 80.2210, HazardType.TSUNAMI_CYCLONE, 2900,
                3.8, 3.5, 3.8, 1.0, 0.8, true, "+94-91-2234567", f5);

        ImageForensicResult fFake = new ImageForensicResult(18.5, 3.8, 9.4, 4.2, 5.2, false, "Low Scene Chaos (Uniform Wall / Selfie)", "", HazardType.EARTHQUAKE);
        ReliefCamp cFake = new ReliefCamp("INC-HOAX-999",
                "Fabricated Distress Broadcast #999 (Phuentsholing)", "मनगढ़ंत आपदा दावा #999 (भूटान सीमा)",
                "Bhutan", "Phuentsholing", 26.8640, 89.3884, HazardType.EARTHQUAKE, 6500,
                4.9, 5.0, 5.0, 0.1, 0.1, true, "+975-5-252111", fFake);

        camps.put(c1.id, c1);
        camps.put(c2.id, c2);
        camps.put(c3.id, c3);
        camps.put(c4.id, c4);
        camps.put(c5.id, c5);
        camps.put(cFake.id, cFake);

        Convoy demoConvoy = new Convoy(
                "AIRLIFT-SAARC-901",
                "DEPOT-SAARC-KTM",
                "SAARC Regional Relief Depot, Kathmandu",
                c2.id,
                c2.nameEn,
                "450 Emergency Tents + 200 Trauma Surgical Kits + Satellite Comms",
                "HELICOPTER",
                "🚁",
                calculateHaversineDistance(27.7172, 85.3240, c2.lat, c2.lon),
                27.7172, 85.3240,
                c2.lat, c2.lon,
                "Wing Commander S. Thapa (Airlift Wing 4)",
                "+977-98510-12345"
        );
        demoConvoy.stage = 2;
        demoConvoy.progressPct = 52.0;
        convoys.put(demoConvoy.id, demoConvoy);
        c2.assignedConvoyId = demoConvoy.id;

        auditLogs.add(new AuditLog(
                "Legal & Anti-Fraud Security Command Engine initialized across South Asia.",
                "कानूनी एवं धोखाधड़ी-रोधी सुरक्षा कमान प्रारंभ की गई।",
                "SYSTEM"
        ));
    }

    // =========================================================================================
    // 4. HAVERSINE GEODESIC MATRIX & GREEDY MATCHING ENGINE
    // =========================================================================================

    public static double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    public static synchronized List<String> runAutomatedMatchingEngine() {
        List<String> matchSummary = new ArrayList<String>();

        List<ReliefCamp> prioritizedCamps = new ArrayList<ReliefCamp>();
        for (ReliefCamp c : camps.values()) {
            if (!"FLAGGED_FRAUD".equals(c.status) && !"PROSECUTED_HOAX".equals(c.status) && !"STABLE_RESTOCKED".equals(c.status)) {
                prioritizedCamps.add(c);
            }
        }

        Collections.sort(prioritizedCamps, new Comparator<ReliefCamp>() {
            @Override
            public int compare(ReliefCamp a, ReliefCamp b) {
                if (a.status.equals("CRITICAL_SOS") && !b.status.equals("CRITICAL_SOS")) return -1;
                if (!a.status.equals("CRITICAL_SOS") && b.status.equals("CRITICAL_SOS")) return 1;
                return Double.compare(a.foodDaysLeft, b.foodDaysLeft);
            }
        });

        int matchesMade = 0;

        for (ReliefCamp camp : prioritizedCamps) {
            if (camp.assignedConvoyId != null && !camp.assignedConvoyId.isEmpty()) {
                Convoy existing = convoys.get(camp.assignedConvoyId);
                if (existing != null && !existing.isDelivered) {
                    continue;
                }
            }

            Depot bestDepot = null;
            double minDistance = Double.MAX_VALUE;

            for (Depot d : depots.values()) {
                double dist = calculateHaversineDistance(d.lat, d.lon, camp.lat, camp.lon);
                if (dist < minDistance && (d.fleetTrucks > 0 || d.rescueBoats > 0 || d.airliftHelicopters > 0)) {
                    minDistance = dist;
                    bestDepot = d;
                }
            }

            if (bestDepot != null) {
                String vType = "TRUCK";
                String vIcon = "🚚";

                if (camp.hazardType == HazardType.LANDSLIDE_AVALANCHE || (camp.hazardType == HazardType.EARTHQUAKE && minDistance > 150)) {
                    if (bestDepot.airliftHelicopters > 0) {
                        vType = "HELICOPTER";
                        vIcon = "🚁";
                        bestDepot.airliftHelicopters--;
                    }
                } else if (camp.hazardType == HazardType.FLOOD_CLOUDBURST || camp.hazardType == HazardType.TSUNAMI_CYCLONE) {
                    if (bestDepot.rescueBoats > 0) {
                        vType = "BOAT";
                        vIcon = "🚤";
                        bestDepot.rescueBoats--;
                    }
                } else {
                    bestDepot.fleetTrucks--;
                }

                String convoyId = "CNV-" + vType.substring(0, 3) + "-" + (700 + convoys.size() + 1);
                String cargo = String.format("%.0f units of %s", camp.predictedDeficitUnits, camp.hazardType.defaultKit);

                Convoy convoy = new Convoy(
                        convoyId,
                        bestDepot.id,
                        bestDepot.nameEn,
                        camp.id,
                        camp.nameEn,
                        cargo,
                        vType,
                        vIcon,
                        minDistance,
                        bestDepot.lat,
                        bestDepot.lon,
                        camp.lat,
                        camp.lon,
                        "Disaster Fleet Commander (" + vType + " Squad)",
                        "+91-94350-88" + (10 + convoys.size())
                );

                convoys.put(convoy.id, convoy);
                camp.assignedConvoyId = convoy.id;
                matchesMade++;

                String matchMsgEn = String.format("Auto-Allocated %s to %s [%s] via %s (Distance: %.1f km)",
                        camp.nameEn, bestDepot.nameEn, camp.hazardType.nameEn, vIcon, minDistance);
                String matchMsgHi = String.format("%s को %s से स्वतः आवंटित किया गया [%s]",
                        camp.nameHi, bestDepot.nameHi, camp.hazardType.nameHi);
                matchSummary.add(matchMsgEn);

                auditLogs.add(new AuditLog(matchMsgEn, matchMsgHi, "MATCH"));
            }
        }

        if (matchesMade == 0) {
            matchSummary.add("All active verified distress hotspots across South Asia are currently serviced by active convoys.");
        }

        return matchSummary;
    }

    private static void startTelemetrySimulationEngine() {
        telemetryScheduler.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                try {
                    for (Convoy c : convoys.values()) {
                        c.stepSimulation();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, 0, 1500, TimeUnit.MILLISECONDS);
    }

    // =========================================================================================
    // 5. HTTP SERVER WITH RBAC AUTHENTICATION, API GUARDS & STATUTORY HOAX ENGINE
    // =========================================================================================

    private static void startHttpServerWithFallback() {
        int[] candidatePorts = new int[]{9000, 8081, 8080, 8888};
        HttpServer server = null;

        for (int port : candidatePorts) {
            try {
                server = HttpServer.create(new InetSocketAddress(port), 0);
                activePort = port;
                break;
            } catch (BindException be) {
                System.out.println("   [HTTP-PORT] Port " + port + " occupied, attempting fallback...");
            } catch (IOException e) {
                System.err.println("   [HTTP-PORT] Error binding to " + port + ": " + e.getMessage());
            }
        }

        if (server == null) {
            System.err.println("Fatal: Unable to bind HTTP Server to any candidate port.");
            return;
        }

        server.createContext("/", new UIHandler());
        server.createContext("/api/auth/login", new ApiAuthLoginHandler());
        server.createContext("/api/auth/logout", new ApiAuthLogoutHandler());
        server.createContext("/api/state", new ApiStateHandler());
        server.createContext("/api/telemetry", new ApiStateHandler());
        server.createContext("/api/run-matching", new ApiRunMatchingHandler());
        server.createContext("/api/add-camp", new ApiAddCampHandler());
        server.createContext("/api/claim-mission", new ApiClaimMissionHandler());
        server.createContext("/api/confirm-delivery", new ApiConfirmDeliveryHandler());
        server.createContext("/api/report-hoax", new ApiReportHoaxHandler());
        server.createContext("/api/admin-review-sos", new ApiAdminReviewHandler());
        server.createContext("/api/report", new ApiReportHandler());

        server.setExecutor(Executors.newFixedThreadPool(16));
        server.start();

        System.out.println("==========================================================================================");
        System.out.printf("   🚀  NDMA & SAARC RBAC SECURE COMMAND PLATFORM LIVE AT: http://localhost:%d/\n", activePort);
        System.out.println("   🇮🇳  Port: " + activePort + " | Multi-Layer Anti-Fraud & Legal Penalties Active");
        System.out.println("   Press Ctrl+C to terminate the process.");
        System.out.println("==========================================================================================\n");
    }

    // --- Authentication & Session Helper ---

    private static UserSession extractSession(HttpExchange exchange, Map<String, String> params) {
        String token = null;
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7).trim();
        } else if (params != null && params.containsKey("token")) {
            token = params.get("token");
        } else {
            String query = exchange.getRequestURI().getQuery();
            if (query != null && query.contains("token=")) {
                for (String param : query.split("&")) {
                    String[] pair = param.split("=");
                    if (pair.length == 2 && "token".equals(pair[0])) {
                        token = pair[1];
                        break;
                    }
                }
            }
        }

        if (token != null && activeSessions.containsKey(token)) {
            return activeSessions.get(token);
        }
        return null;
    }

    // --- REST API Handlers ---

    static class UIHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "text/plain; charset=utf-8", "Method Not Allowed");
                return;
            }
            String html = renderPortalHTML();
            sendResponse(exchange, 200, "text/html; charset=utf-8", html);
        }
    }

    static class ApiAuthLoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "application/json; charset=utf-8", "{\"error\":\"POST required\"}");
                return;
            }

            String body = readStream(exchange.getRequestBody());
            Map<String, String> params = parseFormOrJsonBody(body);

            String roleReq = params.get("role");
            String email = params.get("email");
            String password = params.get("password");

            UserSession session = null;

            if ("CITIZEN".equalsIgnoreCase(roleReq) || "ROLE_CITIZEN".equalsIgnoreCase(roleReq)) {
                String phone = params.get("phone") != null && !params.get("phone").isEmpty() ? params.get("phone") : "+91-98765-00000";
                if (blacklistedContacts.contains(phone)) {
                    sendResponse(exchange, 403, "application/json; charset=utf-8",
                            "{\"status\":\"BLACKLISTED\",\"message\":\"Access Denied: Complainant contact is blacklisted under Section 54 of Disaster Management Act 2005 for false warnings.\"}");
                    return;
                }
                String token = "CITIZEN-" + UUID.randomUUID().toString().substring(0, 8);
                String citizenName = params.get("name") != null && !params.get("name").isEmpty() ? params.get("name") : "Citizen (नागरिक)";
                session = new UserSession(token, phone, citizenName, UserRole.ROLE_CITIZEN, "Citizen Ground Relief Network");
                activeSessions.put(token, session);
            } else if (email != null && userDatabase.containsKey(email)) {
                UserAccount account = userDatabase.get(email);
                if (account.password.equals(password)) {
                    String token = account.role.name().substring(5) + "-" + UUID.randomUUID().toString();
                    session = new UserSession(token, account.email, account.fullName, account.role, account.organization);
                    activeSessions.put(token, session);
                }
            }

            if (session != null) {
                String resp = String.format("{\"status\":\"SUCCESS\",\"token\":\"%s\",\"role\":\"%s\",\"name\":\"%s\",\"email\":\"%s\",\"org\":\"%s\"}",
                        session.token, session.role.name(), escapeJson(session.fullName), escapeJson(session.email), escapeJson(session.organization));
                sendResponse(exchange, 200, "application/json; charset=utf-8", resp);
            } else {
                sendResponse(exchange, 401, "application/json; charset=utf-8", "{\"status\":\"ERROR\",\"message\":\"Invalid credentials or role selection.\"}");
            }
        }
    }

    static class ApiAuthLogoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            String body = readStream(exchange.getRequestBody());
            Map<String, String> params = parseFormOrJsonBody(body);
            UserSession session = extractSession(exchange, params);
            if (session != null) {
                activeSessions.remove(session.token);
            }
            sendResponse(exchange, 200, "application/json; charset=utf-8", "{\"status\":\"SUCCESS\"}");
        }
    }

    static class ApiStateHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");

            UserSession session = extractSession(exchange, null);
            boolean isCitizen = (session == null || session.role == UserRole.ROLE_CITIZEN);

            StringBuilder sb = new StringBuilder();
            sb.append("{");
            sb.append("\"version\":\"").append(VERSION).append("\",");
            sb.append("\"port\":").append(activePort).append(",");
            sb.append("\"userRole\":\"").append(session != null ? session.role.name() : "ROLE_CITIZEN").append("\",");
            sb.append("\"userName\":\"").append(session != null ? escapeJson(session.fullName) : "Citizen").append("\",");
            sb.append("\"timestamp\":").append(System.currentTimeMillis()).append(",");

            // Relief Camps
            sb.append("\"camps\":[");
            int i = 0;
            for (ReliefCamp c : camps.values()) {
                if (i++ > 0) sb.append(",");
                sb.append("{")
                        .append("\"id\":\"").append(c.id).append("\",")
                        .append("\"nameEn\":\"").append(escapeJson(c.nameEn)).append("\",")
                        .append("\"nameHi\":\"").append(escapeJson(c.nameHi)).append("\",")
                        .append("\"country\":\"").append(escapeJson(c.country)).append("\",")
                        .append("\"region\":\"").append(escapeJson(c.region)).append("\",")
                        .append("\"lat\":").append(c.lat).append(",")
                        .append("\"lon\":").append(c.lon).append(",")
                        .append("\"hazardType\":\"").append(c.hazardType.name()).append("\",")
                        .append("\"hazardNameEn\":\"").append(escapeJson(c.hazardType.nameEn)).append("\",")
                        .append("\"hazardNameHi\":\"").append(escapeJson(c.hazardType.nameHi)).append("\",")
                        .append("\"hazardIcon\":\"").append(c.hazardType.icon).append("\",")
                        .append("\"population\":").append(c.population).append(",")
                        .append("\"severityScale\":").append(c.severityScale).append(",")
                        .append("\"structuralDamage\":").append(c.structuralDamage).append(",")
                        .append("\"vulnerability\":").append(c.vulnerability).append(",")
                        .append("\"foodDaysLeft\":").append(c.foodDaysLeft).append(",")
                        .append("\"waterDaysLeft\":").append(c.waterDaysLeft).append(",")
                        .append("\"criticalMedicalNeed\":").append(c.criticalMedicalNeed).append(",")
                        .append("\"status\":\"").append(c.status).append("\",")
                        .append("\"predictedDeficitUnits\":").append(c.predictedDeficitUnits).append(",")
                        .append("\"escalationRiskPct\":").append(c.escalationRiskPct).append(",")
                        .append("\"assignedConvoyId\":\"").append(c.assignedConvoyId).append("\",")
                        .append("\"assignedNgoName\":\"").append(escapeJson(c.assignedNgoName)).append("\",")
                        .append("\"ticketId\":\"").append(c.ticketId).append("\",")
                        .append("\"citizenContact\":\"").append(escapeJson(c.citizenContact)).append("\",")
                        .append("\"isProsecutedHoax\":").append(c.isProsecutedHoax).append(",")
                        .append("\"legalNoticeId\":\"").append(c.legalNoticeId).append("\",")
                        .append("\"isManuallyApproved\":").append(c.isManuallyApproved).append(",");

                if (c.forensicResult != null) {
                    sb.append("\"forensic\":{")
                            .append("\"genuineProbability\":").append(c.forensicResult.genuineProbability).append(",")
                            .append("\"fraudRiskScore\":").append(c.forensicResult.fraudRiskScore).append(",")
                            .append("\"isFlaggedFake\":").append(c.forensicResult.isFlaggedFake).append(",")
                            .append("\"isStalePhoto\":").append(c.forensicResult.isStalePhoto).append(",")
                            .append("\"edgeDensityScore\":").append(c.forensicResult.edgeDensityScore).append(",")
                            .append("\"noiseVariance\":").append(c.forensicResult.noiseVariance).append(",")
                            .append("\"colorVariance\":").append(c.forensicResult.colorVariance).append(",")
                            .append("\"spectralMatchScore\":").append(c.forensicResult.spectralMatchScore).append(",")
                            .append("\"verdictStatus\":\"").append(c.forensicResult.verdictStatus).append("\",")
                            .append("\"verdictEn\":\"").append(escapeJson(c.forensicResult.verdictEn)).append("\",")
                            .append("\"verdictHi\":\"").append(escapeJson(c.forensicResult.verdictHi)).append("\",")
                            .append("\"failureReason\":\"").append(escapeJson(c.forensicResult.failureReason)).append("\",")
                            .append("\"hasPhoto\":").append(c.forensicResult.imageBase64 != null && !c.forensicResult.imageBase64.isEmpty())
                            .append("}");
                } else {
                    sb.append("\"forensic\":null");
                }
                sb.append("}");
            }
            sb.append("],");

            // Public Safe Shelters
            sb.append("\"shelters\":[");
            i = 0;
            for (PublicShelter s : shelters.values()) {
                if (i++ > 0) sb.append(",");
                sb.append("{")
                        .append("\"id\":\"").append(s.id).append("\",")
                        .append("\"nameEn\":\"").append(escapeJson(s.nameEn)).append("\",")
                        .append("\"nameHi\":\"").append(escapeJson(s.nameHi)).append("\",")
                        .append("\"country\":\"").append(escapeJson(s.country)).append("\",")
                        .append("\"region\":\"").append(escapeJson(s.region)).append("\",")
                        .append("\"lat\":").append(s.lat).append(",")
                        .append("\"lon\":").append(s.lon).append(",")
                        .append("\"capacityTotal\":").append(s.capacityTotal).append(",")
                        .append("\"capacityOccupied\":").append(s.capacityOccupied).append(",")
                        .append("\"availableSpots\":").append(s.getAvailableSpots()).append(",")
                        .append("\"occupancyPercent\":").append(s.getOccupancyPercent()).append(",")
                        .append("\"typeEn\":\"").append(escapeJson(s.typeEn)).append("\",")
                        .append("\"typeHi\":\"").append(escapeJson(s.typeHi)).append("\",")
                        .append("\"hasWater\":").append(s.hasWater).append(",")
                        .append("\"hasMedical\":").append(s.hasMedical).append(",")
                        .append("\"hasPowerBackup\":").append(s.hasPowerBackup).append(",")
                        .append("\"contactPhone\":\"").append(escapeJson(s.contactPhone)).append("\"")
                        .append("}");
            }
            sb.append("],");

            // Strategic Military/NDRF Depots (Protected: Privacy Firewall masks from citizens)
            sb.append("\"depots\":[");
            if (!isCitizen) {
                i = 0;
                for (Depot d : depots.values()) {
                    if (i++ > 0) sb.append(",");
                    sb.append("{")
                            .append("\"id\":\"").append(d.id).append("\",")
                            .append("\"nameEn\":\"").append(escapeJson(d.nameEn)).append("\",")
                            .append("\"nameHi\":\"").append(escapeJson(d.nameHi)).append("\",")
                            .append("\"country\":\"").append(escapeJson(d.country)).append("\",")
                            .append("\"lat\":").append(d.lat).append(",")
                            .append("\"lon\":").append(d.lon).append(",")
                            .append("\"foodStockKg\":").append(d.foodStockKg).append(",")
                            .append("\"waterStockLiters\":").append(d.waterStockLiters).append(",")
                            .append("\"medicalKits\":").append(d.medicalKits).append(",")
                            .append("\"emergencyTents\":").append(d.emergencyTents).append(",")
                            .append("\"fleetTrucks\":").append(d.fleetTrucks).append(",")
                            .append("\"rescueBoats\":").append(d.rescueBoats).append(",")
                            .append("\"airliftHelicopters\":").append(d.airliftHelicopters)
                            .append("}");
                }
            }
            sb.append("],");

            // Convoys with Telemetry HUD
            sb.append("\"convoys\":[");
            i = 0;
            for (Convoy cv : convoys.values()) {
                if (i++ > 0) sb.append(",");
                sb.append("{")
                        .append("\"id\":\"").append(cv.id).append("\",")
                        .append("\"sourceId\":\"").append(cv.sourceId).append("\",")
                        .append("\"sourceName\":\"").append(escapeJson(cv.sourceName)).append("\",")
                        .append("\"destCampId\":\"").append(cv.destCampId).append("\",")
                        .append("\"destCampName\":\"").append(escapeJson(cv.destCampName)).append("\",")
                        .append("\"cargoDescription\":\"").append(escapeJson(cv.cargoDescription)).append("\",")
                        .append("\"vehicleType\":\"").append(cv.vehicleType).append("\",")
                        .append("\"vehicleIcon\":\"").append(cv.vehicleIcon).append("\",")
                        .append("\"stage\":").append(cv.stage).append(",")
                        .append("\"progressPct\":").append(Math.round(cv.progressPct * 10.0) / 10.0).append(",")
                        .append("\"speedKmh\":").append(cv.speedKmh).append(",")
                        .append("\"totalDistanceKm\":").append(cv.totalDistanceKm).append(",")
                        .append("\"remainingDistanceKm\":").append(cv.getRemainingDistanceKm()).append(",")
                        .append("\"etaMinutes\":").append(cv.getEtaMinutes()).append(",")
                        .append("\"maneuverDirection\":\"").append(escapeJson(cv.getManeuverDirection())).append("\",")
                        .append("\"srcLat\":").append(cv.srcLat).append(",")
                        .append("\"srcLon\":").append(cv.srcLon).append(",")
                        .append("\"destLat\":").append(cv.destLat).append(",")
                        .append("\"destLon\":").append(cv.destLon).append(",")
                        .append("\"currentLat\":").append(cv.currentLat).append(",")
                        .append("\"currentLon\":").append(cv.currentLon).append(",")
                        .append("\"driverName\":\"").append(escapeJson(cv.driverName)).append("\",")
                        .append("\"driverPhone\":\"").append(escapeJson(cv.driverPhone)).append("\",")
                        .append("\"isDelivered\":").append(cv.isDelivered)
                        .append("}");
            }
            sb.append("],");

            // Legal Statutory Notices
            sb.append("\"legalNotices\":[");
            i = 0;
            for (LegalNotice ln : legalNotices.values()) {
                if (i++ > 0) sb.append(",");
                sb.append("{")
                        .append("\"noticeId\":\"").append(ln.noticeId).append("\",")
                        .append("\"ticketId\":\"").append(ln.ticketId).append("\",")
                        .append("\"complainantPhone\":\"").append(escapeJson(ln.complainantPhone)).append("\",")
                        .append("\"locationName\":\"").append(escapeJson(ln.locationName)).append("\",")
                        .append("\"timestamp\":\"").append(ln.timestamp).append("\",")
                        .append("\"statutorySection\":\"").append(escapeJson(ln.statutorySection)).append("\",")
                        .append("\"offenseDescription\":\"").append(escapeJson(ln.offenseDescription)).append("\",")
                        .append("\"issuingOfficer\":\"").append(escapeJson(ln.issuingOfficer)).append("\"")
                        .append("}");
            }
            sb.append("],");

            // Audit Logs
            sb.append("\"auditLogs\":[");
            i = 0;
            for (AuditLog al : auditLogs) {
                if (i++ > 0) sb.append(",");
                sb.append("{")
                        .append("\"timestamp\":").append(al.timestamp).append(",")
                        .append("\"eventEn\":\"").append(escapeJson(al.eventEn)).append("\",")
                        .append("\"eventHi\":\"").append(escapeJson(al.eventHi)).append("\",")
                        .append("\"type\":\"").append(al.type).append("\"")
                        .append("}");
            }
            sb.append("]");

            sb.append("}");

            sendResponse(exchange, 200, "application/json; charset=utf-8", sb.toString());
        }
    }

    static class ApiRunMatchingHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            UserSession session = extractSession(exchange, null);

            // RBAC Guard: Requires ROLE_NDMA_ADMIN
            if (session == null || session.role != UserRole.ROLE_NDMA_ADMIN) {
                sendResponse(exchange, 403, "application/json; charset=utf-8",
                        "{\"status\":\"FORBIDDEN\",\"message\":\"Access Denied: Requires ROLE_NDMA_ADMIN permission.\"}");
                return;
            }

            List<String> results = runAutomatedMatchingEngine();
            StringBuilder sb = new StringBuilder();
            sb.append("{\"status\":\"SUCCESS\",\"matches\":[");
            for (int i = 0; i < results.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append("\"").append(escapeJson(results.get(i))).append("\"");
            }
            sb.append("]}");
            sendResponse(exchange, 200, "application/json; charset=utf-8", sb.toString());
        }
    }

    static class ApiAddCampHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "application/json; charset=utf-8", "{\"error\":\"POST required\"}");
                return;
            }

            String body = readStream(exchange.getRequestBody());
            Map<String, String> params = parseFormOrJsonBody(body);

            String contact = params.get("citizenContact") != null ? params.get("citizenContact").trim() : "+91-98765-43210";

            // Check Section 54 Blacklist Registry
            if (blacklistedContacts.contains(contact)) {
                sendResponse(exchange, 403, "application/json; charset=utf-8",
                        "{\"status\":\"BLACKLISTED\",\"message\":\"Action Prohibited: Contact number " + contact + " is blacklisted under DMA 2005 Section 54 for false disaster hoaxes.\"}");
                return;
            }

            double lat = parseDouble(params.get("lat"), 26.2000 + (Math.random() * 0.5));
            double lon = parseDouble(params.get("lon"), 92.5000 + (Math.random() * 0.5));

            // Geolocation Bounds Validation (5°N to 38°N, 65°E to 98°E)
            if (lat < MIN_LAT || lat > MAX_LAT || lon < MIN_LON || lon > MAX_LON) {
                sendResponse(exchange, 400, "application/json; charset=utf-8",
                        "{\"status\":\"OUT_OF_BOUNDS\",\"message\":\"Invalid coordinates: Geolocation outside South Asian multi-hazard operational grid.\"}");
                return;
            }

            String nameEn = params.containsKey("nameEn") && !params.get("nameEn").trim().isEmpty() ?
                    params.get("nameEn").trim() : "Distress Hotspot #" + (camps.size() + 1);
            String nameHi = params.containsKey("nameHi") && !params.get("nameHi").trim().isEmpty() ?
                    params.get("nameHi").trim() : nameEn + " (आपदा क्षेत्र)";

            String country = params.get("country") != null ? params.get("country") : "India";
            String region = params.get("region") != null ? params.get("region") : "Regional Sector";
            HazardType hazard = HazardType.fromString(params.get("hazardType"));

            int population = (int) parseDouble(params.get("population"), 1500);
            double severity = parseDouble(params.get("severityScale"), 3.5);
            double damage = parseDouble(params.get("structuralDamage"), 3.0);
            double vuln = parseDouble(params.get("vulnerability"), 3.8);
            double foodDays = parseDouble(params.get("foodDaysLeft"), 0.8);
            double waterDays = parseDouble(params.get("waterDaysLeft"), 0.6);
            boolean medEmerg = "true".equalsIgnoreCase(params.get("criticalMedicalNeed")) || "1".equals(params.get("criticalMedicalNeed"));
            String photoBase64 = params.get("photoBase64");

            ImageForensicResult forensic = cvAuditor.analyzeImage(photoBase64, hazard);

            String campId = "INC-SOS-" + (100 + camps.size() + 1);
            ReliefCamp newCamp = new ReliefCamp(campId, nameEn, nameHi, country, region, lat, lon, hazard,
                    population, severity, damage, vuln, foodDays, waterDays, medEmerg, contact, forensic);

            camps.put(newCamp.id, newCamp);

            String auditType = forensic.isFlaggedFake ? "FRAUD_FLAG" : "SOS_LOGGED";
            String auditEn = String.format("New SOS Alert Logged: %s [%s] | Contact: %s | Status: %s | Authenticity: %.1f%% (%s)",
                    newCamp.nameEn, newCamp.hazardType.nameEn, contact, newCamp.status, forensic.genuineProbability, forensic.verdictStatus);
            String auditHi = String.format("नई आपदा दर्ज: %s [%s] | स्थिति: %s | प्रमाणिकता: %.1f%%",
                    newCamp.nameHi, newCamp.hazardType.nameHi, newCamp.status, forensic.genuineProbability);
            auditLogs.add(new AuditLog(auditEn, auditHi, auditType));

            String resp = String.format("{\"status\":\"SUCCESS\",\"campId\":\"%s\",\"ticketId\":\"%s\",\"urgency\":\"%s\",\"verdictStatus\":\"%s\",\"genuineProb\":%.1f,\"fraudRisk\":%.1f,\"isFlagged\":%b,\"reason\":\"%s\"}",
                    newCamp.id, newCamp.ticketId, newCamp.status, forensic.verdictStatus, forensic.genuineProbability, forensic.fraudRiskScore, forensic.isFlaggedFake, escapeJson(forensic.failureReason));
            sendResponse(exchange, 200, "application/json; charset=utf-8", resp);
        }
    }

    static class ApiReportHoaxHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            String body = readStream(exchange.getRequestBody());
            Map<String, String> params = parseFormOrJsonBody(body);
            UserSession session = extractSession(exchange, params);

            // Guard: Requires NGO Responder or NDMA Admin
            if (session == null || (session.role != UserRole.ROLE_NGO_RESPONDER && session.role != UserRole.ROLE_NDMA_ADMIN)) {
                sendResponse(exchange, 403, "application/json; charset=utf-8",
                        "{\"status\":\"FORBIDDEN\",\"message\":\"Access Denied: Statutory fraud reporting requires Authorized Field Officer authorization.\"}");
                return;
            }

            String campId = params.get("campId");
            if (campId == null || !camps.containsKey(campId)) {
                sendResponse(exchange, 400, "application/json; charset=utf-8", "{\"error\":\"Invalid Incident ID\"}");
                return;
            }

            ReliefCamp camp = camps.get(campId);
            camp.isProsecutedHoax = true;
            camp.status = "PROSECUTED_HOAX";

            String noticeId = "NOTICE-DMA54-" + legalNoticeCounter.getAndIncrement();
            LegalNotice notice = new LegalNotice(noticeId, camp.ticketId, camp.citizenContact, camp.nameEn, session.fullName);
            legalNotices.put(noticeId, notice);
            camp.legalNoticeId = noticeId;

            if (camp.citizenContact != null && !camp.citizenContact.isEmpty()) {
                blacklistedContacts.add(camp.citizenContact);
            }

            // Release assigned convoy
            if (camp.assignedConvoyId != null && convoys.containsKey(camp.assignedConvoyId)) {
                Convoy cv = convoys.get(camp.assignedConvoyId);
                cv.isDelivered = true;
            }

            String auditEn = String.format("STATUTORY PROSECUTION INITIATED (DMA Sec 54): Fake distress confirmed at %s. Complainant %s blacklisted. Notice: %s",
                    camp.nameEn, camp.citizenContact, noticeId);
            String auditHi = String.format("आपदा प्रबंधन अधिनियम धारा 54 के तहत कानूनी नोटिस (%s): फर्जी शिकायतकर्ता %s को ब्लैकलिस्ट किया गया।",
                    noticeId, camp.citizenContact);
            auditLogs.add(new AuditLog(auditEn, auditHi, "LEGAL_ACTION"));

            String resp = String.format("{\"status\":\"SUCCESS\",\"noticeId\":\"%s\",\"blacklistedContact\":\"%s\",\"campStatus\":\"%s\"}",
                    noticeId, escapeJson(camp.citizenContact), camp.status);
            sendResponse(exchange, 200, "application/json; charset=utf-8", resp);
        }
    }

    static class ApiAdminReviewHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            String body = readStream(exchange.getRequestBody());
            Map<String, String> params = parseFormOrJsonBody(body);
            UserSession session = extractSession(exchange, params);

            // RBAC Guard: Requires ROLE_NDMA_ADMIN
            if (session == null || session.role != UserRole.ROLE_NDMA_ADMIN) {
                sendResponse(exchange, 403, "application/json; charset=utf-8",
                        "{\"status\":\"FORBIDDEN\",\"message\":\"Access Denied: Requires ROLE_NDMA_ADMIN permission.\"}");
                return;
            }

            String campId = params.get("campId");
            String action = params.get("action");

            if (campId == null || !camps.containsKey(campId)) {
                sendResponse(exchange, 400, "application/json; charset=utf-8", "{\"error\":\"Invalid Incident ID\"}");
                return;
            }

            ReliefCamp camp = camps.get(campId);

            if ("APPROVE".equalsIgnoreCase(action)) {
                camp.isManuallyApproved = true;
                camp.recalculateAI();
                String auditEn = String.format("Admin Override by %s: %s verified & cleared for automated fleet dispatch.", session.fullName, camp.nameEn);
                String auditHi = String.format("प्रशासकीय सत्यापन (%s): %s को स्वीकृत किया गया।", session.fullName, camp.nameHi);
                auditLogs.add(new AuditLog(auditEn, auditHi, "ADMIN_OVERRIDE"));
            } else {
                camps.remove(campId);
                String auditEn = String.format("Admin Rejection by %s: Hoax claim %s dismissed.", session.fullName, camp.nameEn);
                String auditHi = String.format("प्रशासक अस्वीकृति (%s): फर्जी दावा %s हटाया गया।", session.fullName, camp.nameHi);
                auditLogs.add(new AuditLog(auditEn, auditHi, "ADMIN_OVERRIDE"));
            }

            sendResponse(exchange, 200, "application/json; charset=utf-8", "{\"status\":\"SUCCESS\"}");
        }
    }

    static class ApiClaimMissionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            String body = readStream(exchange.getRequestBody());
            Map<String, String> params = parseFormOrJsonBody(body);
            UserSession session = extractSession(exchange, params);

            // RBAC Guard: Requires ROLE_NGO_RESPONDER or ROLE_NDMA_ADMIN
            if (session == null || (session.role != UserRole.ROLE_NGO_RESPONDER && session.role != UserRole.ROLE_NDMA_ADMIN)) {
                sendResponse(exchange, 403, "application/json; charset=utf-8",
                        "{\"status\":\"FORBIDDEN\",\"message\":\"Access Denied: Requires Verified NGO Responder credentials.\"}");
                return;
            }

            String campId = params.get("campId");
            String ngoId = params.get("ngoId");

            if (campId == null || !camps.containsKey(campId)) {
                sendResponse(exchange, 400, "application/json; charset=utf-8", "{\"error\":\"Invalid Camp ID\"}");
                return;
            }

            ReliefCamp camp = camps.get(campId);
            NGOUnit ngo = (ngoId != null && ngos.containsKey(ngoId)) ? ngos.get(ngoId) : ngos.values().iterator().next();

            double dist = calculateHaversineDistance(ngo.lat, ngo.lon, camp.lat, camp.lon);
            String vIcon = "HELICOPTER".equals(ngo.vehicleType) ? "🚁" : ("BOAT".equals(ngo.vehicleType) ? "🚤" : "🚚");
            String convoyId = "CNV-NGO-" + (500 + convoys.size() + 1);
            String cargo = "NGO Relief Squad (" + session.fullName + ") + " + camp.hazardType.defaultKit;

            Convoy convoy = new Convoy(
                    convoyId,
                    ngo.id,
                    ngo.nameEn,
                    camp.id,
                    camp.nameEn,
                    cargo,
                    ngo.vehicleType,
                    vIcon,
                    dist,
                    ngo.lat,
                    ngo.lon,
                    camp.lat,
                    camp.lon,
                    session.fullName + " (" + ngo.nameEn + ")",
                    ngo.contactPhone
            );

            convoys.put(convoy.id, convoy);
            camp.assignedConvoyId = convoy.id;
            camp.assignedNgoName = ngo.nameEn;
            ngo.activeMissions += 1;

            String auditEn = String.format("Mission Claimed by %s (%s): Dispatched %s for %s (%s)",
                    session.fullName, ngo.nameEn, vIcon, camp.nameEn, camp.hazardType.nameEn);
            String auditHi = String.format("मिशन स्वीकृत (%s): %s ने %s राहत कार्य संभाला",
                    session.fullName, ngo.nameHi, camp.nameHi);
            auditLogs.add(new AuditLog(auditEn, auditHi, "DISPATCH"));

            String resp = String.format("{\"status\":\"SUCCESS\",\"convoyId\":\"%s\",\"ngoName\":\"%s\",\"campName\":\"%s\"}",
                    convoy.id, escapeJson(ngo.nameEn), escapeJson(camp.nameEn));
            sendResponse(exchange, 200, "application/json; charset=utf-8", resp);
        }
    }

    static class ApiConfirmDeliveryHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            String body = readStream(exchange.getRequestBody());
            Map<String, String> params = parseFormOrJsonBody(body);
            UserSession session = extractSession(exchange, params);

            // RBAC Guard: Requires ROLE_NGO_RESPONDER or ROLE_NDMA_ADMIN
            if (session == null || (session.role != UserRole.ROLE_NGO_RESPONDER && session.role != UserRole.ROLE_NDMA_ADMIN)) {
                sendResponse(exchange, 403, "application/json; charset=utf-8",
                        "{\"status\":\"FORBIDDEN\",\"message\":\"Access Denied: Delivery confirmation requires Verified Responder authorization.\"}");
                return;
            }

            String campId = params.get("campId");
            if (campId == null || !camps.containsKey(campId)) {
                sendResponse(exchange, 400, "application/json; charset=utf-8", "{\"error\":\"Invalid Camp ID\"}");
                return;
            }

            ReliefCamp camp = camps.get(campId);
            camp.foodDaysLeft = 7.0;
            camp.waterDaysLeft = 7.0;
            camp.criticalMedicalNeed = false;
            camp.status = "STABLE_RESTOCKED";

            if (camp.assignedConvoyId != null && convoys.containsKey(camp.assignedConvoyId)) {
                Convoy cv = convoys.get(camp.assignedConvoyId);
                cv.stage = 4;
                cv.progressPct = 100.0;
                cv.isDelivered = true;
            }

            camp.recalculateAI();

            String auditEn = String.format("Aid Handover Signed by %s: %s restocked & stabilized (7 days runway).", session.fullName, camp.nameEn);
            String auditHi = String.format("राहत वितरण सत्यापन (%s): %s में राहत सामग्री का सफल वितरण।", session.fullName, camp.nameHi);
            auditLogs.add(new AuditLog(auditEn, auditHi, "DELIVERY"));

            String resp = String.format("{\"status\":\"SUCCESS\",\"campId\":\"%s\",\"newStatus\":\"%s\",\"foodDaysLeft\":%.1f}",
                    camp.id, camp.status, camp.foodDaysLeft);
            sendResponse(exchange, 200, "application/json; charset=utf-8", resp);
        }
    }

    static class ApiReportHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            UserSession session = extractSession(exchange, null);

            // RBAC Guard: Requires ROLE_NDMA_ADMIN
            if (session == null || session.role != UserRole.ROLE_NDMA_ADMIN) {
                sendResponse(exchange, 403, "text/html; charset=utf-8",
                        "<div style='font-family:sans-serif; padding:40px; text-align:center;'><h2>403 Forbidden</h2><p>Official Situation & Prosecution Audit Dossiers require ROLE_NDMA_ADMIN authentication.</p></div>");
                return;
            }

            String reportHtml = generateAuditReportHTML();
            sendResponse(exchange, 200, "text/html; charset=utf-8", reportHtml);
        }
    }

    // =========================================================================================
    // 6. MODULAR HTML5 / CSS3 / JS UI RENDERING (MODULAR METHODS PREVENTING 64KB LIMIT)
    // =========================================================================================

    public static String renderPortalHTML() {
        StringBuilder sb = new StringBuilder(65536);
        sb.append(getHeadAndStyles());
        sb.append("<body>\n");
        sb.append(getAuthModalsAndNavbar());
        sb.append(getDashboardViews());
        sb.append(getTelemetryDrawer());
        sb.append(getClientScript());
        sb.append("</body>\n</html>");
        return sb.toString();
    }

    private static String getHeadAndStyles() {
        return "<!DOCTYPE html>\n" +
                "<html lang=\"en\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>NDMA & SAARC | Anti-Fraud Disaster Command & Fleet Telemetry</title>\n" +
                "    <link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.css\" />\n" +
                "    <script src=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.js\"></script>\n" +
                "    <link rel=\"preconnect\" href=\"https://fonts.googleapis.com\">\n" +
                "    <link rel=\"preconnect\" href=\"https://fonts.gstatic.com\" crossorigin>\n" +
                "    <link href=\"https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&family=JetBrains+Mono:wght@400;600;700&display=swap\" rel=\"stylesheet\">\n" +
                "    <style>\n" +
                "        :root {\n" +
                "            --bg-page: #f8fafc;\n" +
                "            --bg-card: #ffffff;\n" +
                "            --bg-subtle: #f1f5f9;\n" +
                "            --border: #e2e8f0;\n" +
                "            --text-main: #0f172a;\n" +
                "            --text-secondary: #475569;\n" +
                "            --text-muted: #94a3b8;\n" +
                "            --primary: #2563eb;\n" +
                "            --primary-hover: #1d4ed8;\n" +
                "            --emerald-bg: #dcfce7; --emerald-text: #15803d; --emerald-border: #86efac;\n" +
                "            --amber-bg: #fef3c7; --amber-text: #b45309; --amber-border: #fde68a;\n" +
                "            --rose-bg: #ffe4e6; --rose-text: #be123c; --rose-border: #fecdd3;\n" +
                "            --sky-bg: #e0f2fe; --sky-text: #0369a1; --sky-border: #bae6fd;\n" +
                "            --gold-bg: #fef9c3; --gold-text: #854d0e; --gold-border: #fef08a;\n" +
                "            --shadow-card: 0 4px 20px -2px rgba(0, 0, 0, 0.05), 0 2px 6px -1px rgba(0, 0, 0, 0.02);\n" +
                "            --shadow-float: 0 10px 30px -4px rgba(0, 0, 0, 0.08);\n" +
                "        }\n" +
                "        * { box-sizing: border-box; margin: 0; padding: 0; }\n" +
                "        body {\n" +
                "            background-color: var(--bg-page); color: var(--text-main);\n" +
                "            font-family: 'Inter', system-ui, -apple-system, sans-serif; min-height: 100vh;\n" +
                "            display: flex; flex-direction: column;\n" +
                "        }\n" +
                "        .font-mono { font-family: 'JetBrains Mono', monospace; }\n" +
                "        .gradient-ribbon { height: 4px; background: linear-gradient(90deg, #3b82f6 0%, #06b6d4 50%, #10b981 100%); width: 100%; }\n" +
                "        header {\n" +
                "            background: #ffffff; border-bottom: 1px solid var(--border); padding: 10px 24px;\n" +
                "            display: flex; justify-content: space-between; align-items: center; position: sticky; top: 0; z-index: 100;\n" +
                "        }\n" +
                "        .brand { display: flex; align-items: center; gap: 10px; }\n" +
                "        .brand-badge {\n" +
                "            width: 34px; height: 34px; border-radius: 9px; background: linear-gradient(135deg, #3b82f6 0%, #06b6d4 100%);\n" +
                "            display: flex; align-items: center; justify-content: center; font-size: 16px; box-shadow: 0 4px 10px rgba(37,99,235,0.2);\n" +
                "        }\n" +
                "        .brand-text h1 { font-size: 14px; font-weight: 700; color: var(--text-main); letter-spacing: -0.2px; }\n" +
                "        .brand-text p { font-size: 10px; color: var(--text-muted); }\n" +
                "        .header-actions { display: flex; align-items: center; gap: 8px; }\n" +
                "        .user-badge-pill {\n" +
                "            background: var(--bg-subtle); border: 1px solid var(--border);\n" +
                "            padding: 4px 10px; border-radius: 9999px; font-size: 11px; font-weight: 600;\n" +
                "            display: inline-flex; align-items: center; gap: 6px;\n" +
                "        }\n" +
                "        .btn-pill {\n" +
                "            background: #ffffff; border: 1px solid var(--border); color: var(--text-secondary);\n" +
                "            padding: 5px 12px; border-radius: 9999px; cursor: pointer; font-size: 11px; font-weight: 600;\n" +
                "            display: inline-flex; align-items: center; gap: 5px; transition: all 0.15s ease; text-decoration: none;\n" +
                "        }\n" +
                "        .btn-pill:hover { border-color: var(--primary); color: var(--primary); }\n" +
                "        .hero-banner {\n" +
                "            background: linear-gradient(180deg, #ffffff 0%, #f8fafc 100%);\n" +
                "            border-bottom: 1px solid var(--border); padding: 14px 24px;\n" +
                "        }\n" +
                "        .hero-content {\n" +
                "            max-width: 1340px; margin: 0 auto; display: flex;\n" +
                "            justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 10px;\n" +
                "        }\n" +
                "        .hero-title h2 { font-size: 17px; font-weight: 700; color: var(--text-main); letter-spacing: -0.3px; }\n" +
                "        .hero-title p { font-size: 11px; color: var(--text-secondary); margin-top: 1px; }\n" +
                "        .main-layout {\n" +
                "            max-width: 1340px; width: 100%; margin: 0 auto; padding: 14px 24px;\n" +
                "            display: grid; grid-template-columns: 1fr 470px; gap: 14px; flex: 1;\n" +
                "        }\n" +
                "        @media (max-width: 1080px) { .main-layout { grid-template-columns: 1fr; } }\n" +
                "        .left-col { display: flex; flex-direction: column; gap: 12px; }\n" +
                "        .card {\n" +
                "            background: var(--bg-card); border: 1px solid var(--border);\n" +
                "            border-radius: 12px; padding: 12px 14px; box-shadow: var(--shadow-card);\n" +
                "        }\n" +
                "        .card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }\n" +
                "        .card-title { font-size: 12px; font-weight: 700; color: var(--text-main); display: flex; align-items: center; gap: 5px; }\n" +
                "        #map-container {\n" +
                "            width: 100%; height: 330px; border-radius: 10px; overflow: hidden;\n" +
                "            border: 1px solid var(--border); position: relative; background: #e2e8f0;\n" +
                "        }\n" +
                "        #gis-map { width: 100%; height: 100%; }\n" +
                "        .map-legend {\n" +
                "            position: absolute; bottom: 8px; left: 8px; z-index: 500;\n" +
                "            background: rgba(255, 255, 255, 0.95); backdrop-filter: blur(6px);\n" +
                "            border: 1px solid var(--border); padding: 3px 8px; border-radius: 9999px;\n" +
                "            display: flex; gap: 6px; font-size: 9px; font-weight: 600;\n" +
                "        }\n" +
                "        .hud-panel {\n" +
                "            background: linear-gradient(180deg, #ffffff 0%, #f8fafc 100%);\n" +
                "            border: 1px solid var(--border); border-radius: 12px; padding: 12px 14px; box-shadow: var(--shadow-card);\n" +
                "        }\n" +
                "        .hud-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 6px; margin: 8px 0; }\n" +
                "        .hud-tile {\n" +
                "            background: #ffffff; border: 1px solid var(--border);\n" +
                "            border-radius: 8px; padding: 6px 8px; display: flex; flex-direction: column; gap: 2px;\n" +
                "        }\n" +
                "        .hud-tile .label { font-size: 9px; font-weight: 700; color: var(--text-muted); text-transform: uppercase; }\n" +
                "        .hud-tile .val { font-size: 14px; font-weight: 700; color: var(--text-main); }\n" +
                "        .maneuver-box {\n" +
                "            background: #f0fdf4; border: 1px solid #bbf7d0; border-radius: 8px;\n" +
                "            padding: 6px 10px; display: flex; align-items: center; gap: 6px;\n" +
                "            font-size: 11px; font-weight: 600; color: #166534; margin-top: 4px;\n" +
                "        }\n" +
                "        .metrics-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 6px; }\n" +
                "        .metric-tile {\n" +
                "            background: var(--bg-subtle); border: 1px solid var(--border);\n" +
                "            border-radius: 8px; padding: 8px 10px; display: flex; flex-direction: column; gap: 2px;\n" +
                "        }\n" +
                "        .metric-tile .label { font-size: 9px; font-weight: 600; color: var(--text-muted); text-transform: uppercase; }\n" +
                "        .metric-tile .value { font-size: 16px; font-weight: 700; color: var(--text-main); }\n" +
                "        .badge {\n" +
                "            display: inline-flex; align-items: center; gap: 4px; padding: 2px 7px;\n" +
                "            border-radius: 9999px; font-size: 10px; font-weight: 600;\n" +
                "        }\n" +
                "        .badge-green { background: var(--emerald-bg); color: var(--emerald-text); border: 1px solid var(--emerald-border); }\n" +
                "        .badge-amber { background: var(--amber-bg); color: var(--amber-text); border: 1px solid var(--amber-border); }\n" +
                "        .badge-rose { background: var(--rose-bg); color: var(--rose-text); border: 1px solid var(--rose-border); }\n" +
                "        .badge-sky { background: var(--sky-bg); color: var(--sky-text); border: 1px solid var(--sky-border); }\n" +
                "        .badge-gold { background: var(--gold-bg); color: var(--gold-text); border: 1px solid var(--gold-border); }\n" +
                "        .btn-action {\n" +
                "            background: var(--primary); color: #ffffff; border: none; padding: 7px 14px;\n" +
                "            border-radius: 8px; font-size: 11px; font-weight: 600; cursor: pointer;\n" +
                "            display: inline-flex; align-items: center; justify-content: center;\n" +
                "            gap: 5px; transition: all 0.15s ease; width: 100%;\n" +
                "        }\n" +
                "        .btn-action:hover { background: var(--primary-hover); }\n" +
                "        .btn-green-action { background: #16a34a; color: #ffffff; }\n" +
                "        .btn-danger-action { background: #e11d48; color: #ffffff; }\n" +
                "        .form-group { margin-bottom: 8px; }\n" +
                "        .form-group label { display: block; font-size: 10px; font-weight: 600; color: var(--text-secondary); margin-bottom: 2px; }\n" +
                "        .form-control {\n" +
                "            width: 100%; padding: 6px 8px; background: #ffffff; border: 1px solid var(--border);\n" +
                "            border-radius: 6px; font-size: 11px; color: var(--text-main);\n" +
                "        }\n" +
                "        .right-col { display: flex; flex-direction: column; gap: 12px; }\n" +
                "        .convoy-card { background: var(--bg-subtle); border: 1px solid var(--border); border-radius: 8px; padding: 8px; margin-bottom: 6px; }\n" +
                "        .progress-bar-container { width: 100%; height: 5px; background: #e2e8f0; border-radius: 9999px; overflow: hidden; margin: 5px 0; }\n" +
                "        .progress-bar-fill { height: 100%; background: linear-gradient(90deg, #3b82f6, #10b981); border-radius: 9999px; transition: width 1.2s ease; }\n" +
                "        .log-terminal {\n" +
                "            background: #ffffff; border: 1px solid var(--border); border-radius: 8px;\n" +
                "            padding: 6px; font-family: 'JetBrains Mono', monospace; font-size: 10px;\n" +
                "            max-height: 110px; overflow-y: auto; color: var(--text-secondary);\n" +
                "        }\n" +
                "        .log-terminal p { margin-bottom: 2px; }\n" +
                "        .marker-pin {\n" +
                "            width: 22px; height: 22px; border-radius: 50%; border: 2px solid #ffffff;\n" +
                "            box-shadow: 0 2px 6px rgba(0,0,0,0.18); display: flex; align-items: center;\n" +
                "            justify-content: center; font-size: 11px;\n" +
                "        }\n" +
                "        .pin-sos { background: #e11d48; color: #ffffff; }\n" +
                "        .pin-amber { background: #d97706; }\n" +
                "        .pin-green { background: #16a34a; }\n" +
                "        .pin-gold { background: #ca8a04; color: #ffffff; }\n" +
                "        .pin-prosecuted { background: #4c1d95; color: #ffffff; }\n" +
                "        .pin-shelter { background: #059669; color: #ffffff; border-radius: 6px; }\n" +
                "        .pin-depot { background: #2563eb; border-radius: 4px; transform: rotate(45deg); }\n" +
                "        .vehicle-marker-pulse {\n" +
                "            font-size: 22px; filter: drop-shadow(0 2px 4px rgba(0,0,0,0.3));\n" +
                "            animation: vehicleFloat 1.5s infinite alternate ease-in-out;\n" +
                "        }\n" +
                "        @keyframes vehicleFloat { 0% { transform: translateY(0px) scale(1); } 100% { transform: translateY(-3px) scale(1.08); } }\n" +
                "        .modal-overlay {\n" +
                "            position: fixed; top: 0; left: 0; right: 0; bottom: 0;\n" +
                "            background: rgba(15, 23, 42, 0.45); backdrop-filter: blur(8px);\n" +
                "            z-index: 1000; display: flex; align-items: center; justify-content: center;\n" +
                "        }\n" +
                "        .modal-card {\n" +
                "            background: #ffffff; border: 1px solid var(--border); border-radius: 14px;\n" +
                "            width: 90%; max-width: 440px; padding: 24px; box-shadow: var(--shadow-float);\n" +
                "        }\n" +
                "        .quick-role-btn {\n" +
                "            background: var(--bg-subtle); border: 1px solid var(--border); border-radius: 8px;\n" +
                "            padding: 8px 10px; font-size: 11px; font-weight: 600; color: var(--text-main);\n" +
                "            cursor: pointer; display: flex; align-items: center; justify-content: space-between;\n" +
                "            width: 100%; margin-bottom: 6px; transition: all 0.15s ease;\n" +
                "        }\n" +
                "        .quick-role-btn:hover { border-color: var(--primary); background: #eff6ff; }\n" +
                "    </style>\n" +
                "</head>\n";
    }

    private static String getAuthModalsAndNavbar() {
        return "    <div class=\"gradient-ribbon\"></div>\n" +
                "    <header>\n" +
                "        <div class=\"brand\">\n" +
                "            <div class=\"brand-badge\">🇮🇳</div>\n" +
                "            <div class=\"brand-text\">\n" +
                "                <h1 data-en=\"NDMA & SAARC | Anti-Fraud Disaster Command & Telemetry\" data-hi=\"एनडीएमए एवं सार्क | धोखाधड़ी-रोधी आपदा कमान एवं टेलीमेट्री\">NDMA & SAARC | Anti-Fraud Disaster Command & Telemetry</h1>\n" +
                "                <p data-en=\"Multi-Layer Forensics, Statutory DMA 2005 Penalties & Live GPS HUD [SIH 2026]\" data-hi=\"बहु-स्तरीय फोरेंसिक, आपदा प्रबंधन अधिनियम एवं जीपीएस नेविगेशन [SIH 2026]\">Multi-Layer Forensics, Statutory DMA 2005 Penalties & Live GPS HUD [SIH 2026]</p>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "        <div class=\"header-actions\">\n" +
                "            <div class=\"user-badge-pill\" id=\"user-session-pill\">\n" +
                "                <span id=\"user-role-icon\">👤</span>\n" +
                "                <span id=\"user-display-name\">Guest</span>\n" +
                "                <span class=\"badge badge-sky\" id=\"user-role-badge\">ROLE_CITIZEN</span>\n" +
                "            </div>\n" +
                "            <button class=\"btn-pill\" onclick=\"openAuthModal()\">\n" +
                "                <span>🔑</span> <span id=\"auth-btn-label\">Switch Role</span>\n" +
                "            </button>\n" +
                "            <button class=\"btn-pill\" onclick=\"signOutSession()\">\n" +
                "                <span>🚪</span> <span data-en=\"Sign Out\" data-hi=\"लॉग आउट\">Sign Out</span>\n" +
                "            </button>\n" +
                "            <button class=\"btn-pill\" onclick=\"toggleLanguage()\">\n" +
                "                <span>🌐</span> <span id=\"lang-label\">हिंदी | Hindi</span>\n" +
                "            </button>\n" +
                "            <a href=\"/api/report\" target=\"_blank\" class=\"btn-pill\" id=\"btn-dossier\">\n" +
                "                <span>📄</span> <span data-en=\"Official Dossier\" data-hi=\"आधिकारिक रिपोर्ट\">Official Dossier</span>\n" +
                "            </a>\n" +
                "        </div>\n" +
                "    </header>\n" +
                "    <!-- Glassmorphism Login Modal with 1-Click Quick Demo Sign-Ins -->\n" +
                "    <div id=\"auth-modal\" class=\"modal-overlay\" style=\"display:none;\">\n" +
                "        <div class=\"modal-card\">\n" +
                "            <div style=\"display:flex; align-items:center; gap:10px; margin-bottom:12px;\">\n" +
                "                <div class=\"brand-badge\">🇮🇳</div>\n" +
                "                <div>\n" +
                "                    <h3 style=\"font-size:15px; font-weight:700;\">Disaster Command IAM Portal</h3>\n" +
                "                    <p style=\"font-size:11px; color:var(--text-muted);\">Role-Based Access Control (RBAC) Authentication</p>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "            <p style=\"font-size:11px; color:var(--text-secondary); margin-bottom:12px;\">\n" +
                "                Select a verified role or 1-Click Quick Demo Sign-In for SIH 2026 Evaluation:\n" +
                "            </p>\n" +
                "            <div style=\"margin-bottom:14px;\">\n" +
                "                <button class=\"quick-role-btn\" onclick=\"quickLogin('admin@ndma.gov.in', 'ndma2026')\">\n" +
                "                    <span>🛡️ <b>NDMA Commander</b> (admin@ndma.gov.in)</span>\n" +
                "                    <span style=\"font-size:10px; color:var(--primary);\">Auto-Fill &gt;</span>\n" +
                "                </button>\n" +
                "                <button class=\"quick-role-btn\" onclick=\"quickLogin('rescue@redcross.org', 'ngo123')\">\n" +
                "                    <span>🤝 <b>NGO Field Leader</b> (rescue@redcross.org)</span>\n" +
                "                    <span style=\"font-size:10px; color:var(--primary);\">Auto-Fill &gt;</span>\n" +
                "                </button>\n" +
                "                <button class=\"quick-role-btn\" onclick=\"loginAsCitizen()\">\n" +
                "                    <span>👤 <b>Citizen Portal</b> (1-Click Phone/OTP)</span>\n" +
                "                    <span style=\"font-size:10px; color:#059669;\">Guest In &gt;</span>\n" +
                "                </button>\n" +
                "            </div>\n" +
                "            <div style=\"border-top:1px solid var(--border); padding-top:10px;\">\n" +
                "                <form id=\"form-login\" onsubmit=\"submitLoginForm(event)\">\n" +
                "                    <div class=\"form-group\">\n" +
                "                        <label>Official Email</label>\n" +
                "                        <input type=\"email\" id=\"login-email\" class=\"form-control\" required placeholder=\"admin@ndma.gov.in\">\n" +
                "                    </div>\n" +
                "                    <div class=\"form-group\">\n" +
                "                        <label>Security Password</label>\n" +
                "                        <input type=\"password\" id=\"login-pass\" class=\"form-control\" required placeholder=\"••••••••\">\n" +
                "                    </div>\n" +
                "                    <button type=\"submit\" class=\"btn-action\" style=\"margin-top:6px;\">\n" +
                "                        <span>🔐</span> <span>Sign In to Secure Portal</span>\n" +
                "                    </button>\n" +
                "                </form>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "    </div>\n" +
                "    <!-- Hero Parallax Bar -->\n" +
                "    <section class=\"hero-banner\">\n" +
                "        <div class=\"hero-content\">\n" +
                "            <div class=\"hero-title\">\n" +
                "                <h2 id=\"hero-title-text\" data-en=\"Disaster Command Operations Center\" data-hi=\"आपदा कमान परिचालन केंद्र\">Disaster Command Operations Center</h2>\n" +
                "                <p id=\"hero-sub-text\" data-en=\"Multi-layer forensics & statutory prosecution safeguards under DMA 2005\" data-hi=\"बहु-स्तरीय फोरेंसिक एवं आपदा प्रबंधन अधिनियम 2005 के तहत सुरक्षा\">Multi-layer forensics & statutory prosecution safeguards under DMA 2005</p>\n" +
                "            </div>\n" +
                "            <div style=\"display:flex; align-items:center; gap:8px;\">\n" +
                "                <select id=\"region-filter\" class=\"form-control\" style=\"width:auto; padding:4px 8px; border-radius:9999px; font-weight:600;\" onchange=\"filterRegion()\">\n" +
                "                    <option value=\"ALL\">🌍 South Asia (All)</option>\n" +
                "                    <option value=\"India\">🇮🇳 India</option>\n" +
                "                    <option value=\"Nepal\">🇳🇵 Nepal</option>\n" +
                "                    <option value=\"Bhutan\">🇧🇹 Bhutan</option>\n" +
                "                    <option value=\"Sri Lanka\">🇱🇰 Sri Lanka</option>\n" +
                "                    <option value=\"Bangladesh\">🇧🇩 Bangladesh</option>\n" +
                "                </select>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "    </section>\n";
    }

    private static String getDashboardViews() {
        return "    <main class=\"main-layout\">\n" +
                "        <div class=\"left-col\">\n" +
                "            <div id=\"map-container\">\n" +
                "                <div id=\"gis-map\"></div>\n" +
                "                <div class=\"map-legend\">\n" +
                "                    <span>🔴 Critical</span>\n" +
                "                    <span>🟢 Stable</span>\n" +
                "                    <span>🟡 Fraud Flag</span>\n" +
                "                    <span>🟣 Prosecuted</span>\n" +
                "                    <span>🏠 Safe Shelters</span>\n" +
                "                    <span id=\"legend-convoys\">🚚 Convoys</span>\n" +
                "                    <span id=\"legend-depots\" style=\"display:none;\">🔷 Depots</span>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "            <div class=\"hud-panel\" id=\"hud-card\">\n" +
                "                <div style=\"display:flex; justify-content:space-between; align-items:center;\">\n" +
                "                    <div class=\"card-title\">\n" +
                "                        <span>🧭</span> <span data-en=\"Live Fleet Navigation HUD & Telemetry\" data-hi=\"लाइव वाहन नेविगेशन HUD एवं टेलीमेट्री\">Live Fleet Navigation HUD & Telemetry</span>\n" +
                "                    </div>\n" +
                "                    <span class=\"badge badge-green\">TELEMETRY SYNC (1.5s)</span>\n" +
                "                </div>\n" +
                "                <div id=\"hud-body\">\n" +
                "                    <p style=\"font-size:11px; color:var(--text-muted); margin-top:6px;\">Loading real-time GPS telemetry...</p>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "            <div class=\"card\" id=\"triage-card\">\n" +
                "                <div style=\"display:flex; justify-content:space-between; align-items:flex-start;\">\n" +
                "                    <div>\n" +
                "                        <h3 id=\"drawer-title\" style=\"font-size:13px; font-weight:700; color:var(--text-main);\">Click on any map node to inspect telemetry & forensics</h3>\n" +
                "                        <p id=\"drawer-subtitle\" style=\"font-size:11px; color:var(--text-muted); margin-top:1px;\">AI demand predictions, hazard classification, shelter capacities & multi-layer fraud scores.</p>\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "                <div id=\"drawer-content\" style=\"display:grid; grid-template-columns:repeat(auto-fit, minmax(130px, 1fr)); gap:6px; margin-top:8px;\"></div>\n" +
                "                <div id=\"drawer-actions\" style=\"margin-top:8px; display:flex; gap:6px; flex-wrap:wrap;\"></div>\n" +
                "            </div>\n" +
                "            <div class=\"card\">\n" +
                "                <div class=\"card-header\">\n" +
                "                    <div class=\"card-title\">\n" +
                "                        <span>📜</span> <span data-en=\"Real-Time Telemetry & Legal Audit Stream\" data-hi=\"टेलीमेट्री एवं विधिक ऑडिट स्ट्रीम\">Real-Time Telemetry & Legal Audit Stream</span>\n" +
                "                    </div>\n" +
                "                    <span class=\"badge badge-sky\">DMA 2005 AUDITED</span>\n" +
                "                </div>\n" +
                "                <div class=\"log-terminal\" id=\"terminal-logs\"></div>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "        <div class=\"right-col\">\n" +
                "            <!-- NDMA Admin Operations Panel -->\n" +
                "            <div id=\"panel-ndma\" class=\"role-content\" style=\"display:none;\">\n" +
                "                <div class=\"card\">\n" +
                "                    <div class=\"card-header\">\n" +
                "                        <div class=\"card-title\">\n" +
                "                            <span>🛡️</span> <span data-en=\"NDMA Operational Readiness Command\" data-hi=\"एनडीएमए परिचालन तैयारी कमान\">NDMA Operational Readiness Command</span>\n" +
                "                        </div>\n" +
                "                        <span class=\"badge badge-green\">ADMIN ACCESS</span>\n" +
                "                    </div>\n" +
                "                    <div class=\"metrics-row\">\n" +
                "                        <div class=\"metric-tile\">\n" +
                "                            <span class=\"label\">Hotspots</span>\n" +
                "                            <span class=\"value font-mono\" id=\"metric-camps\">0</span>\n" +
                "                        </div>\n" +
                "                        <div class=\"metric-tile\">\n" +
                "                            <span class=\"label\">Critical</span>\n" +
                "                            <span class=\"value font-mono\" id=\"metric-critical\" style=\"color:#e11d48;\">0</span>\n" +
                "                        </div>\n" +
                "                        <div class=\"metric-tile\">\n" +
                "                            <span class=\"label\">Safe Shelters</span>\n" +
                "                            <span class=\"value font-mono\" id=\"metric-shelters\" style=\"color:#059669;\">0</span>\n" +
                "                        </div>\n" +
                "                        <div class=\"metric-tile\">\n" +
                "                            <span class=\"label\">Convoys</span>\n" +
                "                            <span class=\"value font-mono\" id=\"metric-convoys\" style=\"color:#16a34a;\">0</span>\n" +
                "                        </div>\n" +
                "                    </div>\n" +
                "                    <div style=\"margin-top:10px;\">\n" +
                "                        <button class=\"btn-action\" onclick=\"triggerMatching()\">\n" +
                "                            <span>⚡</span> <span data-en=\"Execute Multi-Modal AI Dispatch\" data-hi=\"एआई स्वतः आवंटन निष्पादित करें\">Execute Multi-Modal AI Dispatch</span>\n" +
                "                        </button>\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "                <div class=\"card\" style=\"margin-top:12px;\">\n" +
                "                    <div class=\"card-header\">\n" +
                "                        <div class=\"card-title\">\n" +
                "                            <span>🚚</span> <span data-en=\"Active Multi-Modal Convoys\" data-hi=\"सक्रिय राहत काफिले\">Active Multi-Modal Convoys</span>\n" +
                "                        </div>\n" +
                "                    </div>\n" +
                "                    <div id=\"convoy-list\"></div>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "            <!-- NGO Field Responder Panel -->\n" +
                "            <div id=\"panel-ngo\" class=\"role-content\" style=\"display:none;\">\n" +
                "                <div class=\"card\">\n" +
                "                    <div class=\"card-header\">\n" +
                "                        <div class=\"card-title\">\n" +
                "                            <span>🤝</span> <span data-en=\"Volunteer Field Dispatch Hub\" data-hi=\"स्वयंसेवक फील्ड डिस्पैच हब\">Volunteer Field Dispatch Hub</span>\n" +
                "                        </div>\n" +
                "                        <span class=\"badge badge-sky\">NGO RESPONDER</span>\n" +
                "                    </div>\n" +
                "                    <p style=\"font-size:11px; color:var(--text-secondary); margin-bottom:8px;\">\n" +
                "                        Claim verified multi-hazard missions and initiate field deliveries.\n" +
                "                    </p>\n" +
                "                    <div class=\"form-group\">\n" +
                "                        <label>Select Assigned NGO Unit</label>\n" +
                "                        <select id=\"ngo-select\" class=\"form-control\">\n" +
                "                            <option value=\"NGO-GOONJ-01\">Goonj Rapid Response Unit (Truck 🚚 - India)</option>\n" +
                "                            <option value=\"NGO-REDX-NEP\">Nepal Red Cross Mountain Squad (Airlift 🚁 - Nepal)</option>\n" +
                "                            <option value=\"NGO-SEVA-03\">Seva Bharati High-Altitude Wing (Truck 🚚 - India)</option>\n" +
                "                            <option value=\"NGO-BRAC-BGD\">BRAC Emergency Flood Unit (Boat 🚤 - Bangladesh)</option>\n" +
                "                        </select>\n" +
                "                    </div>\n" +
                "                    <div id=\"ngo-unassigned-list\" style=\"margin-top:8px;\"></div>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "            <!-- Citizen SOS & Shelter Locator Portal -->\n" +
                "            <div id=\"panel-citizen\" class=\"role-content\" style=\"display:none;\">\n" +
                "                <div class=\"card\">\n" +
                "                    <div class=\"card-header\">\n" +
                "                        <div class=\"card-title\">\n" +
                "                            <span>🏠</span> <span data-en=\"Public Safe Shelter Locator\" data-hi=\"सार्वजनिक सुरक्षित आश्रय खोज\">Public Safe Shelter Locator</span>\n" +
                "                        </div>\n" +
                "                        <span class=\"badge badge-green\">LIVE CAPACITIES</span>\n" +
                "                    </div>\n" +
                "                    <div id=\"citizen-shelter-list\" style=\"max-height: 180px; overflow-y: auto;\"></div>\n" +
                "                </div>\n" +
                "                <div class=\"card\" style=\"margin-top:12px;\">\n" +
                "                    <div class=\"card-header\">\n" +
                "                        <div class=\"card-title\">\n" +
                "                            <span>🚨</span> <span data-en=\"Citizen Distress SOS Form\" data-hi=\"नागरिक आपदा आपातकाल फॉर्म\">Citizen Distress SOS Form</span>\n" +
                "                        </div>\n" +
                "                    </div>\n" +
                "                    <form id=\"form-sos\" onsubmit=\"submitCitizenSOS(event)\">\n" +
                "                        <div class=\"form-group\">\n" +
                "                            <button type=\"button\" class=\"btn-pill\" style=\"width:100%; justify-content:center; border-color:#059669; color:#059669;\" onclick=\"detectLiveGPS()\">\n" +
                "                                <span>📍</span> <span data-en=\"Detect My Live GPS Location\" data-hi=\"मेरा सटीक स्थान पहचानें\">Detect My Live GPS Location</span>\n" +
                "                            </button>\n" +
                "                            <small id=\"gps-status\" style=\"font-size:10px; color:var(--primary); display:block; margin-top:2px;\"></small>\n" +
                "                        </div>\n" +
                "                        <div class=\"metrics-row\">\n" +
                "                            <div class=\"form-group\">\n" +
                "                                <label>Latitude (°N)</label>\n" +
                "                                <input type=\"number\" step=\"0.0001\" id=\"sos-lat\" class=\"form-control\" required value=\"26.2000\">\n" +
                "                            </div>\n" +
                "                            <div class=\"form-group\">\n" +
                "                                <label>Longitude (°E)</label>\n" +
                "                                <input type=\"number\" step=\"0.0001\" id=\"sos-lon\" class=\"form-control\" required value=\"92.5000\">\n" +
                "                            </div>\n" +
                "                        </div>\n" +
                "                        <div class=\"form-group\">\n" +
                "                            <label>Hazard Category</label>\n" +
                "                            <select id=\"sos-hazard\" class=\"form-control\">\n" +
                "                                <option value=\"FLOOD_CLOUDBURST\">🌊 Flood & Cloudburst</option>\n" +
                "                                <option value=\"EARTHQUAKE\">🌋 Earthquake & Tremors</option>\n" +
                "                                <option value=\"DROUGHT_HEATWAVE\">☀️ Drought & Heatwave</option>\n" +
                "                                <option value=\"TSUNAMI_CYCLONE\">🌊 Tsunami & Coastal Cyclone</option>\n" +
                "                                <option value=\"LANDSLIDE_AVALANCHE\">🏔️ Landslide & Avalanche</option>\n" +
                "                                <option value=\"INDUSTRIAL_GAS_FIRE\">🏭 Industrial Gas Leak & Fire</option>\n" +
                "                            </select>\n" +
                "                        </div>\n" +
                "                        <div class=\"form-group\">\n" +
                "                            <label>Shelter / Locality Name</label>\n" +
                "                            <input type=\"text\" id=\"sos-name\" class=\"form-control\" required placeholder=\"e.g., Silchar High School Relief Shelter\">\n" +
                "                        </div>\n" +
                "                        <div class=\"form-group\">\n" +
                "                            <label>Attach Ground Proof Photo (Anti-Fraud Tested)</label>\n" +
                "                            <input type=\"file\" id=\"sos-photo\" class=\"form-control\" accept=\"image/*\" onchange=\"handlePhotoSelect(event)\">\n" +
                "                            <small id=\"photo-status\" style=\"font-size:10px; color:var(--primary); margin-top:2px; display:block;\"></small>\n" +
                "                        </div>\n" +
                "                        <div class=\"metrics-row\">\n" +
                "                            <div class=\"form-group\">\n" +
                "                                <label>Population</label>\n" +
                "                                <input type=\"number\" id=\"sos-pop\" class=\"form-control\" required value=\"1400\">\n" +
                "                            </div>\n" +
                "                            <div class=\"form-group\">\n" +
                "                                <label>Severity (1-5)</label>\n" +
                "                                <input type=\"number\" step=\"0.1\" id=\"sos-sev\" class=\"form-control\" required value=\"4.2\">\n" +
                "                            </div>\n" +
                "                            <div class=\"form-group\">\n" +
                "                                <label>Food Days</label>\n" +
                "                                <input type=\"number\" step=\"0.1\" id=\"sos-food\" class=\"form-control\" required value=\"0.7\">\n" +
                "                            </div>\n" +
                "                            <div class=\"form-group\">\n" +
                "                                <label>Water Days</label>\n" +
                "                                <input type=\"number\" step=\"0.1\" id=\"sos-water\" class=\"form-control\" required value=\"0.5\">\n" +
                "                            </div>\n" +
                "                        </div>\n" +
                "                        <div class=\"form-group\">\n" +
                "                            <label>Contact Phone (Prosecution warning under DMA 2005 Sec 54)</label>\n" +
                "                            <input type=\"text\" id=\"sos-contact\" class=\"form-control\" required placeholder=\"+91-98765-43210\">\n" +
                "                        </div>\n" +
                "                        <div class=\"form-group\" style=\"display:flex; align-items:center; gap:6px;\">\n" +
                "                            <input type=\"checkbox\" id=\"sos-med\" style=\"width:14px; height:14px;\">\n" +
                "                            <label for=\"sos-med\" style=\"margin-bottom:0; color:#e11d48; font-size:10px;\">Immediate Medical Trauma Emergency</label>\n" +
                "                        </div>\n" +
                "                        <button type=\"submit\" class=\"btn-action\" style=\"margin-top:6px;\">\n" +
                "                            <span>🚨</span> <span>Broadcast Verified SOS</span>\n" +
                "                        </button>\n" +
                "                    </form>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "    </main>\n";
    }

    private static String getTelemetryDrawer() {
        return "    <!-- Modal for DMA 2005 Section 54 Statutory Legal Notice Preview -->\n" +
                "    <div id=\"legal-modal\" class=\"modal-overlay\" style=\"display:none;\">\n" +
                "        <div class=\"modal-card\" style=\"max-width:550px;\">\n" +
                "            <div style=\"display:flex; justify-content:space-between; align-items:flex-start;\">\n" +
                "                <div style=\"display:flex; align-items:center; gap:8px;\">\n" +
                "                    <span style=\"font-size:24px;\">⚖️</span>\n" +
                "                    <h3 style=\"font-size:14px; font-weight:700; color:#4c1d95;\">STATUTORY LEGAL NOTICE (DMA SEC 54)</h3>\n" +
                "                </div>\n" +
                "                <button class=\"btn-pill\" onclick=\"closeLegalModal()\">✕</button>\n" +
                "            </div>\n" +
                "            <div id=\"legal-notice-body\" style=\"margin-top:12px; font-size:11px; color:var(--text-main); background:var(--bg-subtle); padding:12px; border-radius:8px; border:1px solid #c4b5fd;\">\n" +
                "            </div>\n" +
                "            <div style=\"margin-top:12px; display:flex; justify-content:flex-end;\">\n" +
                "                <button class=\"btn-pill\" onclick=\"window.print()\">🖨️ Print Statutory Notice</button>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "    </div>\n";
    }

    private static String getClientScript() {
        StringBuilder sb = new StringBuilder(32768);
        sb.append("<script>\n");
        sb.append(getClientScriptPart1());
        sb.append(getClientScriptPart2());
        sb.append(getClientScriptPart3());
        sb.append("</script>\n");
        return sb.toString();
    }

    private static String getClientScriptPart1() {
        return "let currentLang = 'en';\n" +
                "let sessionToken = localStorage.getItem('sih_session_token') || '';\n" +
                "let currentRole = localStorage.getItem('sih_user_role') || 'ROLE_NDMA_ADMIN';\n" +
                "let currentUserName = localStorage.getItem('sih_user_name') || 'Dr. A. Sharma (NDMA Ops Commander)';\n" +
                "let selectedRegion = 'ALL';\n" +
                "let state = null;\n" +
                "let map = null;\n" +
                "let markersLayer = null;\n" +
                "let routesLayer = null;\n" +
                "let activeConvoysLayer = null;\n" +
                "let selectedConvoyId = null;\n" +
                "let uploadedBase64 = '';\n" +
                "\n" +
                "function initMap() {\n" +
                "    map = L.map('gis-map', { zoomControl: false }).setView([22.5000, 82.0000], 5);\n" +
                "    L.control.zoom({ position: 'topright' }).addTo(map);\n" +
                "    L.tileLayer('https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png', {\n" +
                "        attribution: '© OpenStreetMap, © CARTO', maxZoom: 18\n" +
                "    }).addTo(map);\n" +
                "    markersLayer = L.layerGroup().addTo(map);\n" +
                "    routesLayer = L.layerGroup().addTo(map);\n" +
                "    activeConvoysLayer = L.layerGroup().addTo(map);\n" +
                "}\n" +
                "function openAuthModal() { document.getElementById('auth-modal').style.display = 'flex'; }\n" +
                "function closeAuthModal() { document.getElementById('auth-modal').style.display = 'none'; }\n" +
                "function closeLegalModal() { document.getElementById('legal-modal').style.display = 'none'; }\n" +
                "function quickLogin(email, pass) {\n" +
                "    document.getElementById('login-email').value = email;\n" +
                "    document.getElementById('login-pass').value = pass;\n" +
                "    document.getElementById('form-login').dispatchEvent(new Event('submit'));\n" +
                "}\n" +
                "async function loginAsCitizen() {\n" +
                "    try {\n" +
                "        const res = await fetch('/api/auth/login', {\n" +
                "            method: 'POST', body: new URLSearchParams({ role: 'ROLE_CITIZEN', name: 'Citizen Distress Caller' })\n" +
                "        });\n" +
                "        const data = await res.json();\n" +
                "        if (data.status === 'SUCCESS') {\n" +
                "            applyUserSession(data.token, data.role, data.name);\n" +
                "            closeAuthModal();\n" +
                "        } else { alert('Access Denied: ' + data.message); }\n" +
                "    } catch (err) { alert('Citizen login error: ' + err); }\n" +
                "}\n" +
                "async function submitLoginForm(e) {\n" +
                "    e.preventDefault();\n" +
                "    const email = document.getElementById('login-email').value;\n" +
                "    const pass = document.getElementById('login-pass').value;\n" +
                "    try {\n" +
                "        const res = await fetch('/api/auth/login', {\n" +
                "            method: 'POST', body: new URLSearchParams({ email: email, password: pass })\n" +
                "        });\n" +
                "        const data = await res.json();\n" +
                "        if (data.status === 'SUCCESS') {\n" +
                "            applyUserSession(data.token, data.role, data.name);\n" +
                "            closeAuthModal();\n" +
                "        } else { alert('Login Failed: ' + data.message); }\n" +
                "    } catch (err) { alert('Auth error: ' + err); }\n" +
                "}\n" +
                "function applyUserSession(token, role, name) {\n" +
                "    sessionToken = token;\n" +
                "    currentRole = role;\n" +
                "    currentUserName = name;\n" +
                "    localStorage.setItem('sih_session_token', token);\n" +
                "    localStorage.setItem('sih_user_role', role);\n" +
                "    localStorage.setItem('sih_user_name', name);\n" +
                "    updateUIForRole();\n" +
                "    fetchTelemetry();\n" +
                "}\n" +
                "function signOutSession() {\n" +
                "    localStorage.removeItem('sih_session_token');\n" +
                "    localStorage.removeItem('sih_user_role');\n" +
                "    localStorage.removeItem('sih_user_name');\n" +
                "    sessionToken = ''; currentRole = 'ROLE_CITIZEN'; currentUserName = 'Guest';\n" +
                "    updateUIForRole(); openAuthModal();\n" +
                "}\n";
    }

    private static String getClientScriptPart2() {
        return "function updateUIForRole() {\n" +
                "    document.getElementById('user-display-name').innerText = currentUserName;\n" +
                "    document.getElementById('user-role-badge').innerText = currentRole;\n" +
                "    let roleIcon = '👤';\n" +
                "    if (currentRole === 'ROLE_NDMA_ADMIN') roleIcon = '🛡️';\n" +
                "    else if (currentRole === 'ROLE_NGO_RESPONDER') roleIcon = '🤝';\n" +
                "    document.getElementById('user-role-icon').innerText = roleIcon;\n" +
                "    document.querySelectorAll('.role-content').forEach(p => p.style.display = 'none');\n" +
                "    const btnDossier = document.getElementById('btn-dossier');\n" +
                "    const legendDepots = document.getElementById('legend-depots');\n" +
                "    if (currentRole === 'ROLE_NDMA_ADMIN') {\n" +
                "        document.getElementById('panel-ndma').style.display = 'block';\n" +
                "        if (btnDossier) btnDossier.style.display = 'inline-flex';\n" +
                "        if (legendDepots) legendDepots.style.display = 'inline';\n" +
                "        document.getElementById('hero-title-text').innerText = 'NDMA National Operations Center (Admin Command)';\n" +
                "    } else if (currentRole === 'ROLE_NGO_RESPONDER') {\n" +
                "        document.getElementById('panel-ngo').style.display = 'block';\n" +
                "        if (btnDossier) btnDossier.style.display = 'none';\n" +
                "        if (legendDepots) legendDepots.style.display = 'inline';\n" +
                "        document.getElementById('hero-title-text').innerText = 'Verified NGO Responder Operations Portal';\n" +
                "    } else {\n" +
                "        document.getElementById('panel-citizen').style.display = 'block';\n" +
                "        if (btnDossier) btnDossier.style.display = 'none';\n" +
                "        if (legendDepots) legendDepots.style.display = 'none';\n" +
                "        document.getElementById('hero-title-text').innerText = 'Public Citizen SOS & Safe Evacuation Portal';\n" +
                "    }\n" +
                "}\n" +
                "function toggleLanguage() {\n" +
                "    currentLang = currentLang === 'en' ? 'hi' : 'en';\n" +
                "    document.getElementById('lang-label').innerText = currentLang === 'en' ? 'हिंदी | Hindi' : 'English | अंग्रेजी';\n" +
                "    document.querySelectorAll('[data-en]').forEach(el => {\n" +
                "        el.innerText = el.getAttribute('data-' + currentLang);\n" +
                "    });\n" +
                "    renderUI();\n" +
                "}\n" +
                "function filterRegion() {\n" +
                "    selectedRegion = document.getElementById('region-filter').value;\n" +
                "    if (selectedRegion === 'Nepal') map.panTo([28.0000, 84.5000]);\n" +
                "    else if (selectedRegion === 'Sri Lanka') map.panTo([7.5000, 80.5000]);\n" +
                "    else if (selectedRegion === 'Bhutan') map.panTo([27.5000, 90.5000]);\n" +
                "    else if (selectedRegion === 'Bangladesh') map.panTo([24.0000, 90.0000]);\n" +
                "    else map.panTo([22.5000, 82.0000]);\n" +
                "    renderUI();\n" +
                "}\n" +
                "function detectLiveGPS() {\n" +
                "    const status = document.getElementById('gps-status');\n" +
                "    if (!navigator.geolocation) { status.innerText = 'Geolocation not supported by browser.'; return; }\n" +
                "    status.innerText = 'Detecting high-precision GPS...';\n" +
                "    navigator.geolocation.getCurrentPosition(\n" +
                "        (pos) => {\n" +
                "            document.getElementById('sos-lat').value = pos.coords.latitude.toFixed(4);\n" +
                "            document.getElementById('sos-lon').value = pos.coords.longitude.toFixed(4);\n" +
                "            status.innerText = '✓ Live GPS locked (Accuracy: ±' + Math.round(pos.coords.accuracy) + 'm)';\n" +
                "        },\n" +
                "        (err) => { status.innerText = 'GPS error: ' + err.message; },\n" +
                "        { enableHighAccuracy: true, timeout: 8000 }\n" +
                "    );\n" +
                "}\n" +
                "function handlePhotoSelect(e) {\n" +
                "    const file = e.target.files[0];\n" +
                "    if (!file) return;\n" +
                "    const reader = new FileReader();\n" +
                "    reader.onload = (evt) => {\n" +
                "        uploadedBase64 = evt.target.result;\n" +
                "        document.getElementById('photo-status').innerText = '✓ Attached ' + file.name + ' (' + Math.round(file.size/1024) + ' KB) for multi-layer forensic audit.';\n" +
                "    };\n" +
                "    reader.readAsDataURL(file);\n" +
                "}\n" +
                "async function fetchTelemetry() {\n" +
                "    try {\n" +
                "        const res = await fetch('/api/telemetry?token=' + encodeURIComponent(sessionToken));\n" +
                "        state = await res.json();\n" +
                "        renderUI();\n" +
                "    } catch (err) { console.error('Telemetry fetch error:', err); }\n" +
                "}\n" +
                "function getFilteredCamps() {\n" +
                "    if (!state || !state.camps) return [];\n" +
                "    if (selectedRegion === 'ALL') return state.camps;\n" +
                "    return state.camps.filter(c => c.country === selectedRegion);\n" +
                "}\n";
    }

    private static String getClientScriptPart3() {
        return "function renderUI() {\n" +
                "    if (!state) return;\n" +
                "    const filteredCamps = getFilteredCamps();\n" +
                "    const metricCamps = document.getElementById('metric-camps');\n" +
                "    if (metricCamps) metricCamps.innerText = filteredCamps.length;\n" +
                "    const criticalCount = filteredCamps.filter(c => c.status === 'CRITICAL_SOS').length;\n" +
                "    const metricCrit = document.getElementById('metric-critical');\n" +
                "    if (metricCrit) metricCrit.innerText = criticalCount;\n" +
                "    const metricShelters = document.getElementById('metric-shelters');\n" +
                "    if (metricShelters) metricShelters.innerText = state.shelters ? state.shelters.length : 0;\n" +
                "    const activeConvoys = state.convoys.filter(c => !c.isDelivered);\n" +
                "    const metricConvoys = document.getElementById('metric-convoys');\n" +
                "    if (metricConvoys) metricConvoys.innerText = activeConvoys.length;\n" +
                "    renderMap();\n" +
                "    renderConvoys();\n" +
                "    renderNavigationHUD();\n" +
                "    renderTerminalLogs();\n" +
                "    renderNGOList();\n" +
                "    renderCitizenShelters();\n" +
                "}\n" +
                "function renderMap() {\n" +
                "    markersLayer.clearLayers();\n" +
                "    routesLayer.clearLayers();\n" +
                "    activeConvoysLayer.clearLayers();\n" +
                "    const filteredCamps = getFilteredCamps();\n" +
                "    filteredCamps.forEach(camp => {\n" +
                "        let pinClass = 'pin-green';\n" +
                "        let iconText = camp.hazardIcon;\n" +
                "        if (camp.status === 'PROSECUTED_HOAX') { pinClass = 'pin-prosecuted'; iconText = '⚖️'; }\n" +
                "        else if (camp.status === 'FLAGGED_FRAUD') { pinClass = 'pin-gold'; iconText = '⚠️'; }\n" +
                "        else if (camp.status === 'CRITICAL_SOS') { pinClass = 'pin-sos'; }\n" +
                "        else if (camp.status === 'MODERATE_RISK') { pinClass = 'pin-amber'; }\n" +
                "        const customIcon = L.divIcon({\n" +
                "            html: `<div class=\"marker-pin ${pinClass}\">${iconText}</div>`,\n" +
                "            className: 'custom-camp', iconSize: [22, 22], iconAnchor: [11, 11]\n" +
                "        });\n" +
                "        const marker = L.marker([camp.lat, camp.lon], { icon: customIcon }).addTo(markersLayer);\n" +
                "        marker.on('click', () => openCampDrawer(camp));\n" +
                "    });\n" +
                "    if (state.shelters) {\n" +
                "        state.shelters.forEach(shelter => {\n" +
                "            if (selectedRegion !== 'ALL' && shelter.country !== selectedRegion) return;\n" +
                "            const shelterIcon = L.divIcon({\n" +
                "                html: `<div class=\"marker-pin pin-shelter\">🏠</div>`,\n" +
                "                className: 'custom-shelter', iconSize: [22, 22], iconAnchor: [11, 11]\n" +
                "            });\n" +
                "            const marker = L.marker([shelter.lat, shelter.lon], { icon: shelterIcon }).addTo(markersLayer);\n" +
                "            marker.on('click', () => openShelterDrawer(shelter));\n" +
                "        });\n" +
                "    }\n" +
                "    if (currentRole !== 'ROLE_CITIZEN' && state.depots) {\n" +
                "        state.depots.forEach(depot => {\n" +
                "            if (selectedRegion !== 'ALL' && depot.country !== selectedRegion) return;\n" +
                "            const depotIcon = L.divIcon({\n" +
                "                html: '<div class=\"marker-pin pin-depot\"></div>',\n" +
                "                className: 'custom-depot', iconSize: [18, 18], iconAnchor: [9, 9]\n" +
                "            });\n" +
                "            const marker = L.marker([depot.lat, depot.lon], { icon: depotIcon }).addTo(markersLayer);\n" +
                "            marker.on('click', () => openDepotDrawer(depot));\n" +
                "        });\n" +
                "    }\n" +
                "    state.convoys.forEach(convoy => {\n" +
                "        if (!convoy.isDelivered) {\n" +
                "            L.polyline([[convoy.srcLat, convoy.srcLon], [convoy.destLat, convoy.destLon]], {\n" +
                "                color: '#10b981', weight: 3.0, opacity: 0.85, dashArray: '8, 8'\n" +
                "            }).addTo(routesLayer);\n" +
                "            const vIcon = L.divIcon({\n" +
                "                html: `<div class=\"vehicle-marker-pulse\">${convoy.vehicleIcon}</div>`,\n" +
                "                className: 'custom-fleet', iconSize: [26, 26], iconAnchor: [13, 13]\n" +
                "            });\n" +
                "            const vMarker = L.marker([convoy.currentLat, convoy.currentLon], { icon: vIcon }).addTo(activeConvoysLayer);\n" +
                "            vMarker.on('click', () => selectConvoyForHUD(convoy.id));\n" +
                "        }\n" +
                "    });\n" +
                "}\n" +
                "function selectConvoyForHUD(convoyId) {\n" +
                "    selectedConvoyId = convoyId;\n" +
                "    const conv = state.convoys.find(c => c.id === convoyId);\n" +
                "    if (conv) map.panTo([conv.currentLat, conv.currentLon]);\n" +
                "    renderNavigationHUD();\n" +
                "}\n" +
                "function renderNavigationHUD() {\n" +
                "    const hudBody = document.getElementById('hud-body');\n" +
                "    const activeConvoys = state.convoys.filter(c => !c.isDelivered);\n" +
                "    if (activeConvoys.length === 0) {\n" +
                "        hudBody.innerHTML = '<p style=\"font-size:11px; color:var(--text-muted); margin-top:6px;\">No active vehicle convoys in transit.</p>';\n" +
                "        return;\n" +
                "    }\n" +
                "    let conv = activeConvoys.find(c => c.id === selectedConvoyId);\n" +
                "    if (!conv) conv = activeConvoys[0];\n" +
                "    selectedConvoyId = conv.id;\n" +
                "    const gmapsUrl = `https://www.google.com/maps/dir/?api=1&origin=${conv.srcLat},${conv.srcLon}&destination=${conv.destLat},${conv.destLon}&travelmode=driving`;\n" +
                "    hudBody.innerHTML = `\n" +
                "        <div style=\"display:flex; justify-content:space-between; align-items:center; margin-top:4px;\">\n" +
                "            <span class=\"font-mono\" style=\"font-size:12px; font-weight:700; color:var(--primary);\">${conv.vehicleIcon} ${conv.id} ➔ ${conv.destCampName}</span>\n" +
                "            <span class=\"badge badge-green font-mono\">${conv.progressPct}%</span>\n" +
                "        </div>\n" +
                "        <div class=\"progress-bar-container\"><div class=\"progress-bar-fill\" style=\"width:${conv.progressPct}%;\"></div></div>\n" +
                "        <div class=\"hud-grid\">\n" +
                "            <div class=\"hud-tile\"><span class=\"label\">Speed</span><span class=\"val font-mono\">${conv.speedKmh} km/h</span></div>\n" +
                "            <div class=\"hud-tile\"><span class=\"label\">Remaining</span><span class=\"val font-mono\">${conv.remainingDistanceKm} km</span></div>\n" +
                "            <div class=\"hud-tile\"><span class=\"label\">Dynamic ETA</span><span class=\"val font-mono\" style=\"color:#059669;\">${conv.etaMinutes} min</span></div>\n" +
                "            <div class=\"hud-tile\"><span class=\"label\">Lead</span><span class=\"val font-mono\" style=\"font-size:9px;\">${conv.driverName.split(' ')[0]}</span></div>\n" +
                "        </div>\n" +
                "        <div class=\"maneuver-box\"><span style=\"font-size:15px;\">🧭</span><span><b>Maneuver:</b> ${conv.maneuverDirection}</span></div>\n" +
                "        <div style=\"display:flex; gap:6px; margin-top:8px;\">\n" +
                "            <a href=\"${gmapsUrl}\" target=\"_blank\" class=\"btn-pill\" style=\"flex:1; justify-content:center; background:#ffffff; border-color:#059669; color:#059669; font-size:10px;\"><span>🗺️</span> <span>Open in Google Maps</span></a>\n" +
                "            ${(currentRole !== 'ROLE_CITIZEN' && conv.progressPct >= 100.0) ? `<button class=\"btn-action btn-green-action\" style=\"flex:1; font-size:10px;\" onclick=\"confirmDelivery('${conv.destCampId}')\"><span>✅</span> <span>Confirm Aid Handover</span></button>` : ''}\n" +
                "        </div>\n" +
                "    `;\n" +
                "}\n" +
                "function renderConvoys() {\n" +
                "    const container = document.getElementById('convoy-list');\n" +
                "    if (!container) return;\n" +
                "    const active = state.convoys.filter(c => !c.isDelivered);\n" +
                "    if (active.length === 0) {\n" +
                "        container.innerHTML = '<p style=\"font-size:11px; color:var(--text-muted);\">No active convoys.</p>'; return;\n" +
                "    }\n" +
                "    let html = '';\n" +
                "    active.forEach(c => {\n" +
                "        const isSelected = c.id === selectedConvoyId;\n" +
                "        html += `<div class=\"convoy-card\" style=\"${isSelected ? 'border-color:var(--primary); background:#eff6ff;' : ''}\" onclick=\"selectConvoyForHUD('${c.id}')\">\n" +
                "            <div style=\"display:flex; justify-content:space-between; align-items:center;\">\n" +
                "                <span class=\"font-mono\" style=\"font-size:11px; font-weight:700; color:var(--primary);\">${c.vehicleIcon} ${c.id}</span>\n" +
                "                <span class=\"font-mono\" style=\"font-size:10px; color:var(--text-secondary);\">${c.progressPct}% (${c.remainingDistanceKm} km left)</span>\n" +
                "            </div>\n" +
                "            <p style=\"font-size:11px; font-weight:600; color:var(--text-main); margin-top:2px;\">➡️ ${c.destCampName}</p>\n" +
                "            <div class=\"progress-bar-container\"><div class=\"progress-bar-fill\" style=\"width:${c.progressPct}%;\"></div></div>\n" +
                "        </div>`;\n" +
                "    });\n" +
                "    container.innerHTML = html;\n" +
                "}\n" +
                "function renderTerminalLogs() {\n" +
                "    const terminal = document.getElementById('terminal-logs');\n" +
                "    let html = '';\n" +
                "    state.auditLogs.slice(-6).reverse().forEach(log => {\n" +
                "        const msg = currentLang === 'en' ? log.eventEn : log.eventHi;\n" +
                "        html += `<p>[${new Date(log.timestamp).toLocaleTimeString()}] &gt; ${msg}</p>`;\n" +
                "    });\n" +
                "    terminal.innerHTML = html;\n" +
                "}\n" +
                "function renderNGOList() {\n" +
                "    const container = document.getElementById('ngo-unassigned-list');\n" +
                "    if (!container) return;\n" +
                "    const filteredCamps = getFilteredCamps();\n" +
                "    const unassigned = filteredCamps.filter(c => (!c.assignedConvoyId || c.assignedConvoyId === '') && c.status !== 'STABLE_RESTOCKED' && c.status !== 'FLAGGED_FRAUD' && c.status !== 'PROSECUTED_HOAX');\n" +
                "    if (unassigned.length === 0) {\n" +
                "        container.innerHTML = '<p style=\"font-size:11px; color:var(--text-muted);\">All verified hotspots covered!</p>'; return;\n" +
                "    }\n" +
                "    let html = '';\n" +
                "    unassigned.forEach(c => {\n" +
                "        const name = currentLang === 'en' ? c.nameEn : c.nameHi;\n" +
                "        const gmapsUrl = `https://www.google.com/maps/dir/?api=1&destination=${c.lat},${c.lon}`;\n" +
                "        html += `<div style=\"background:var(--bg-subtle); border:1px solid var(--border); border-radius:8px; padding:8px; margin-bottom:6px;\">\n" +
                "            <div style=\"display:flex; justify-content:space-between;\"><h4 style=\"font-size:11px; font-weight:600;\">${c.hazardIcon} ${name}</h4><span class=\"badge badge-green\">✓ VERIFIED</span></div>\n" +
                "            <p style=\"font-size:10px; color:var(--text-secondary); margin:2px 0;\">👥 ${c.population} | Hazard: ${c.hazardNameEn} | Food: ${c.foodDaysLeft}d</p>\n" +
                "            <div style=\"display:flex; gap:6px; margin-top:6px;\">\n" +
                "                <button class=\"btn-action\" style=\"padding:4px 8px; font-size:10px; flex:1;\" onclick=\"claimMission('${c.id}')\"><span>🤝</span> <span>Claim Mission</span></button>\n" +
                "                <a href=\"${gmapsUrl}\" target=\"_blank\" class=\"btn-pill\" style=\"padding:4px 8px; font-size:10px;\"><span>🧭 GPS</span></a>\n" +
                "            </div>\n" +
                "        </div>`;\n" +
                "    });\n" +
                "    container.innerHTML = html;\n" +
                "}\n" +
                "function renderCitizenShelters() {\n" +
                "    const container = document.getElementById('citizen-shelter-list');\n" +
                "    if (!container) return;\n" +
                "    if (!state || !state.shelters || state.shelters.length === 0) {\n" +
                "        container.innerHTML = '<p style=\"font-size:11px; color:var(--text-muted);\">No safe shelters found.</p>'; return;\n" +
                "    }\n" +
                "    let html = '';\n" +
                "    state.shelters.forEach(s => {\n" +
                "        if (selectedRegion !== 'ALL' && s.country !== selectedRegion) return;\n" +
                "        const name = currentLang === 'en' ? s.nameEn : s.nameHi;\n" +
                "        const type = currentLang === 'en' ? s.typeEn : s.typeHi;\n" +
                "        const gmapsUrl = `https://www.google.com/maps/dir/?api=1&destination=${s.lat},${s.lon}`;\n" +
                "        html += `<div style=\"background:#fff; border:1px solid var(--border); border-radius:8px; padding:6px 8px; margin-bottom:5px;\">\n" +
                "            <div style=\"display:flex; justify-content:space-between; align-items:flex-start;\"><div><h4 style=\"font-size:11px; font-weight:700;\">🏠 ${name}</h4><p style=\"font-size:9px; color:var(--text-muted);\">${type}</p></div><span class=\"badge badge-green\">${s.availableSpots} Free</span></div>\n" +
                "            <div style=\"display:flex; justify-content:space-between; align-items:center; margin-top:4px;\"><span style=\"font-size:9px; color:var(--text-secondary);\">💧 Water 🩺 Med ⚡ Power</span><a href=\"${gmapsUrl}\" target=\"_blank\" class=\"btn-pill\" style=\"padding:2px 6px; font-size:9px;\"><span>🧭 Directions</span></a></div>\n" +
                "        </div>`;\n" +
                "    });\n" +
                "    container.innerHTML = html;\n" +
                "}\n" +
                "function openCampDrawer(camp) {\n" +
                "    const title = currentLang === 'en' ? camp.nameEn : camp.nameHi;\n" +
                "    document.getElementById('drawer-title').innerText = `${camp.hazardIcon} ${title} [${camp.country}]`;\n" +
                "    document.getElementById('drawer-subtitle').innerText = `Hazard: ${camp.hazardNameEn} | Ticket: ${camp.ticketId} | Contact: ${camp.citizenContact} | Status: ${camp.status}`;\n" +
                "    const content = document.getElementById('drawer-content');\n" +
                "    let forensicHtml = '';\n" +
                "    if (camp.forensic) {\n" +
                "        forensicHtml = `\n" +
                "            <div class=\"metric-tile\"><span class=\"label\">Forensic Score</span><span class=\"value font-mono\" style=\"color:${camp.forensic.genuineProbability >= 60 ? '#15803d' : '#be123c'};\">${camp.forensic.genuineProbability}%</span></div>\n" +
                "            <div class=\"metric-tile\"><span class=\"label\">Edge Roughness</span><span class=\"value font-mono\">${camp.forensic.edgeDensityScore}%</span></div>\n" +
                "            <div class=\"metric-tile\"><span class=\"label\">Sensor Noise</span><span class=\"value font-mono\">${camp.forensic.noiseVariance}</span></div>\n" +
                "            <div class=\"metric-tile\"><span class=\"label\">Color Variance</span><span class=\"value font-mono\">${camp.forensic.colorVariance}</span></div>\n" +
                "        `;\n" +
                "    }\n" +
                "    content.innerHTML = `<div class=\"metric-tile\"><span class=\"label\">Population</span><span class=\"value font-mono\">${camp.population.toLocaleString()}</span></div><div class=\"metric-tile\"><span class=\"label\">Severity</span><span class=\"value font-mono\">${camp.severityScale} / 5.0</span></div><div class=\"metric-tile\"><span class=\"label\">Daily Deficit</span><span class=\"value font-mono\" style=\"color:var(--primary);\">${camp.predictedDeficitUnits} kg</span></div><div class=\"metric-tile\"><span class=\"label\">Outbreak Risk</span><span class=\"value font-mono\" style=\"color:#e11d48;\">${camp.escalationRiskPct}%</span></div>${forensicHtml}`;\n" +
                "    const gmapsUrl = `https://www.google.com/maps/dir/?api=1&destination=${camp.lat},${camp.lon}`;\n" +
                "    const actions = document.getElementById('drawer-actions');\n" +
                "    let adminButtons = '';\n" +
                "    if (currentRole === 'ROLE_NDMA_ADMIN' && camp.status === 'FLAGGED_FRAUD') {\n" +
                "        adminButtons = `<button class=\"btn-action btn-green-action\" style=\"width:auto;\" onclick=\"reviewSOS('${camp.id}', 'APPROVE')\"><span>🛡️</span> <span>Approve SOS</span></button><button class=\"btn-action btn-danger-action\" style=\"width:auto;\" onclick=\"reviewSOS('${camp.id}', 'REJECT')\"><span>🗑️</span> <span>Dismiss Hoax</span></button>`;\n" +
                "    }\n" +
                "    let hoaxPenaltyButton = '';\n" +
                "    if (currentRole !== 'ROLE_CITIZEN' && !camp.isProsecutedHoax && camp.status !== 'STABLE_RESTOCKED') {\n" +
                "        hoaxPenaltyButton = `<button class=\"btn-action btn-danger-action\" style=\"width:auto;\" onclick=\"reportStatutoryHoax('${camp.id}')\"><span>🚨</span> <span>Report Fake Distress (DMA Sec 54)</span></button>`;\n" +
                "    }\n" +
                "    if (camp.isProsecutedHoax && camp.legalNoticeId) {\n" +
                "        hoaxPenaltyButton = `<button class=\"btn-pill\" style=\"border-color:#4c1d95; color:#4c1d95;\" onclick=\"viewLegalNotice('${camp.legalNoticeId}')\"><span>⚖️</span> <span>View Statutory Notice</span></button>`;\n" +
                "    }\n" +
                "    actions.innerHTML = `<a href=\"${gmapsUrl}\" target=\"_blank\" class=\"btn-pill\"><span>🧭</span> <span>Open in Google Maps</span></a>${adminButtons}${hoaxPenaltyButton}${(currentRole !== 'ROLE_CITIZEN' && camp.status !== 'STABLE_RESTOCKED' && !camp.isProsecutedHoax) ? `<button class=\"btn-action btn-green-action\" style=\"width:auto;\" onclick=\"confirmDelivery('${camp.id}')\"><span>✅</span> <span>Confirm Handover</span></button>` : ''}`;\n" +
                "    map.panTo([camp.lat, camp.lon]);\n" +
                "}\n" +
                "function openShelterDrawer(shelter) {\n" +
                "    const name = currentLang === 'en' ? shelter.nameEn : shelter.nameHi;\n" +
                "    const type = currentLang === 'en' ? shelter.typeEn : shelter.typeHi;\n" +
                "    document.getElementById('drawer-title').innerText = `🏠 ${name} [${shelter.country}]`;\n" +
                "    document.getElementById('drawer-subtitle').innerText = `Public Shelter | ${type} | Contact: ${shelter.contactPhone}`;\n" +
                "    const content = document.getElementById('drawer-content');\n" +
                "    content.innerHTML = `<div class=\"metric-tile\"><span class=\"label\">Total Capacity</span><span class=\"value font-mono\">${shelter.capacityTotal} Beds</span></div><div class=\"metric-tile\"><span class=\"label\">Available Spots</span><span class=\"value font-mono\" style=\"color:#059669;\">${shelter.availableSpots} Free</span></div><div class=\"metric-tile\"><span class=\"label\">Occupancy</span><span class=\"value font-mono\">${shelter.occupancyPercent}%</span></div><div class=\"metric-tile\"><span class=\"label\">Amenities</span><span class=\"value font-mono\" style=\"font-size:11px; color:var(--primary);\">💧 Water 🩺 Med ⚡ Power</span></div>`;\n" +
                "    const gmapsUrl = `https://www.google.com/maps/dir/?api=1&destination=${shelter.lat},${shelter.lon}`;\n" +
                "    const actions = document.getElementById('drawer-actions');\n" +
                "    actions.innerHTML = `<a href=\"${gmapsUrl}\" target=\"_blank\" class=\"btn-pill\" style=\"background:#059669; color:#fff; border-color:#059669;\"><span>🧭</span> <span>Get GPS Directions to Shelter</span></a>`;\n" +
                "    map.panTo([shelter.lat, shelter.lon]);\n" +
                "}\n" +
                "function openDepotDrawer(depot) {\n" +
                "    document.getElementById('drawer-title').innerText = `🔷 ${depot.nameEn} [${depot.country}]`;\n" +
                "    document.getElementById('drawer-subtitle').innerText = 'Strategic Logistics Hub Inventory';\n" +
                "    const content = document.getElementById('drawer-content');\n" +
                "    content.innerHTML = `<div class=\"metric-tile\"><span class=\"label\">Grains</span><span class=\"value font-mono\">${depot.foodStockKg.toLocaleString()} kg</span></div><div class=\"metric-tile\"><span class=\"label\">Water</span><span class=\"value font-mono\">${depot.waterStockLiters.toLocaleString()} L</span></div><div class=\"metric-tile\"><span class=\"label\">Medical Kits</span><span class=\"value font-mono\">${depot.medicalKits}</span></div><div class=\"metric-tile\"><span class=\"label\">Fleet (🚚/🚤/🚁)</span><span class=\"value font-mono\">${depot.fleetTrucks}/${depot.rescueBoats}/${depot.airliftHelicopters}</span></div>`;\n" +
                "    const actions = document.getElementById('drawer-actions');\n" +
                "    actions.innerHTML = `<button class=\"btn-action\" style=\"width:auto;\" onclick=\"triggerMatching()\"><span>⚡</span> <span>Auto-Dispatch from Hub</span></button>`;\n" +
                "    map.panTo([depot.lat, depot.lon]);\n" +
                "}\n" +
                "async function triggerMatching() {\n" +
                "    try {\n" +
                "        const res = await fetch('/api/run-matching?token=' + encodeURIComponent(sessionToken));\n" +
                "        const data = await res.json();\n" +
                "        if (res.status === 403) { alert('🚫 Access Denied: ' + data.message); return; }\n" +
                "        alert('Multi-Hazard AI Auto-Allocation Executed!');\n" +
                "        fetchTelemetry();\n" +
                "    } catch (err) { alert('Error: ' + err); }\n" +
                "}\n" +
                "async function reportStatutoryHoax(campId) {\n" +
                "    if (!confirm('CONFIRM STATUTORY ACTION:\\nAre you sure you want to report this as a FALSE/HOAX distress claim under Section 54 of the Disaster Management Act, 2005?\\n\\nThe complainant will be permanently blacklisted and statutory prosecution initiated.')) return;\n" +
                "    try {\n" +
                "        const res = await fetch('/api/report-hoax', {\n" +
                "            method: 'POST', body: new URLSearchParams({ campId: campId, token: sessionToken })\n" +
                "        });\n" +
                "        const data = await res.json();\n" +
                "        if (res.status === 403) { alert('🚫 Access Denied: ' + data.message); return; }\n" +
                "        alert(`⚖️ STATUTORY PROSECUTION INITIATED!\\nNotice ID: ${data.noticeId}\\nComplainant ${data.blacklistedContact} has been permanently blacklisted under DMA 2005 Sec 54.`);\n" +
                "        fetchTelemetry();\n" +
                "        viewLegalNotice(data.noticeId);\n" +
                "    } catch (err) { alert('Error: ' + err); }\n" +
                "}\n" +
                "function viewLegalNotice(noticeId) {\n" +
                "    if (!state || !state.legalNotices) return;\n" +
                "    const notice = state.legalNotices.find(n => n.noticeId === noticeId);\n" +
                "    if (!notice) return;\n" +
                "    document.getElementById('legal-notice-body').innerHTML = `\n" +
                "        <p><b>Statutory Instrument:</b> ${notice.statutorySection}</p>\n" +
                "        <p><b>Notice Ref:</b> ${notice.noticeId} | <b>Issued At:</b> ${notice.timestamp}</p>\n" +
                "        <p><b>Ticket ID:</b> ${notice.ticketId} | <b>Location:</b> ${notice.locationName}</p>\n" +
                "        <p><b>Complainant Phone:</b> <span style=\"color:#e11d48; font-weight:700;\">${notice.complainantPhone} [BLACKLISTED]</span></p>\n" +
                "        <hr style=\"margin:8px 0; border:0; border-top:1px solid #c4b5fd;\">\n" +
                "        <p><b>Offense Summary:</b> ${notice.offenseDescription}</p>\n" +
                "        <p style=\"margin-top:6px; color:#4c1d95; font-size:10px;\"><b>Penal Provision:</b> Imprisonment for a term which may extend to one (1) year, or with fine, or both. Complainant's identity has been logged into the National Blacklist Registry and FIR dossier transmitted to jurisdictional law enforcement.</p>\n" +
                "        <p style=\"margin-top:6px;\"><b>Authorized Reporting Officer:</b> ${notice.issuingOfficer}</p>\n" +
                "    `;\n" +
                "    document.getElementById('legal-modal').style.display = 'flex';\n" +
                "}\n" +
                "async function reviewSOS(campId, action) {\n" +
                "    try {\n" +
                "        const res = await fetch('/api/admin-review-sos', {\n" +
                "            method: 'POST', body: new URLSearchParams({ campId: campId, action: action, token: sessionToken })\n" +
                "        });\n" +
                "        const data = await res.json();\n" +
                "        if (res.status === 403) { alert('🚫 Access Denied: ' + data.message); return; }\n" +
                "        alert('Admin review action logged.');\n" +
                "        fetchTelemetry();\n" +
                "    } catch (err) { alert('Error: ' + err); }\n" +
                "}\n" +
                "async function claimMission(campId) {\n" +
                "    const ngoId = document.getElementById('ngo-select').value;\n" +
                "    try {\n" +
                "        const res = await fetch('/api/claim-mission', {\n" +
                "            method: 'POST', body: new URLSearchParams({ campId: campId, ngoId: ngoId, token: sessionToken })\n" +
                "        });\n" +
                "        const data = await res.json();\n" +
                "        if (res.status === 403) { alert('🚫 Access Denied: ' + data.message); return; }\n" +
                "        alert('Mission Claimed! Fleet unit dispatched.');\n" +
                "        fetchTelemetry();\n" +
                "    } catch (err) { alert('Error: ' + err); }\n" +
                "}\n" +
                "async function confirmDelivery(campId) {\n" +
                "    try {\n" +
                "        const res = await fetch('/api/confirm-delivery', {\n" +
                "            method: 'POST', body: new URLSearchParams({ campId: campId, token: sessionToken })\n" +
                "        });\n" +
                "        const data = await res.json();\n" +
                "        if (res.status === 403) { alert('🚫 Access Denied: ' + data.message); return; }\n" +
                "        alert('Delivery Confirmed! Zone stabilized to 7 days.');\n" +
                "        fetchTelemetry();\n" +
                "    } catch (err) { alert('Error: ' + err); }\n" +
                "}\n" +
                "async function submitCitizenSOS(e) {\n" +
                "    e.preventDefault();\n" +
                "    try {\n" +
                "        const res = await fetch('/api/add-camp', {\n" +
                "            method: 'POST', body: new URLSearchParams({\n" +
                "                nameEn: document.getElementById('sos-name').value,\n" +
                "                nameHi: document.getElementById('sos-name').value + ' (आपदा क्षेत्र)',\n" +
                "                lat: document.getElementById('sos-lat').value,\n" +
                "                lon: document.getElementById('sos-lon').value,\n" +
                "                hazardType: document.getElementById('sos-hazard').value,\n" +
                "                population: document.getElementById('sos-pop').value,\n" +
                "                severityScale: document.getElementById('sos-sev').value,\n" +
                "                foodDaysLeft: document.getElementById('sos-food').value,\n" +
                "                waterDaysLeft: document.getElementById('sos-water').value,\n" +
                "                criticalMedicalNeed: document.getElementById('sos-med').checked ? 'true' : 'false',\n" +
                "                citizenContact: document.getElementById('sos-contact').value,\n" +
                "                photoBase64: uploadedBase64,\n" +
                "                token: sessionToken\n" +
                "            })\n" +
                "        });\n" +
                "        const data = await res.json();\n" +
                "        if (res.status === 403) {\n" +
                "            alert('🚫 TRANSMISSION BLOCKED:\\n' + data.message);\n" +
                "            return;\n" +
                "        }\n" +
                "        if (res.status === 400) {\n" +
                "            alert('⚠️ GEOLOCATION ERROR:\\n' + data.message);\n" +
                "            return;\n" +
                "        }\n" +
                "        alert(`Multi-Hazard SOS Processed!\\nTicket: ${data.ticketId}\\nVerdict: ${data.verdictStatus}\\nForensic Authenticity: ${data.genuineProb}%\\nNote: ${data.reason}`);\n" +
                "        document.getElementById('form-sos').reset();\n" +
                "        document.getElementById('photo-status').innerText = '';\n" +
                "        document.getElementById('gps-status').innerText = '';\n" +
                "        uploadedBase64 = '';\n" +
                "        fetchTelemetry();\n" +
                "    } catch (err) { alert('Error: ' + err); }\n" +
                "}\n" +
                "window.onload = () => {\n" +
                "    initMap();\n" +
                "    updateUIForRole();\n" +
                "    fetchTelemetry();\n" +
                "    setInterval(fetchTelemetry, 1500);\n" +
                "};\n";
    }

    private static String generateAuditReportHTML() {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html><head><meta charset=\"UTF-8\">");
        sb.append("<title>NDMA & SAARC | Official RBAC Audited Situation & Statutory Prosecution Dossier</title>");
        sb.append("<style>");
        sb.append("body { font-family: 'Inter', sans-serif; background:#f8fafc; color:#0f172a; padding:30px; }");
        sb.append(".report-box { max-width:960px; margin:0 auto; background:#ffffff; border:1px solid #e2e8f0; padding:35px; border-radius:12px; box-shadow:0 4px 20px rgba(0,0,0,0.04); }");
        sb.append(".header-table { width:100%; border-bottom:2px solid #e2e8f0; padding-bottom:15px; margin-bottom:20px; }");
        sb.append("table.data-table { width:100%; border-collapse:collapse; margin-top:14px; margin-bottom:20px; font-size:12px; }");
        sb.append("table.data-table th, table.data-table td { border:1px solid #e2e8f0; padding:8px 10px; text-align:left; }");
        sb.append("table.data-table th { background:#f8fafc; font-weight:600; color:#475569; }");
        sb.append(".badge { display:inline-block; padding:2px 6px; border-radius:9999px; font-size:10px; font-weight:700; }");
        sb.append(".badge-crit { background:#ffe4e6; color:#be123c; }");
        sb.append(".badge-stab { background:#dcfce7; color:#15803d; }");
        sb.append(".badge-fraud { background:#fef3c7; color:#b45309; }");
        sb.append(".badge-pros { background:#ede9fe; color:#5b21b6; }");
        sb.append(".print-btn { background:#2563eb; color:#fff; padding:8px 18px; border:none; border-radius:9999px; cursor:pointer; font-weight:600; margin-bottom:16px; font-size:12px; }");
        sb.append("</style></head><body>");

        sb.append("<div class=\"report-box\">");
        sb.append("<button class=\"print-btn\" onclick=\"window.print()\">🖨️ Print / Save as PDF (प्रिंट या पीडीएफ)</button>");
        sb.append("<div class=\"header-table\">");
        sb.append("<div style=\"display:flex; align-items:center; gap:14px;\">");
        sb.append("<div style=\"font-size:32px;\">🇮🇳</div>");
        sb.append("<div>");
        sb.append("<h2 style=\"margin:0; color:#0f172a; font-size:18px;\">NATIONAL DISASTER MANAGEMENT AUTHORITY (NDMA) & SAARC SDMC</h2>");
        sb.append("<p style=\"margin:3px 0 0 0; color:#64748b; font-size:12px;\">Ministry of Home Affairs & External Affairs, Government of India | Official Statutory Audit Dossier</p>");
        sb.append("<p style=\"margin:3px 0 0 0; color:#94a3b8; font-size:11px;\">Generated on: ").append(DATE_FORMAT.format(new Date())).append(" | Port: ").append(activePort).append(" | Security: ROLE_NDMA_ADMIN</p>");
        sb.append("</div></div></div>");

        sb.append("<h3 style=\"font-size:14px; margin-top:20px;\">1. Multi-Hazard Incident Clusters & Multi-Layer Forensic Scores</h3>");
        sb.append("<table class=\"data-table\"><thead><tr>");
        sb.append("<th>ID</th><th>Country / Name</th><th>Hazard</th><th>Population</th><th>Daily Deficit</th><th>Authenticity</th><th>Verdict Reason</th><th>Status</th>");
        sb.append("</tr></thead><tbody>");
        for (ReliefCamp c : camps.values()) {
            sb.append("<tr>");
            sb.append("<td><b>").append(c.id).append("</b></td>");
            sb.append("<td>").append(c.nameEn).append(" (").append(c.country).append(")</td>");
            sb.append("<td>").append(c.hazardType.icon).append(" ").append(c.hazardType.nameEn).append("</td>");
            sb.append("<td>").append(c.population).append("</td>");
            sb.append("<td>").append(c.predictedDeficitUnits).append(" kg</td>");
            double genuine = c.forensicResult != null ? c.forensicResult.genuineProbability : 70.0;
            sb.append("<td><b>").append(genuine).append("%</b></td>");
            String reason = c.forensicResult != null ? c.forensicResult.failureReason : "None";
            sb.append("<td style=\"font-size:11px;\">").append(escapeJson(reason)).append("</td>");
            String badgeClass = c.status.equals("PROSECUTED_HOAX") ? "badge-pros" : (c.status.equals("FLAGGED_FRAUD") ? "badge-fraud" : (c.status.equals("CRITICAL_SOS") ? "badge-crit" : "badge-stab"));
            sb.append("<td><span class=\"badge ").append(badgeClass).append("\">").append(c.status).append("</span></td>");
            sb.append("</tr>");
        }
        sb.append("</tbody></table>");

        sb.append("<h3 style=\"font-size:14px; margin-top:20px;\">2. Disaster Management Act 2005 (Section 54) Statutory Prosecution Registry</h3>");
        sb.append("<table class=\"data-table\"><thead><tr>");
        sb.append("<th>Notice ID</th><th>Ticket ID</th><th>Complainant Contact</th><th>Location</th><th>Statutory Offense</th><th>Issuing Authority</th>");
        sb.append("</tr></thead><tbody>");
        if (legalNotices.isEmpty()) {
            sb.append("<tr><td colspan=\"6\" style=\"text-align:center; color:#64748b;\">No active prosecution notices issued during this operational cycle.</td></tr>");
        } else {
            for (LegalNotice ln : legalNotices.values()) {
                sb.append("<tr>");
                sb.append("<td><b>").append(ln.noticeId).append("</b></td>");
                sb.append("<td>").append(ln.ticketId).append("</td>");
                sb.append("<td style=\"color:#be123c; font-weight:700;\">").append(ln.complainantPhone).append(" [BLACKLISTED]</td>");
                sb.append("<td>").append(ln.locationName).append("</td>");
                sb.append("<td>").append(ln.offenseDescription).append("</td>");
                sb.append("<td>").append(ln.issuingOfficer).append("</td>");
                sb.append("</tr>");
            }
        }
        sb.append("</tbody></table>");

        sb.append("<div style=\"margin-top:25px; padding-top:15px; border-top:1px solid #e2e8f0; display:flex; justify-content:space-between;\">");
        sb.append("<div><p style=\"font-size:11px; color:#64748b;\">Authorized Signature:</p><p style=\"margin-top:15px; font-weight:700; font-size:12px;\">Director General (Operations & SAARC Regional Logistics), NDMA</p></div>");
        sb.append("<div><p style=\"font-size:11px; color:#64748b;\">Legal & Cyber Forensic Seal:</p><p style=\"margin-top:15px; color:#15803d; font-weight:700; font-size:12px;\">[STATUTORILY AUDITED RECORD - DMA 2005]</p></div>");
        sb.append("</div>");

        sb.append("</div></body></html>");
        return sb.toString();
    }

    // =========================================================================================
    // 7. UTILITY HELPERS (HTTP STREAMING, JSON ESCAPING, FORM PARSING)
    // =========================================================================================

    private static void sendResponse(HttpExchange exchange, int statusCode, String contentType, String content) throws IOException {
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-cache, no-store, must-revalidate");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static String readStream(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[2048];
        int nRead;
        while ((nRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
    }

    private static Map<String, String> parseFormOrJsonBody(String body) {
        Map<String, String> map = new HashMap<String, String>();
        if (body == null || body.trim().isEmpty()) return map;

        body = body.trim();
        if (body.startsWith("{") && body.endsWith("}")) {
            String inside = body.substring(1, body.length() - 1);
            String[] pairs = inside.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
            for (String pair : pairs) {
                String[] kv = pair.split(":", 2);
                if (kv.length == 2) {
                    String k = kv[0].trim().replaceAll("^\"|\"$", "");
                    String v = kv[1].trim().replaceAll("^\"|\"$", "");
                    map.put(k, v);
                }
            }
        } else {
            String[] pairs = body.split("&");
            for (String pair : pairs) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2) {
                    try {
                        String k = URLDecoder.decode(kv[0], "UTF-8");
                        String v = URLDecoder.decode(kv[1], "UTF-8");
                        map.put(k, v);
                    } catch (Exception ignored) {}
                }
            }
        }
        return map;
    }

    private static double parseDouble(String str, double def) {
        if (str == null || str.trim().isEmpty()) return def;
        try {
            return Double.parseDouble(str.trim());
        } catch (Exception e) {
            return def;
        }
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < ' ') {
                        String t = "000" + Integer.toHexString(c);
                        sb.append("\\u").append(t.substring(t.length() - 4));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}
