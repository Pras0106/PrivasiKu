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
     * Standard 5-Question Baseline Assessment (Pre-Test) evaluating general privacy awareness & habits.
     */
    fun getPreTestQuestions(): List<QuizQuestion> = listOf(
        QuizQuestion(
            id = 1,
            question = "Saat memasang aplikasi kalkulator atau senter, aplikasi meminta izin akses 'Kontak' dan 'Lokasi'. Tindakan apa yang paling tepat sesuai prinsip privasi?",
            options = listOf(
                "Menyetujui semua izin agar aplikasi dapat berjalan optimal",
                "Menolak izin tersebut karena tidak relevan dengan fungsionalitas dasar aplikasi",
                "Memberikan izin hanya saat ponsel terhubung ke jaringan Wi-Fi",
                "Memberikan izin asalkan aplikasi diunduh secara gratis dari toko aplikasi"
            ),
            correctIndex = 1,
            explanation = "Prinsip data minimization mengharuskan izin hanya diberikan jika relevan dengan fungsi utama aplikasi. Kalkulator tidak memerlukan kontak atau lokasi pengguna."
        ),
        QuizQuestion(
            id = 2,
            question = "Bahaya keamanan apa yang dapat terjadi jika fitur 'USB Debugging' (ADB) dibiarkan aktif saat ponsel disambungkan ke stasiun pengisian daya umum?",
            options = listOf(
                "Kualitas baterai ponsel akan menurun drastis",
                "Data dan kredensial perangkat dapat diekstrak atau disusupi malware via antarmuka Android Debug Bridge",
                "Resolusi layar sentuh akan otomatis terkunci permanen",
                "Koneksi kartu SIM seluler akan otomatis diblokir"
            ),
            correctIndex = 1,
            explanation = "Port ADB yang aktif memungkinkan penyerang mengeksekusi shell command berhak istimewa dan mengekstrak data aplikasi tanpa perlu membuka kunci layar (Juice Jacking)."
        ),
        QuizQuestion(
            id = 3,
            question = "Jika Anda mengetahui bahwa salah satu kata sandi akun Anda telah bocor di internet dalam insiden kebocoran data, tindakan mitigasi prioritas adalah:",
            options = listOf(
                "Mengabaikan pemberitahuan selama saldo finansial belum berkurang",
                "Segera mengganti kata sandi di akun terkait dan akun lain yang serupa, serta mengaktifkan Otentikasi Dua Faktor (2FA)",
                "Menghapus aplikasi peramban web dari ponsel",
                "Mengubah nama pengguna (username) saja tanpa perlu mengganti kata sandi"
            ),
            correctIndex = 1,
            explanation = "Mengganti kata sandi dan mengaktifkan 2FA secara instan mencegah serangan credential stuffing di mana peretas mencoba sandi yang bocor ke berbagai layanan lain."
        ),
        QuizQuestion(
            id = 4,
            question = "Mengapa aplikasi yang meminta izin 'Lokasi Latar Belakang' (ACCESS_BACKGROUND_LOCATION) dinilai berisiko privasi tinggi?",
            options = listOf(
                "Karena membuat koneksi sinyal telepon seluler menjadi tidak stabil",
                "Karena aplikasi dapat melacak koordinat fisik dan kebiasaan hidup pengguna terus-menerus bahkan saat aplikasi ditutup",
                "Karena akan otomatis membagikan riwayat penelusuran internet ke publik",
                "Karena mengubah setelan zona waktu perangkat secara acak"
            ),
            correctIndex = 1,
            explanation = "Lokasi latar belakang memungkinkan pemetaan pola pergerakan fisik harian pengguna selama 24 jam penuh yang sangat rentan disalahgunakan untuk profiling tanpa izin."
        ),
        QuizQuestion(
            id = 5,
            question = "Apakah pengembang aplikasi berhak membagikan atau menjual data pribadi pengguna kepada pihak ketiga tanpa persetujuan eksplisit?",
            options = listOf(
                "Boleh, asalkan dicantumkan dalam syarat & ketentuan tertulis yang panjang",
                "Tidak boleh, setiap pemrosesan dan pembagian data pribadi wajib memiliki persetujuan eksplisit yang sah dari pemilik data",
                "Boleh jika aplikasi tersebut disediakan secara gratis kepada publik",
                "Boleh asalkan pihak ketiga merupakan mitra perusahaan periklanan"
            ),
            correctIndex = 1,
            explanation = "Prinsip perlindungan data melarang keras pengalihan atau pembagian data pribadi tanpa dasar pemrosesan hukum yang sah dan persetujuan eksplisit dari Subjek Data Pribadi."
        )
    )

    /**
     * Standard 5-Question Advanced Assessment (Post-Test) evaluating UU PDP No. 27/2022 rights & technical security concepts.
     */
    fun getPostTestQuestions(): List<QuizQuestion> = listOf(
        QuizQuestion(
            id = 1,
            question = "Menurut Pasal 8 UU PDP No. 27/2022, bagaimana hukum mengatur 'Hak Menghapus Data' (Right to Erasure) milik pengguna?",
            options = listOf(
                "Data yang diunggah otomatis menjadi milik penuh pengendali data dan tidak dapat diminta kembali",
                "Pengguna berhak meminta pengendali data menghapus dan memusnahkan data pribadinya secara permanen saat akun ditutup",
                "Pengguna hanya boleh menghapus data jika membayar biaya ganti rugi administratif",
                "Hak penghapusan hanya berlaku untuk lembaga dan instansi kementerian pemerintah"
            ),
            correctIndex = 1,
            explanation = "Pasal 8 UU PDP No. 27/2022 secara tegas menjamin 'Right to Erasure' (Hak Penghapusan) tanpa biaya bagi setiap subjek data warga negara Indonesia."
        ),
        QuizQuestion(
            id = 2,
            question = "Bagaimana teknik kriptografi 'k-Anonymity' di PrivasiKu menjamin bahwa kata sandi atau email Anda tidak pernah bocor saat pemeriksaan data breach?",
            options = listOf(
                "Menghapus seluruh riwayat peramban ponsel secara berkala",
                "Hanya 5 karakter awalan SHA-1 yang dikirim ke server, sedangkan 35 karakter sisa dicocokkan di memori lokal perangkat",
                "Mengubah kata sandi pengguna menjadi kombinasi angka acak sebelum diunggah ke cloud",
                "Memblokir semua iklan yang muncul pada peramban web"
            ),
            correctIndex = 1,
            explanation = "k-Anonymity membagi hash SHA-1 lokal menjadi prefix 5 karakter dan suffix 35 karakter. Server hanya menerima 5 karakter sehingga teks asli tidak pernah diketahui pihak luar."
        ),
        QuizQuestion(
            id = 3,
            question = "Mengapa kombinasi izin 'Baca SMS' (READ_SMS) dan 'Akses Internet' (INTERNET) dinilai berisiko sangat kritis oleh OWASP dan PrivasiKu?",
            options = listOf(
                "Dapat menyebabkan kuota internet seluler cepat habis",
                "Aplikasi dapat menyadap kode OTP perbankan/2FA secara otomatis dan mengirimkannya langsung ke server eksternal",
                "Membuat layar ponsel terkunci otomatis tanpa instruksi",
                "Menyebabkan kualitas speaker audio menurun"
            ),
            correctIndex = 1,
            explanation = "Izin SMS memungkinkan pembacaan token autentikasi OTP secara otomatis, yang jika dipadukan dengan koneksi internet dapat memicu Account Takeover (ATO)."
        ),
        QuizQuestion(
            id = 4,
            question = "Berapa lama batas waktu maksimal bagi Pengendali Data menurut Pasal 46 ayat (2) UU PDP untuk memberitahukan terjadinya kegagalan perlindungan data (data breach)?",
            options = listOf(
                "Paling lambat 3 x 24 jam sejak kegagalan perlindungan data teridentifikasi",
                "Paling lambat 30 hari kalender kerja",
                "Paling lambat 1 tahun setelah penyelidikan internal selesai",
                "Tidak ada batas waktu selama perbaikan sistem sedang berjalan"
            ),
            correctIndex = 0,
            explanation = "Pasal 46 ayat (2) UU PDP menetapkan pemberitahuan tertulis wajib disampaikan paling lambat 3 x 24 jam kepada subjek data pribadi dan lembaga berwenang."
        ),
        QuizQuestion(
            id = 5,
            question = "Menurut Pasal 9 UU PDP No. 27/2022, bagaimana ketentuan mengenai 'Hak Menarik Persetujuan' (Withdraw Consent) pemrosesan data?",
            options = listOf(
                "Persetujuan yang sudah diberikan bersifat permanen dan tidak dapat ditarik kembali",
                "Subjek data berhak menarik kembali persetujuan kapan saja dan tata caranya harus semudah saat memberikan persetujuan",
                "Pengguna wajib membayar kompensasi jika ingin mencabut izin akses data",
                "Hanya dapat ditarik jika aplikasi terbukti melakukan tindak pidana"
            ),
            correctIndex = 1,
            explanation = "Pasal 9 UU PDP menjamin hak subjek data untuk menarik persetujuan pemrosesan kapan pun, dan mekanisme penarikannya harus semudah saat persetujuan awal diberikan."
        )
    )

    /**
     * Returns the appropriate questions based on whether it is a Pre-Test or Post-Test.
     */
    fun getQuizQuestions(isPostTest: Boolean = false): List<QuizQuestion> {
        return if (isPostTest) getPostTestQuestions() else getPreTestQuestions()
    }

    /**
     * Evaluates quiz submission and generates summary.
     */
    fun evaluateQuiz(
        userAnswers: Map<Int, Int>,
        isPostTest: Boolean
    ): PdpQuizSummary {
        val questions = getQuizQuestions(isPostTest)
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
