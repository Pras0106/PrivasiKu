# PrivasiKu: Platform Audit Privasi & Keamanan Seluler Skala Enterprise

> **Proyek Capstone & Arsitektur Keamanan Seluler**
> Selaras dengan **Undang-Undang Pelindungan Data Pribadi Indonesia (UU PDP No. 27 Tahun 2022)** dan **Standar Keamanan OWASP Mobile Top 10**.

---

## 1. Ringkasan Eksekutif & Pernyataan Masalah

Sistem operasi seluler modern memberikan akses yang luas kepada aplikasi terhadap telemetri pribadi yang sangat sensitif—seperti geolokasi GPS, kode autentikasi SMS (OTP), umpan kamera, buku kontak, dan audio mikrofon. Di Indonesia, berlakunya **UU PDP No. 27 Tahun 2022** mewajibkan pengendali data untuk menerapkan prinsip pelindungan data *zero-trust* serta memberdayakan warga negara Indonesia dengan hak-hak fundamental:

1. **Hak Mendapatkan Informasi** (Pasal 5)
2. **Hak Memperbaiki & Memperbarui Data** (Pasal 6)
3. **Hak Menghapus & Memusnahkan Data** (Pasal 8)
4. **Hak Menarik Kembali Persetujuan** (Pasal 9)
5. **Kewajiban Pengendali & Sanksi Denda Kebocoran** (Pasal 35 & 57)

**PrivasiKu** adalah aplikasi keamanan Android *end-to-end* yang siap produksi, dirancang untuk memberdayakan pengguna dalam memeriksa izin aplikasi secara lokal, menghitung matriks risiko kontekstual secara *real-time*, mengaudit kredensial yang bocor melalui **kriptografi Zero-Knowledge $k$-Anonymity**, memverifikasi pengerasan keamanan perangkat (*device hardening* seperti Root, ADB, dan Kunci Layar), serta melacak peningkatan literasi privasi pengguna melalui evaluasi pra/pasca-uji interaktif.

---

## 2. Tumpukan Teknologi (*Tech Stack*) & Arsitektur Sistem

* **Bahasa & Runtime:** Kotlin (Target SDK 34 / Android 14+), JDK 17
* **Arsitektur UI:** Jetpack Compose + Material Design 3 (Palet Warna *Dark Mode Slate* Ketat)
* **Pola Arsitektur:** Clean Architecture + MVVM (Data $\rightarrow$ Domain $\rightarrow$ Presentation)
* **Asinkron & Manajemen State:** Kotlin Coroutines, StateFlow, SharedFlow
* **Dependency Injection:** Koin 3.5+ (Pure Kotlin DI, tanpa *overhead* generasi anotasi)
* **Penyimpanan Lokal:** Database Room terenkripsi yang ditenagai oleh **SQLCipher (AES-256)** dan `EncryptedSharedPreferences` berbasis perangkat keras melalui Android Keystore
* **Proteksi Keamanan:** Perisai jendela `FLAG_SECURE` untuk mencegah perekaman layar/tangkapan layar (*screenshot*), pemblokiran lalu lintas *cleartext* secara ketat (`network_security_config.xml`), dan bebas pelacak telemetri pihak ketiga.

```
                    ┌──────────────────────────────────────────────┐
                    │      Presentation Layer (Jetpack Compose)    │
                    │   Dashboard │ Permissions │ Breach │ Hardening│
                    └──────────────────────┬───────────────────────┘
                                           │ StateFlow / Events
                    ┌──────────────────────▼───────────────────────┐
                    │               ViewModel Layer                │
                    │ DashboardVM │ PermVM │ BreachVM │ HardeningVM │
                    └──────────────────────┬───────────────────────┘
                                           │ Antarmuka Repository
                    ┌──────────────────────▼───────────────────────┐
                    │                 Domain Layer                 │
                    │ SecurityAuditRepository │ PdpLiteracyRepository│
                    └───────────┬──────────────────────┬───────────┘
                                │                      │
            ┌───────────────────▼──┐        ┌──────────▼─────────────────┐
            │   Core Engine Layer  │        │         Data Layer         │
            │ - PermissionRisk     │        │ - Room DB dengan SQLCipher │
            │ - BreachChecker (k-A)│        │ - EncryptedSharedPreferences│
            │ - DeviceHardening    │        │ - Zero-Trust OkHttp Client │
            │ - PdpImpactTracker   │        └────────────────────────────┘
            └──────────────────────┘

```

