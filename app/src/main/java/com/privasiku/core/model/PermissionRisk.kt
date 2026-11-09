package com.privasiku.core.model

/**
 * Sensitive permissions tracked by PrivasiKu with associated baseline weights (W)
 * aligned with OWASP Mobile Top 10 (M1: Improper Credential Usage, M2: Inadequate Supply Chain, M6: Privacy Controls).
 */
enum class SensitivePermission(
    val permissionString: String,
    val displayName: String,
    val baseWeight: Double,
    val description: String,
    val iconName: String
) {
    ACCESS_BACKGROUND_LOCATION(
        permissionString = "android.permission.ACCESS_BACKGROUND_LOCATION",
        displayName = "Lokasi Latar Belakang",
        baseWeight = 25.0,
        description = "Melacak pergerakan fisik perangkat setiap saat bahkan saat aplikasi tidak aktif.",
        iconName = "location_on"
    ),
    ACCESS_FINE_LOCATION(
        permissionString = "android.permission.ACCESS_FINE_LOCATION",
        displayName = "Lokasi Presisi",
        baseWeight = 15.0,
        description = "Mengakses koordinat GPS akurat perangkat pengguna.",
        iconName = "my_location"
    ),
    READ_SMS(
        permissionString = "android.permission.READ_SMS",
        displayName = "Baca Pesan SMS (OTP)",
        baseWeight = 22.0,
        description = "Membaca pesan teks singkat termasuk kode verifikasi perbankan & OTP 2FA.",
        iconName = "sms"
    ),
    READ_CONTACTS(
        permissionString = "android.permission.READ_CONTACTS",
        displayName = "Baca Kontak",
        baseWeight = 15.0,
        description = "Mengakses seluruh daftar relasi, nomor telepon, dan email pribadi pengguna.",
        iconName = "contacts"
    ),
    RECORD_AUDIO(
        permissionString = "android.permission.RECORD_AUDIO",
        displayName = "Rekam Audio (Mikrofon)",
        baseWeight = 20.0,
        description = "Merekam suara sekitar secara langsung dari mikrofon.",
        iconName = "mic"
    ),
    CAMERA(
        permissionString = "android.permission.CAMERA",
        displayName = "Kamera",
        baseWeight = 18.0,
        description = "Mengambil foto dan video visual secara langsung dari kamera perangkat.",
        iconName = "photo_camera"
    ),
    READ_MEDIA_IMAGES(
        permissionString = "android.permission.READ_MEDIA_IMAGES",
        displayName = "Akses Galeri & Foto",
        baseWeight = 12.0,
        description = "Mengakses seluruh foto, metadata EXIF lokasi gambar, dan dokumen visual.",
        iconName = "photo_library"
    ),
    INTERNET(
        permissionString = "android.permission.INTERNET",
        displayName = "Akses Jaringan Internet",
        baseWeight = 5.0,
        description = "Mengirimkan data keluar perangkat melalui protokol TCP/UDP.",
        iconName = "language"
    );

    companion object {
        fun fromPermissionString(permission: String): SensitivePermission? {
            return when (permission) {
                "android.permission.READ_EXTERNAL_STORAGE",
                "android.permission.WRITE_EXTERNAL_STORAGE",
                "android.permission.READ_MEDIA_VIDEO",
                "android.permission.READ_MEDIA_AUDIO",
                "android.permission.READ_MEDIA_VISUAL_USER_SELECTED" -> READ_MEDIA_IMAGES
                "android.permission.RECEIVE_SMS",
                "android.permission.SEND_SMS" -> READ_SMS
                "android.permission.ACCESS_COARSE_LOCATION" -> ACCESS_FINE_LOCATION
                else -> entries.find { it.permissionString.equals(permission, ignoreCase = true) }
            }
        }
    }
}

/**
 * Risk classification level for applications
 */
enum class RiskLevel(val label: String, val colorHex: Long) {
    CRITICAL("Sangat Tinggi", 0xFFDC2626),
    HIGH("Tinggi", 0xFFEF4444),
    MEDIUM("Sedang", 0xFFF59E0B),
    LOW("Rendah", 0xFF10B981)
}
