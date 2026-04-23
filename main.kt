// E-Klinik Kampus ITK - Final Version
// =============================================
// E-KLINIK KAMPUS - Sistem Pendaftaran Berobat
// =============================================
​
// ── CLASS: Dokter ──────────────────────────────────────────────────────────
class Dokter(
    val nama: String,
    val spesialisasi: String,
    kuotaHarian: Int
) {
    // DATA HIDING: kuota tidak bisa diubah sembarangan dari luar
    var kuotaHarian: Int = kuotaHarian
        private set
​
    // Hanya bisa dikurangi lewat "jalur resmi" ini
    fun kurangiKuota(): Boolean {
        return if (kuotaHarian > 0) {
            kuotaHarian--
            true
        } else {
            println("  [ERROR] Kuota Dr. $nama sudah habis untuk hari ini!")
            false
        }
    }
​
    fun infoKuota() {
        println("  Dokter     : Dr. $nama ($spesialisasi)")
        println("  Sisa Kuota : $kuotaHarian slot")
    }
}
​
// ── CLASS: Pasien ──────────────────────────────────────────────────────────
class Pasien(
    val nama: String,
    val noKTP: String
) {
    // DATA HIDING: nomor antrian tidak boleh di-set sembarangan
    var nomorAntrian: Int = 0
        private set
​
    var sudahTerdaftar: Boolean = false
        private set
​
    // "Jalur Resmi" untuk menetapkan antrian
    fun tetapkanAntrian(nomor: Int) {
        if (nomor > 0) {
            nomorAntrian = nomor
            sudahTerdaftar = true
        } else {
            println("  [ERROR] Nomor antrian tidak valid!")
        }
    }
​
    fun infoPasien() {
        println("  Pasien     : $nama (KTP: $noKTP)")
        if (sudahTerdaftar) {
            println("  Antrian    : No. $nomorAntrian")
        } else {
            println("  Status     : Belum terdaftar")
        }
    }
}
​
// ── CLASS: Antrian ─────────────────────────────────────────────────────────
class Antrian(val dokter: Dokter) {
​
    // DATA HIDING: daftar antrian & counter tidak bisa dimanipulasi dari luar
    private val daftarPasien: MutableList<Pasien> = mutableListOf()
    private var counterAntrian: Int = 0
​
    // ── "Jalur Resmi": daftarkan pasien ke antrian ──────────────────────
    fun daftarkan(pasien: Pasien): Boolean {
        println("\n  >> Mendaftarkan ${pasien.nama} ke Dr. ${dokter.nama}...")
​
        // VALIDASI 1: Cek apakah pasien sudah pernah daftar hari ini
        if (pasien.sudahTerdaftar) {
            println("  [GAGAL] ${pasien.nama} sudah terdaftar dengan nomor antrian ${pasien.nomorAntrian}.")
            return false
        }
​
        // VALIDASI 2: Cek kuota dokter melalui "jalur resmi" Dokter
        val kuotaTersedia = dokter.kurangiKuota()
        if (!kuotaTersedia) {
            return false
        }
​
        // PROSES: Semua validasi lolos → tetapkan nomor antrian
        counterAntrian++
        pasien.tetapkanAntrian(counterAntrian)
        daftarPasien.add(pasien)
​
        println("  [SUKSES] ${pasien.nama} berhasil terdaftar!")
        println("  Nomor Antrian Anda: $counterAntrian")
        return true
    }
​
    fun tampilkanAntrian() {
        println("\n  ===== DAFTAR ANTRIAN Dr. ${dokter.nama} =====")
        if (daftarPasien.isEmpty()) {
            println("  (Belum ada pasien terdaftar)")
        } else {
            daftarPasien.forEachIndexed { idx, p ->
                println("  ${idx + 1}. No.${p.nomorAntrian} - ${p.nama}")
            }
        }
        println("  Sisa kuota : ${dokter.kuotaHarian} slot")
        println("  ==========================================")
    }
}
​
// ── MAIN FUNCTION ──────────────────────────────────────────────────────────
fun main() {
    println("============================================")
    println("   SISTEM E-KLINIK KAMPUS ITK              ")
    println("============================================")
​
    // Inisialisasi objek — kuota dokter sengaja dibuat 1 untuk demo
    val dokterHadrian = Dokter(
        nama = "Hadrian",
        spesialisasi = "Dokter Umum",
        kuotaHarian = 1
    )
    val pasienYanto = Pasien(nama = "Yanto", noKTP = "6471xxxxxxxxxxxx")
​
    println("\n[INFO] Status awal:")
    dokterHadrian.infoKuota()
    pasienYanto.infoPasien()
​
    // ── SIMULASI SUKSES ────────────────────────────────────────────────
    println("\n---- SIMULASI SUKSES ----")
    val antrian = Antrian(dokterHadrian)
    antrian.daftarkan(pasienYanto)
​
    println("\n[INFO] Status setelah pendaftaran:")
    pasienYanto.infoPasien()
    dokterHadrian.infoKuota()
​
    // ── SIMULASI GAGAL (1): Pasien yang sama daftar ulang ─────────────
    println("\n---- SIMULASI GAGAL #1: Yanto mencoba daftar lagi ----")
    antrian.daftarkan(pasienYanto)
​
    // ── SIMULASI GAGAL (2): Pasien baru, tapi kuota sudah habis ───────
    println("\n---- SIMULASI GAGAL #2: Pasien baru, kuota Dokter habis ----")
    val pasienBaru = Pasien(nama = "Budi", noKTP = "6471yyyyyyyyyy")
    antrian.daftarkan(pasienBaru)
​
    // ── SIMULASI GAGAL (3): Akses langsung (akan error compile) ───────
    // Baris berikut sengaja di-comment karena ini DILARANG oleh enkapsulasi:
    // dokterHadrian.kuotaHarian = 99   // ← compile error: cannot assign to 'kuotaHarian'
    // pasienYanto.nomorAntrian = 99    // ← compile error: cannot assign to 'nomorAntrian'
    println("\n[INFO] Direct assignment ke private set → ditolak compiler (enkapsulasi aman)")
​
    // Tampilkan ringkasan antrian
    antrian.tampilkanAntrian()
​
    println("\n============================================")
    println("   Simulasi selesai.                        ")
    println("============================================")
}