---

## 3. Kontribusi Teknis Utama & Mesin Matematis

### A. Matriks Penilaian Risiko Izin Kontekstual (`PermissionRiskEngine.kt`)

Berbeda dengan penghitung izin konvensional, PrivasiKu menghitung risiko secara dinamis berdasarkan **Pengali Ancaman Kontekstual (*Contextual Threat Multipliers*)** ($M$) yang terinspirasi oleh kerentanan OWASP Mobile Top 10 (seperti M1: Penggunaan Kredensial yang Tidak Tepat, M6: Kontrol Privasi yang Tidak Memadai):

$$\text{Skor Risiko Aplikasi} = \min\left(100, \left(\sum W_{\text{dasar}}\right) \times \prod M_{\text{konteks}}\right)$$

#### Bobot Dasar ($W_{\text{dasar}}$):

* `ACCESS_BACKGROUND_LOCATION` (Lokasi Latar Belakang): $25.0$ poin
* `READ_SMS` (Baca SMS): $22.0$ poin
* `RECORD_AUDIO` (Rekam Audio): $20.0$ poin
* `CAMERA` (Kamera): $18.0$ poin
* `ACCESS_FINE_LOCATION` (Lokasi Presisi): $15.0$ poin
* `READ_CONTACTS` (Baca Kontak): $15.0$ poin
* `READ_MEDIA_IMAGES` (Baca Media Gambar): $12.0$ poin
* `INTERNET` (Akses Internet): $5.0$ poin

#### Pengali Risiko Kontekstual ($M_{\text{konteks}}$):

1. **Lokasi Latar Belakang + Internet ($1.6\times$):** Risiko eksfiltrasi pergerakan fisik pengguna secara terus-menerus.
2. **Mikrofon (Audio) + Internet ($1.5\times$):** Risiko penyadapan akustik dan perekaman percakapan sekitar.
3. **SMS + Kontak + Internet ($1.8\times$):** Risiko Pengambilalihan Akun (*Account Takeover* / ATO) melalui intersepsi OTP otomatis dan pencurian buku kontak.
4. **Kamera + Internet ($1.4\times$):** Risiko pengambilan dan pengiriman visual secara diam-diam.

#### Skor Keamanan Digital Keseluruhan Perangkat ($S \in [0, 100]$):

$$S = \max\left(0, 100 - \sum (\text{Penalti Risiko Aplikasi Ternormalisasi}) - \text{Penalti Pengerasan Perangkat}\right)$$

---

### B. Pemeriksa Kebocoran Data Zero-Knowledge $k$-Anonymity (`BreachCheckerEngine.kt`)

Untuk memverifikasi kredensial yang bocor tanpa mengekspos input teks asli (*plaintext*):

1. **Digest Lokal:** Menghitung $\text{SHA-1}(\text{input\_pengguna})$ di dalam memori volatil (RAM).
2. **Pemisahan Prefiks:** Mengekstrak 5 karakter heksadesimal pertama ($\text{hash\_prefix}$) dan menyimpan 35 karakter sisanya ($\text{hash\_suffix}$) secara ketat di dalam RAM.
3. **Kueri Teranonimisasi:** Memanggil API *Have I Been Pwned* melalui TLS 1.3:

