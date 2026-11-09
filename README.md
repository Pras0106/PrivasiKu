# PrivasiKu: Enterprise Mobile Privacy & Security Audit Platform

> **Capstone Project & Mobile Security Architecture**  
> Aligned with Indonesia's **Personal Data Protection Law (UU PDP No. 27/2022)** and **OWASP Mobile Top 10 Security Standards**.

---

## 1. Executive Summary & Problem Statement

Modern mobile operating systems grant applications vast access to intimate personal telemetry—GPS geolocations, SMS authentication codes (OTP), camera feeds, address books, and microphone audio. In Indonesia, the enactment of **UU PDP No. 27/2022** requires data controllers to implement zero-trust data protection principles and empowers Indonesian citizens with fundamental rights:
1. **Hak Mendapatkan Informasi** (Right to Information - Pasal 5)
2. **Hak Memperbaiki & Memperbarui Data** (Right to Rectification - Pasal 6)
3. **Hak Menghapus & Memusnahkan Data** (Right to Erasure - Pasal 8)
4. **Hak Menarik Kembali Persetujuan** (Right to Withdraw Consent - Pasal 9)
5. **Kewajiban Pengendali & Sanksi Denda Kebocoran** (Data Controller Obligations & Penalties - Pasal 35 & 57)

**PrivasiKu** is an end-to-end, production-ready Android security application designed to empower users to inspect permissions locally, compute real-time contextual risk matrices, audit compromised credentials via **Zero-Knowledge $k$-Anonymity cryptography**, verify device hardening (Root, ADB, Screen Lock), and track user privacy literacy improvements via interactive pre/post evaluations.

---

## 2. Technical Stack & Architectural Architecture

- **Language & Runtime:** Kotlin (Target SDK 34 / Android 14+), JDK 17
- **UI Architecture:** Jetpack Compose + Material Design 3 (Strict Dark Mode Slate Palette)
- **Architecture Pattern:** Clean Architecture + MVVM (Data $\rightarrow$ Domain $\rightarrow$ Presentation)
- **Asynchronous & State:** Kotlin Coroutines, StateFlow, SharedFlow
- **Dependency Injection:** Koin 3.5+ (Pure Kotlin DI, zero annotation generation overhead)
- **Local Storage:** Encrypted Room Database powered by **SQLCipher (AES-256)** and hardware-backed `EncryptedSharedPreferences` via Android Keystore
- **Security Protections:** `FLAG_SECURE` window shielding against screen recording/screenshots, strict cleartext blocking (`network_security_config.xml`), and no 3rd-party telemetry trackers.

```
                    ┌──────────────────────────────────────────────┐
                    │       Presentation Layer (Jetpack Compose)   │
                    │   Dashboard │ Permissions │ Breach │ Hardening│
                    └──────────────────────┬───────────────────────┘
                                           │ StateFlow / Events
                    ┌──────────────────────▼───────────────────────┐
                    │               ViewModel Layer                │
                    │ DashboardVM │ PermVM │ BreachVM │ HardeningVM │
                    └──────────────────────┬───────────────────────┘
                                           │ Repository Interfaces
                    ┌──────────────────────▼───────────────────────┐
                    │                 Domain Layer                 │
                    │ SecurityAuditRepository │ PdpLiteracyRepository│
                    └───────────┬──────────────────────┬───────────┘
                                │                      │
            ┌───────────────────▼──┐        ┌──────────▼─────────────────┐
            │   Core Engine Layer  │        │         Data Layer         │
            │ - PermissionRisk     │        │ - Room DB with SQLCipher   │
            │ - BreachChecker (k-A)│        │ - EncryptedSharedPreferences│
            │ - DeviceHardening    │        │ - Zero-Trust OkHttp Client │
            │ - PdpImpactTracker   │        └────────────────────────────┘
            └──────────────────────┘
```

---

## 3. Core Technical Contributions & Mathematical Engines

### A. Contextual Permission Risk Scoring Matrix (`PermissionRiskEngine.kt`)
Unlike generic permission counters, PrivasiKu calculates risk dynamically based on **Contextual Threat Multipliers** ($M$) inspired by OWASP Mobile Top 10 vulnerabilities (e.g. M1: Improper Credential Usage, M6: Inadequate Privacy Controls):

$$\text{App Risk Score} = \min\left(100, \left(\sum W_{\text{base}}\right) \times \prod M_{\text{context}}\right)$$

#### Baseline Weights ($W_{\text{base}}$):
- `ACCESS_BACKGROUND_LOCATION`: $25.0$ pts
- `READ_SMS`: $22.0$ pts
- `RECORD_AUDIO`: $20.0$ pts
- `CAMERA`: $18.0$ pts
- `ACCESS_FINE_LOCATION`: $15.0$ pts
- `READ_CONTACTS`: $15.0$ pts
- `READ_MEDIA_IMAGES`: $12.0$ pts
- `INTERNET`: $5.0$ pts

#### Contextual Risk Multipliers ($M_{\text{context}}$):
1. **Background Location + Internet ($1.6\times$):** Continuous physical movement exfiltration risk.
2. **Microphone (Audio) + Internet ($1.5\times$):** Acoustic eavesdropping and ambient wiretapping risk.
3. **SMS + Contacts + Internet ($1.8\times$):** Account Takeover (ATO) risk via automated OTP interception and address book scraping.
4. **Camera + Internet ($1.4\times$):** Covert visual capture and transmission risk.

#### Device Overall Digital Security Score ($S \in [0, 100]$):
$$S = \max\left(0, 100 - \sum (\text{Normalized App Risk Penalties}) - \text{Device Hardening Penalties}\right)$$

