package com.privasiku.core.engine

import com.privasiku.core.model.PdpArticle
import com.privasiku.core.model.PdpQuizSummary
import com.privasiku.core.model.QuizQuestion

/**
 * Literacy & Impact Engine aligned with Indonesia's Personal Data Protection Law (UU PDP No. 27/2022).
 * Manages educational modules and quantifies user privacy literacy improvement via Pre/Post assessments.
 */
class PdpImpactTracker {

    /**
     * Core Educational Modules summarizing key articles and legal rights in UU PDP No. 27/2022.
     */
    fun getPdpArticles(): List<PdpArticle> = listOf(
        PdpArticle(
            id = "pdp_art_5",
            title = "Hak Mendapatkan Informasi Kejelasan",
            articleNumber = "Pasal 5 UU PDP",
            summary = "Subjek Data Pribadi berhak mendapatkan informasi tentang kejelasan identitas, dasar kepentingan hukum, dan tujuan permintaan data.",
            legalImplication = "Aplikasi atau perusahaan wajib menjelaskan secara transparan mengapa izin tertentu (seperti kontak/kamera) diminta sebelum data diproses.",
            userActionGuide = "Periksa audit izin di PrivasiKu. Jika aplikasi meminta akses yang tidak relevan dengan fungsinya, Anda berhak mencabutnya."
        ),
        PdpArticle(
            id = "pdp_art_6",
            title = "Hak Memperbaiki & Memperbarui Data (Rectification)",
            articleNumber = "Pasal 6 UU PDP",
            summary = "Subjek Data berhak melengkapi, memperbarui, dan/atau memperbaiki kesalahan dan/atau ketidakakuratan Data Pribadi miliknya.",
            legalImplication = "Pengendali data wajib menyediakan mekanisme bagi pengguna untuk mengoreksi data pribadi yang keliru dalam waktu maksimal 3x24 jam.",
            userActionGuide = "Segera ajukan pembaruan data jika Anda menemukan riwayat kredensial atau profil digital yang tidak akurat."
        ),
        PdpArticle(
            id = "pdp_art_8",
            title = "Hak Menghapus & Memusnahkan Data (Right to Erasure)",
            articleNumber = "Pasal 8 UU PDP",
            summary = "Subjek Data Pribadi berhak mengakhiri pemrosesan, menghapus, dan/atau memusnahkan Data Pribadi tentang dirinya.",
            legalImplication = "Pengendali data wajib menghapus data pribadi pengguna saat akun ditutup atau saat masa retensi tujuan pemrosesan telah berakhir.",
            userActionGuide = "Jika Anda tidak lagi menggunakan suatu aplikasi, hapus akun Anda secara permanen di menu setelan aplikasi tersebut sebelum menghapus instalan."
        ),
        PdpArticle(
            id = "pdp_art_9",
            title = "Hak Menarik Kembali Persetujuan (Withdraw Consent)",
            articleNumber = "Pasal 9 UU PDP",
            summary = "Subjek Data Pribadi berhak menarik kembali persetujuan pemrosesan Data Pribadi yang telah diberikan sebelumnya.",
            legalImplication = "Penarikan persetujuan harus semudah pemberian izin awal tanpa sanksi diskriminatif terhadap hak pengguna.",
            userActionGuide = "Gunakan tombol pintasan PrivasiKu untuk langsung menuju pengaturan sistem Android dan mencabut izin yang sudah terlanjur diberikan."
        ),
        PdpArticle(
            id = "pdp_art_35_57",
            title = "Kewajiban Pengendali & Sanksi Kebocoran",
            articleNumber = "Pasal 35 & 57 UU PDP",
            summary = "Pengendali data wajib melindungi dan memastikan keamanan data melalui enkripsi, serta menyampaikan pemberitahuan tertulis 3x24 jam jika terjadi kegagalan pelindungan.",
            legalImplication = "Kelalaian pengamanan data dapat dikenai sanksi denda administratif hingga 2% dari total pendapatan tahunan dan sanksi pidana.",
            userActionGuide = "Gunakan modul Kebocoran Data PrivasiKu untuk memeriksa apakah kata sandi atau email Anda pernah menjadi korban kegagalan keamanan sistem."
        )
    )