$$\text{GET } \text{[https://api.pwnedpasswords.com/range/](https://api.pwnedpasswords.com/range/)}\{\text{hash\_prefix}\}$$


4. **Pencocokan Lokal Volatil:** Mengurai daftar sufiks yang dikembalikan secara lokal untuk menemukan kecocokan dan mengekstrak jumlah frekuensi kebocoran.
5. **Nol Kebocoran Data (*Zero Data Leakage*):** Baik input teks asli maupun hash lengkap tidak pernah menyentuh penyimpanan disk atau keluar dari batas perangkat.

---

### C. Inspektur Pengerasan Sistem & Manipulasi (`DeviceHardeningInspector.kt`)

Mengotomatiskan audit integritas konfigurasi dan firmware tingkat rendah:

* **Deteksi Root & Manipulasi (*Tamper*):** Memverifikasi jalur `/system/xbin/su`, jalur Magisk, dan `Build.TAGS.contains("test-keys")` (penalti $-30$ poin).
* **Integritas Kunci Layar:** Mengevaluasi `KeyguardManager.isDeviceSecure()` (penalti $-20$ poin jika tidak diamankan).
* **Inspeksi USB Debugging / ADB:** Mendeteksi status `Settings.Global.ADB_ENABLED` (penalti $-15$ poin).
* **Kebijakan Sideloading:** Memeriksa `packageManager.canRequestPackageInstalls()` untuk instalasi aplikasi dari sumber tidak dikenal (penalti $-10$ poin).

---

### D. Literasi UU PDP & Metrik Dampak Pra/Pasca-Uji (`PdpImpactTracker.kt`)

1. **Modul Edukasi Interaktif:** Kartu akordeon yang membedah Pasal 5, 6, 8, 9, 35, dan 57 dari UU PDP No. 27 Tahun 2022 secara ringkas dan mudah dipahami.
2. **Evaluasi Pre-Test & Post-Test:** Kuis komprehensif 5 pertanyaan yang mengukur peningkatan kesadaran privasi pengguna secara kuantitatif:

$$\Delta_{\text{Literasi}} = \text{Skor}_{\text{Post-Test}} - \text{Skor}_{\text{Pre-Test}}$$



---

## 4. Sistem Desain UI/UX (Tema Slate)

Antarmuka menerapkan *Dark Mode* ketat untuk menghadirkan estetika operasional berstandar keamanan tinggi:

* **Latar Belakang Utama (*Primary Background*):** Slate 900 (`#0F172A`)
* **Permukaan / Kartu (*Card/Surface*):** Slate 800 (`#1E293B`)
* **Garis Batas & Pemisah (*Border & Dividers*):** Slate 700 (`#334155`)
* **Teks Utama (*Primary Text*):** Putih (`#F8FAFC`) / Slate 300 (`#CBD5E1`)
* **Aksen Status Aman (Skor lebih dari 80):** Emerald 500 (`#22C55E`)
* **Aksen Status Peringatan (Skor 50–79):** Amber 500 (`#F59E0B`)
* **Aksen Status Bahaya (Skor kurang dari 50):** Crimson 500 (`#EF4444`)

---

## 5. Verifikasi Otomatis & Pengujian Unit (*Unit Tests*)

Rangkaian pengujian di `app/src/test/java/com/privasiku/` memvalidasi seluruh kontribusi teknis utama:

| Kelas Pengujian | Fokus & Mekanisme Verifikasi |
| --- | --- |
| `PermissionRiskEngineTest.kt` | Menguji bobot dasar, kombinasi pengali kontekstual ($1.6\times$ & $1.8\times$), serta invarian batas skor ($S \in [0, 100]$). |
| `BreachCheckerEngineTest.kt` | Memvalidasi vektor uji standar NIST SHA-1, pemotongan string 5/35 $k$-Anonymity, dan penguraian respons sufiks HTTP tiruan (*mock*). |
| `DeviceHardeningInspectorTest.kt` | Menguji logika deteksi root, pemeriksaan kunci layar Keyguard, dan kalkulasi poin penalti pengerasan perangkat. |

---

## 6. Struktur Direktori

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

## 7. Lisensi & Kepatuhan

Dibangun sebagai implementasi rekayasa akademis Proyek Capstone yang mematuhi regulasi **UU PDP No. 27 Tahun 2022** serta panduan **OWASP Mobile Security Testing Guide (MSTG)**.