---

### B. Zero-Knowledge $k$-Anonymity Breach Checker (`BreachCheckerEngine.kt`)
To verify compromised credentials without exposing plaintext inputs:
1. **Local Digest:** Computes $\text{SHA-1}(\text{user\_input})$ inside volatile memory.
2. **Prefix Splitting:** Extracts first 5 hexadecimal characters ($\text{hash\_prefix}$) and keeps the remaining 35 characters ($\text{hash\_suffix}$) strictly in RAM.
3. **Anonymized Query:** Calls Have I Been Pwned API over TLS 1.3:
   $$\text{GET } \text{https://api.pwnedpasswords.com/range/}\{\text{hash\_prefix}\}$$
4. **Volatile Local Matching:** Parses the returned suffix list locally to find matches and extract breach frequency counts.
5. **Zero Data Leakage:** Neither plain input nor the full hash ever touches disk storage or leaves device boundaries.

---

### C. System Hardening & Tamper Inspector (`DeviceHardeningInspector.kt`)
Automates low-level firmware and configuration integrity audits:
- **Root & Tamper Detection:** Verifies `/system/xbin/su`, Magisk paths, and `Build.TAGS.contains("test-keys")` ($-30$ pts penalty).
- **Screen Lock Integrity:** Evaluates `KeyguardManager.isDeviceSecure()` ($-20$ pts penalty if unsecured).
- **USB Debugging / ADB Inspection:** Detects `Settings.Global.ADB_ENABLED` ($-15$ pts penalty).
- **Sideloading Policy:** Inspects `packageManager.canRequestPackageInstalls()` ($-10$ pts penalty).

---

### D. UU PDP Literacy & Pre/Post Impact Metrics (`PdpImpactTracker.kt`)
1. **Interactive Educational Modules:** Accordion cards breaking down Articles 5, 6, 8, 9, 35, and 57 of UU PDP No. 27/2022.
2. **Pre-Test & Post-Test Evaluation:** 5-question comprehensive quiz quantifying awareness improvement:
   $$\Delta_{\text{Literasi}} = \text{Score}_{\text{Post-Test}} - \text{Score}_{\text{Pre-Test}}$$

---

## 4. UI/UX Design System (Slate Theme)

The interface enforces strict Dark Mode for military-grade operational aesthetic:
- **Primary Background:** Slate 900 (`#0F172A`)
- **Card/Surface:** Slate 800 (`#1E293B`)
- **Border & Dividers:** Slate 700 (`#334155`)
- **Primary Text:** White (`#F8FAFC`) / Slate 300 (`#CBD5E1`)
- **Status Safe Accent (>80):** Emerald 500 (`#22C55E`)
- **Status Warning Accent (50-79):** Amber 500 (`#F59E0B`)
- **Status Danger Accent (<50):** Crimson 500 (`#EF4444`)

---

## 5. Automated Verification & Unit Tests

The test suite in `app/src/test/java/com/privasiku/` validates all technical contributions:

| Test Class | Focus & Verification Mechanics |
| :--- | :--- |
| `PermissionRiskEngineTest.kt` | Tests base weights, contextual combinations ($1.6\times$ & $1.8\times$ multipliers), and score boundary invariants ($S \in [0, 100]$). |
| `BreachCheckerEngineTest.kt` | Validates NIST standard SHA-1 test vectors, $k$-Anonymity 5/35 string truncation, and mock HTTP suffix parsing. |
| `DeviceHardeningInspectorTest.kt` | Tests root detection logic, Keyguard lock checks, and hardening penalty point calculations. |

---

## 6. Directory Structure

```
PrivasiKu/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/privasiku/
│       │   │   ├── PrivasiKuApplication.kt
│       │   │   ├── di/
│       │   │   │   └── AppModule.kt
│       │   │   ├── core/
│       │   │   │   ├── engine/
│       │   │   │   │   ├── PermissionRiskEngine.kt
│       │   │   │   │   ├── BreachCheckerEngine.kt
│       │   │   │   │   ├── DeviceHardeningInspector.kt
│       │   │   │   │   └── PdpImpactTracker.kt
│       │   │   │   ├── security/
│       │   │   │   │   └── SecurityUtils.kt
│       │   │   │   └── model/
│       │   │   │       ├── AppRiskInfo.kt
│       │   │   │       ├── PermissionRisk.kt
│       │   │   │       ├── DeviceHardeningStatus.kt
│       │   │   │       ├── BreachCheckResult.kt
│       │   │   │       └── PdpLiteracyModel.kt
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   │   ├── PrivasiKuDatabase.kt
│       │   │   │   │   ├── dao/
│       │   │   │   │   └── entity/
│       │   │   │   └── repository/
│       │   │   ├── domain/
│       │   │   │   └── repository/
│       │   │   └── presentation/
│       │   │       ├── MainActivity.kt
│       │   │       ├── theme/
│       │   │       ├── navigation/
│       │   │       ├── common/
│       │   │       ├── dashboard/
│       │   │       ├── permissions/
│       │   │       ├── breach/
│       │   │       └── hardening/
│       │   └── res/
│       └── test/java/com/privasiku/
│           ├── PermissionRiskEngineTest.kt
│           ├── BreachCheckerEngineTest.kt
│           └── DeviceHardeningInspectorTest.kt
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

---

## 7. License & Compliance
Built as an academic Capstone Engineering implementation adhering to **UU PDP No. 27/2022** and **OWASP Mobile Security Testing Guide (MSTG)**.