    /**
     * Standard 5-Question Literacy Quiz evaluated before (Pre-Test) and after (Post-Test) using PrivasiKu.
     */
    fun getQuizQuestions(): List<QuizQuestion> = listOf(
        QuizQuestion(
            id = 1,
            question = "Menurut Pasal 8 UU PDP No. 27/2022, apakah pengguna berhak meminta aplikasi menghapus data pribadinya secara permanen?",
            options = listOf(
                "Tidak, data yang sudah diunggah menjadi milik penuh pengembang aplikasi",
                "Ya, pengguna memiliki Hak Menghapus dan Memusnahkan Data Pribadi miliknya",
                "Hanya jika pengguna membayar biaya kompensasi administratif",
                "Hanya berlaku untuk aplikasi lembaga pemerintah resmi"
            ),
            correctIndex = 1,
            explanation = "Pasal 8 UU PDP secara tegas menjamin 'Right to Erasure' (Hak Penghapusan) tanpa biaya bagi setiap subjek data warga negara Indonesia."
        ),
        QuizQuestion(
            id = 2,
            question = "Mengapa kombinasi izin 'Baca SMS' (READ_SMS) dan 'Akses Internet' (INTERNET) dikategorikan berisiko sangat kritis oleh OWASP?",
            options = listOf(
                "Dapat menguras baterai ponsel dengan cepat",
                "Memungkinkan aplikasi mengekstrak kode OTP perbankan/2FA dan mengirimkannya keluar perangkat",
                "Menyebabkan kuota internet seluler cepat habis",
                "Membuat layar ponsel terkunci otomatis"
            ),
            correctIndex = 1,
            explanation = "Izin SMS memungkinkan pembacaan token autentikasi OTP secara otomatis, yang jika dipadukan dengan koneksi internet dapat memicu Account Takeover (ATO)."
        ),
        QuizQuestion(
            id = 3,
            question = "Apa fungsi utama teknik kriptografi 'k-Anonymity' dalam modul pengecekan kebocoran data di PrivasiKu?",
            options = listOf(
                "Menghapus seluruh riwayat peramban secara otomatis",
                "Memastikan kata sandi asli atau hash lengkap tidak pernah dikirim ke internet, hanya 5 karakter awalan SHA-1",
                "Mengubah kata sandi pengguna menjadi kombinasi angka acak",
                "Memblokir semua iklan yang muncul pada peramban web"
            ),
            correctIndex = 1,
            explanation = "k-Anonymity membagi hash SHA-1 lokal menjadi prefix 5 karakter dan suffix 35 karakter. Server hanya menerima 5 karakter sehingga identitas asli terlindungi secara matematis."
        ),
        QuizQuestion(
            id = 4,
            question = "Berapa lama batas waktu maksimal yang diberikan UU PDP bagi pengendali data untuk memberitahukan kegagalan pelindungan data (data breach) kepada pengguna?",
            options = listOf(
                "Maksimal 3 x 24 jam sejak kegagalan teridentifikasi",
                "Maksimal 30 hari kalender kerja",
                "Maksimal 1 tahun setelah penyelidikan selesai",
                "Tidak ada batas waktu selama masih dalam perbaikan"
            ),
            correctIndex = 0,
            explanation = "Pasal 46 ayat (2) UU PDP menetapkan pemberitahuan tertulis wajib disampaikan paling lambat 3 x 24 jam kepada subjek data dan lembaga berwenang."
        ),
        QuizQuestion(
            id = 5,
            question = "Bahaya keamanan apa yang dapat terjadi jika fitur 'USB Debugging' (ADB) dibiarkan aktif terus-menerus di perangkat Anda?",
            options = listOf(
                "Kualitas kamera perangkat akan menurun",
                "Perangkat dapat dikendalikan dan diekstraksi seluruh datanya melalui kabel USB tanpa perlu membuka kunci layar",
                "Format kartu memori eksternal akan otomatis rusak",
                "Volume dering telepon menjadi tidak terdengar"
            ),
            correctIndex = 1,
            explanation = "Port ADB yang aktif memungkinkan penyerang mengeksekusi shell command berhak istimewa dan mengekstrak data aplikasi via antarmuka Android Debug Bridge."
        )
    )

    /**
     * Evaluates quiz submission and generates summary.
     */
    fun evaluateQuiz(
        userAnswers: Map<Int, Int>,
        isPostTest: Boolean
    ): PdpQuizSummary {
        val questions = getQuizQuestions()
        var correctCount = 0

        for (q in questions) {
            val answeredIndex = userAnswers[q.id]
            if (answeredIndex != null && answeredIndex == q.correctIndex) {
                correctCount++
            }
        }

        val percentage = ((correctCount.toDouble() / questions.size.toDouble()) * 100.0).toInt()

        return PdpQuizSummary(
            totalQuestions = questions.size,
            correctAnswers = correctCount,
            scorePercentage = percentage,
            isPostTest = isPostTest
        )
    }

    /**
     * Calculates the literacy metric improvement delta:
     * Delta = PostScore - PreScore
     */
    fun calculateImprovement(preScore: Int, postScore: Int): Int {
        return (postScore - preScore)
    }
}
