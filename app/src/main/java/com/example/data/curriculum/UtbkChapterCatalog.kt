package com.example.data.curriculum

import com.example.data.model.Chapter
import com.example.data.model.GateQuestion
import com.example.data.model.KubuId
import com.example.data.model.SubtestCode

object UtbkChapterCatalog {

  val chapters: List<Chapter> = listOf(
    // ======================== KUBU 1: LOGIKA ========================
    Chapter(
      id = "log_1",
      kubuId = KubuId.LOGIKA,
      order = 1,
      title = "Bab 1: Proposisi, Implikasi & Kontraposisi",
      subtitle = "Menguasai syarat perlu-cukup, negasi kalimat, dan ekuivalensi logika",
      passThreshold = 2,
      fundamentalSummary =
        "Implikasi P → Q (Jika P maka Q) hanya bernilai SALAH saat P terjadi tetapi Q tidak terjadi. Bentuk ekuivalen yang paling sering keluar di UTBK adalah Kontraposisi (~Q → ~P).",
      fundamentalFormula = "P → Q  ≡  ~Q → ~P  ≡  ~P ∨ Q",
      guidedQuestion = GateQuestion(
        id = "log_1_g",
        subtestCode = SubtestCode.PU,
        question = "Pernyataan \"Jika hujan turun, maka halaman basah\" ekuivalen dengan...",
        options = listOf(
          "Jika halaman basah, maka hujan turun",
          "Jika halaman tidak basah, maka hujan tidak turun",
          "Jika hujan tidak turun, maka halaman tidak basah",
        ),
        correctIndex = 1,
        hints = listOf(
          "Jangan langsung membalik P dan Q tanpa menegasi keduanya (itu konvers, bukan ekuivalensi).",
          "Gunakan kontraposisi (~Q → ~P): balik urutan sebab-akibat lalu tambahkan kata 'tidak'.",
        ),
        explanation = "Kontraposisi dari P → Q adalah ~Q → ~P: Jika halaman tidak basah, maka hujan tidak turun.",
      ),
      complexScenario =
        "Aturan beasiswa: (1) Mahasiswa mendapat beasiswa penuh HANYA JIKA IPK ≥ 3,75 dan aktif berorganisasi. (2) Raka memiliki IPK 3,92 tetapi tidak aktif berorganisasi.",
      complexQuestion = GateQuestion(
        id = "log_1_c",
        subtestCode = SubtestCode.PU,
        question = "Simpulan paling sahih mengenai status beasiswa Raka adalah...",
        options = listOf(
          "Raka pasti mendapat beasiswa penuh karena IPK melebihi batas",
          "Raka tidak mendapat beasiswa penuh",
          "Belum dapat ditentukan karena perlu data penghasilan",
        ),
        correctIndex = 1,
        hints = listOf(
          "Perhatikan kata hubung 'dan' di antara dua syarat wajib.",
        ),
        explanation = "Karena syarat bersifat konjungsi (DAN), gagal memenuhi satu syarat (aktif organisasi) menggugurkan kelayakan beasiswa penuh.",
      ),
      gateQuestions = listOf(
        GateQuestion(
          id = "log_1_q1",
          subtestCode = SubtestCode.PU,
          question = "Ingkaran (negasi) dari \"Jika harga BBM naik, maka ongkos kirim naik\" adalah...",
          options = listOf(
            "Jika harga BBM tidak naik, maka ongkos kirim tidak naik",
            "Harga BBM naik dan ongkos kirim tidak naik",
            "Harga BBM tidak naik atau ongkos kirim naik",
          ),
          correctIndex = 1,
          hints = listOf("Negasi dari P → Q adalah P ∧ ~Q."),
          explanation = "Implikasi diingkari ketika syarat P terjadi tetapi akibat Q tidak terjadi.",
        ),
        GateQuestion(
          id = "log_1_q2",
          subtestCode = SubtestCode.PU,
          question = "Semua peserta UTBK wajib membawa kartu ujian. Sebagian siswa kelas XII adalah peserta UTBK. Simpulan yang tepat:",
          options = listOf(
            "Semua siswa kelas XII wajib membawa kartu ujian",
            "Sebagian siswa kelas XII wajib membawa kartu ujian",
            "Siswa yang membawa kartu ujian pasti kelas XII",
          ),
          correctIndex = 1,
          hints = listOf("Kuantor 'Semua' + 'Sebagian' menurunkan simpulan 'Sebagian'."),
          explanation = "Hanya sebagian siswa kelas XII yang menjadi peserta UTBK, sehingga bagian tersebut wajib membawa kartu.",
        ),
        GateQuestion(
          id = "log_1_q3",
          subtestCode = SubtestCode.PU,
          question = "Jika A bernilai benar dan B bernilai salah, manakah pernyataan majemuk yang BENAR?",
          options = listOf("A → B", "A ∧ B", "B → A"),
          correctIndex = 2,
          hints = listOf("Implikasi dari premis salah ke akibat benar selalu bernilai benar."),
          explanation = "Pada B → A, premis B salah dan akibat A benar, sehingga implikasi bernilai Benar.",
        ),
      ),
    ),
    Chapter(
      id = "log_2",
      kubuId = KubuId.LOGIKA,
      order = 2,
      title = "Bab 2: Penalaran Analitik & Silogisme Lanjut",
      subtitle = "Memecahkan soal jadwal, urutan posisi duduk, dan kombinasi syarat",
      passThreshold = 2,
      fundamentalSummary =
        "Untuk soal analitik urutan atau jadwal, selalu gambar slot nomor (1, 2, 3, ...) dan tempatkan syarat yang paling kaku/mutlak terlebih dahulu sebelum menguji kemungkinan.",
      fundamentalFormula = "Slot Kaku → Syarat Berpasangan → Eliminasi Posisi",
      guidedQuestion = GateQuestion(
        id = "log_2_g",
        subtestCode = SubtestCode.PU,
        question = "Andi duduk tepat di sebelah kiri Budi, dan Cici duduk di ujung paling kanan dari 3 kursi sejajar. Siapa yang duduk di tengah?",
        options = listOf("Andi", "Budi", "Cici"),
        correctIndex = 1,
        hints = listOf(
          "Isi kursi ke-3 (paling kanan) dengan Cici terlebih dahulu.",
          "Tersisa kursi 1 dan 2. Karena Andi di kiri Budi, maka Andi = 1 dan Budi = 2.",
        ),
        explanation = "Urutannya adalah Andi (1) - Budi (2) - Cici (3), sehingga Budi duduk di tengah.",
      ),
      complexScenario =
        "Lima pelari (P, Q, R, S, T) finis bergantian. P finis sebelum Q, R finis tepat setelah T, dan S bukan pelari terakhir.",
      complexQuestion = GateQuestion(
        id = "log_2_c",
        subtestCode = SubtestCode.PU,
        question = "Jika T finis di urutan ke-3, siapakah yang PASTI finis di urutan ke-5?",
        options = listOf("Q", "R", "S"),
        correctIndex = 0,
        hints = listOf("T=3 memaksa R=4. Tersisa P, Q, S untuk slot 1, 2, 5 dengan S ≠ 5."),
        explanation = "Karena R=4 dan S dilarang di 5, slot 5 hanya bisa diisi P atau Q; namun P harus sebelum Q, sehingga Q pasti ke-5.",
      ),
      gateQuestions = listOf(
        GateQuestion(
          id = "log_2_q1",
          subtestCode = SubtestCode.PU,
          question = "Dalam antrean 4 orang, Dina selalu tepat di depan Eka. Jika Fajar di posisi 1, posisi mana yang TIDAK mungkin ditempati Dina?",
          options = listOf("Posisi 2", "Posisi 3", "Posisi 4"),
          correctIndex = 2,
          hints = listOf("Di belakang Dina masih wajib ada Eka."),
          explanation = "Jika Dina di posisi 4, tidak ada kursi di belakangnya untuk Eka.",
        ),
        GateQuestion(
          id = "log_2_q2",
          subtestCode = SubtestCode.PU,
          question = "Lomba A digelar sebelum B, sedangkan C digelar setelah B. Urutan kronologis yang benar:",
          options = listOf("A - B - C", "B - A - C", "C - A - B"),
          correctIndex = 0,
          hints = listOf("Susun dari waktu paling awal: A < B < C."),
          explanation = "Urutan yang tepat adalah A, kemudian B, lalu C.",
        ),
        GateQuestion(
          id = "log_2_q3",
          subtestCode = SubtestCode.PU,
          question = "Jika semua dokter berjas putih dan sebagian pemilik jas putih membawa stetoskop, maka...",
          options = listOf(
            "Semua dokter membawa stetoskop",
            "Tidak dapat disimpulkan apakah semua dokter membawa stetoskop",
            "Sebagian bukan dokter adalah dokter",
          ),
          correctIndex = 1,
          hints = listOf("Irisan pemilik jas putih dan pembawa stetoskop belum tentu mencakup seluruh himpunan dokter."),
          explanation = "Tidak ada jaminan bahwa himpunan dokter masuk ke irisan pembawa stetoskop.",
        ),
      ),
    ),
    Chapter(
      id = "log_3",
      kubuId = KubuId.LOGIKA,
      order = 3,
      title = "Bab 3: Evaluasi Argumen & Kesesatan Logika",
      subtitle = "Memperkuat/memperlemah kesimpulan serta mendeteksi overclaim (HOTS)",
      passThreshold = 2,
      fundamentalSummary =
        "Jebakan HOTS Penalaran Umum sering berupa 'overclaim' (premis hanya menyebut 70%, simpulan mengklaim PASTI/SEMUA) dan kekeliruan 'korelasi dianggap sebab-akibat'.",
      fundamentalFormula = "Korelasi ≠ Kausalitas  |  Probabilitas ≠ Kepastian",
      guidedQuestion = GateQuestion(
        id = "log_3_g",
        subtestCode = SubtestCode.PU,
        question = "Data: Penjualan es krim dan jumlah pengunjung pantai naik bersamaan di bulan Juli. Klaim: 'Makan es krim menyebabkan orang pergi ke pantai.' Kelemahan klaim ini adalah...",
        options = listOf(
          "Mengabaikan faktor ketiga (cuaca panas musim liburan)",
          "Data bulan Juli tidak valid",
          "Es krim lebih murah di pantai",
        ),
        correctIndex = 0,
        hints = listOf("Cari variabel perancu (confounding factor) yang memicu keduanya sekaligus."),
        explanation = "Cuaca panas/musim liburan mendorong orang ke pantai sekaligus membeli es krim; keduanya berkorelasi, bukan saling menyebabkan.",
      ),
      complexScenario =
        "Survei pada 200 startup teknologi menunjukkan 78% perusahaan yang memakai kerja fleksibel mengalami kenaikan retensi staf 30%. Direktur perusahaan software X menyimpulkan: 'Jika kita terapkan kerja fleksibel, retensi kita pasti naik minimal 30%.'",
      complexQuestion = GateQuestion(
        id = "log_3_c",
        subtestCode = SubtestCode.PU,
        question = "Mengapa argumen Direktur X cacat secara logis?",
        options = listOf(
          "Perusahaan X bukan perusahaan teknologi",
          "Survei hanya menyebut 78% berhasil, sehingga kata 'pasti' adalah overclaim",
          "Retensi 30% terlalu kecil untuk startup",
        ),
        correctIndex = 1,
        hints = listOf("Masih ada 22% perusahaan teknologi di survei yang tidak mengalami kenaikan tersebut."),
        explanation = "Premis bersifat probabilitas (78%), tidak dapat dijadikan dasar kesimpulan mutlak ('pasti').",
      ),
      gateQuestions = listOf(
        GateQuestion(
          id = "log_3_q1",
          subtestCode = SubtestCode.PU,
          question = "Argumen: 'Kota yang punya banyak taman kota memiliki tingkat stres warga lebih rendah.' Manakah temuan yang MEMPERLEMAH argumen?",
          options = listOf(
            "Kota dengan banyak taman ternyata memiliki tingkat pendapatan tinggi dan jam kerja pendek",
            "Taman kota ditanami pohon peneduh",
            "Warga suka berolahraga pagi di taman",
          ),
          correctIndex = 0,
          hints = listOf("Cari penyebab alternatif yang menjelaskan rendahnya tingkat stres selain taman kota."),
          explanation = "Pendapatan tinggi dan jam kerja pendek menjadi penyebab alternatif yang melemahkan klaim kausalitas taman kota.",
        ),
        GateQuestion(
          id = "log_3_q2",
          subtestCode = SubtestCode.PU,
          question = "Pernyataan yang MEMPERKUAT klaim bahwa 'Membaca cetak meningkatkan retensi memori dibanding layar' adalah...",
          options = listOf(
            "Buku cetak lebih berat dibawa",
            "Uji laboratorium terkontrol menunjukkan pembaca cetak mengingat urutan kejadian 25% lebih akurat",
            "Banyak siswa menyukai tablet untuk mencatat",
          ),
          correctIndex = 1,
          hints = listOf("Pilih bukti empiris terkontrol yang langsung mendukung klaim retensi memori."),
          explanation = "Hasil uji laboratorium terkontrol memberi dukungan kausal langsung pada klaim.",
        ),
        GateQuestion(
          id = "log_3_q3",
          subtestCode = SubtestCode.PU,
          question = "Pola deret bertingkat: 2, 5, 10, 17, 26, ... Angka berikutnya adalah...",
          options = listOf("35", "37", "39"),
          correctIndex = 1,
          hints = listOf("Selisih berurutan: +3, +5, +7, +9, ..."),
          explanation = "Selisih berikutnya adalah +11, sehingga 26 + 11 = 37.",
        ),
      ),
    ),

    // ======================== KUBU 2: MATEMATIS ========================
    Chapter(
      id = "mat_1",
      kubuId = KubuId.MATEMATIS,
      order = 1,
      title = "Bab 1: Aljabar Dasar & Jebakan Pertidaksamaan",
      subtitle = "Operasi eksponen, persentase terbalik, dan pembalikan tanda negatif",
      passThreshold = 2,
      fundamentalSummary =
        "Lebih dari sepertiga kesalahan Kuantitatif awal berasal dari lupa membalik tanda pertidaksamaan (< menjadi >) saat mengali atau membagi kedua ruas dengan bilangan negatif.",
      fundamentalFormula = "-ax ≥ b  ⟹  x ≤ -b/a   (untuk a > 0)",
      guidedQuestion = GateQuestion(
        id = "mat_1_g",
        subtestCode = SubtestCode.PK,
        question = "Himpunan nilai x yang memenuhi pertidaksamaan -3x + 6 ≤ 15 adalah...",
        options = listOf("x ≤ -3", "x ≥ -3", "x ≥ 3"),
        correctIndex = 1,
        hints = listOf(
          "Kurangi kedua ruas dengan 6 sehingga tersisa -3x ≤ 9.",
          "Bagi kedua ruas dengan -3 sambil membalik tanda ≤ menjadi ≥.",
        ),
        explanation = "-3x ≤ 9 dibagi -3 menghasilkan x ≥ -3.",
      ),
      complexScenario =
        "Diketahui x dan y adalah bilangan bulat yang memenuhi -2x + 4 ≥ -8 dan 1 ≤ y ≤ 4. Sebuah skor bonus dirumuskan sebagai B = x + 2y.",
      complexQuestion = GateQuestion(
        id = "mat_1_c",
        subtestCode = SubtestCode.PK,
        question = "Berapakah nilai MAKSIMUM dari skor bonus B = x + 2y?",
        options = listOf("12", "14", "16"),
        correctIndex = 1,
        hints = listOf("Dari -2x + 4 ≥ -8 diperoleh x ≤ 6, sehingga nilai maksimum x = 6."),
        explanation = "Maks x = 6 dan maks y = 4, maka maks B = 6 + 2(4) = 14.",
      ),
      gateQuestions = listOf(
        GateQuestion(
          id = "mat_1_q1",
          subtestCode = SubtestCode.PK,
          question = "Jika 2^(x+1) = 16, maka nilai dari 3x - 2 adalah...",
          options = listOf("7", "9", "10"),
          correctIndex = 0,
          hints = listOf("16 = 2^4 sehingga x + 1 = 4."),
          explanation = "x = 3, maka 3(3) - 2 = 7.",
        ),
        GateQuestion(
          id = "mat_1_q2",
          subtestCode = SubtestCode.PK,
          question = "Jika 1 - 2x < 7, maka batas nilai x adalah...",
          options = listOf("x < -3", "x > -3", "x > 3"),
          correctIndex = 1,
          hints = listOf("-2x < 6 lalu bagi dengan -2."),
          explanation = "Membagi dengan -2 membalik tanda < menjadi >, hasil: x > -3.",
        ),
        GateQuestion(
          id = "mat_1_q3",
          subtestCode = SubtestCode.PK,
          question = "Harga jaket setelah didiskon 20% adalah Rp160.000. Berapakah harga sebelum diskon?",
          options = listOf("Rp192.000", "Rp200.000", "Rp210.000"),
          correctIndex = 1,
          hints = listOf("Rp160.000 mewakili 80% harga awal (bukan ditambah 20% dari 160.000)."),
          explanation = "0,8 × Harga Awal = 160.000 → Harga Awal = Rp200.000.",
        ),
      ),
    ),
    Chapter(
      id = "mat_2",
      kubuId = KubuId.MATEMATIS,
      order = 2,
      title = "Bab 2: Fungsi Kuadrat & Kecukupan Data",
      subtitle = "Sumbu simetri, nilai ekstrem, serta teknik Pernyataan (1) & (2)",
      passThreshold = 2,
      fundamentalSummary =
        "Pada soal Kecukupan Data, jangan terburu-buru menghitung hasil akhirnya—uji apakah Pernyataan (1) menghasilkan tepat SATU nilai tunggal, lalu uji (2) secara terpisah sebelum menggabungkannya.",
      fundamentalFormula = "x_p = -b / (2a)   |   f(x) = a(x - x₁)(x - x₂)",
      guidedQuestion = GateQuestion(
        id = "mat_2_g",
        subtestCode = SubtestCode.PK,
        question = "Berapakah nilai x? (1) x² = 9. (2) x > 0.",
        options = listOf(
          "Pernyataan (1) SAJA cukup",
          "DUA pernyataan BERSAMA-SAMA cukup",
          "Kedua pernyataan tidak cukup",
        ),
        correctIndex = 1,
        hints = listOf("Dari (1), x bisa 3 atau -3 (dua kemungkinan = belum cukup). Gabungkan dengan (2)!"),
        explanation = "Menggabungkan x = ±3 dengan x > 0 menghasilkan satu nilai tunggal x = 3.",
      ),
      complexScenario =
        "Sebuah fungsi kuadrat memotong sumbu-x di (1, 0) dan (5, 0).",
      complexQuestion = GateQuestion(
        id = "mat_2_c",
        subtestCode = SubtestCode.PK,
        question = "Apakah nilai ekstrem (puncak y_p) fungsi tersebut dapat ditentukan tanpa mengetahui koefisien a?",
        options = listOf(
          "Ya, cukup dari sumbu simetri x_p = 3",
          "Tidak, karena y_p = -4a masih bergantung pada nilai a",
          "Ya, nilai minimumnya pasti 0",
        ),
        correctIndex = 1,
        hints = listOf("Substitusikan x = 3 ke f(x) = a(x - 1)(x - 5)."),
        explanation = "Sumbu simetri memang 3, namun f(3) = a(2)(-2) = -4a sehingga butuh nilai a.",
      ),
      gateQuestions = listOf(
        GateQuestion(
          id = "mat_2_q1",
          subtestCode = SubtestCode.PK,
          question = "Apakah bilangan bulat x genap? (1) x + 1 ganjil. (2) 2x genap.",
          options = listOf("(1) SAJA cukup", "(2) SAJA cukup", "Harus bersama-sama"),
          correctIndex = 0,
          hints = listOf("Untuk (2), uji x = 3 dan x = 4; keduanya membuat 2x genap!"),
          explanation = "(1) saja cukup karena jika x + 1 ganjil maka x pasti genap.",
        ),
        GateQuestion(
          id = "mat_2_q2",
          subtestCode = SubtestCode.PK,
          question = "Sumbu simetri parabola f(x) = 2x² - 8x + 5 adalah...",
          options = listOf("x = -2", "x = 2", "x = 4"),
          correctIndex = 1,
          hints = listOf("Gunakan x_p = -b / (2a)."),
          explanation = "x_p = -(-8) / (2 × 2) = 2.",
        ),
        GateQuestion(
          id = "mat_2_q3",
          subtestCode = SubtestCode.PK,
          question = "Jika akar-akar x² - 5x + 6 = 0 adalah p dan q, maka nilai p² + q² adalah...",
          options = listOf("13", "19", "25"),
          correctIndex = 0,
          hints = listOf("p² + q² = (p + q)² - 2pq."),
          explanation = "5² - 2(6) = 25 - 12 = 13.",
        ),
      ),
    ),
    Chapter(
      id = "mat_3",
      kubuId = KubuId.MATEMATIS,
      order = 3,
      title = "Bab 3: Pemodelan HOTS, Optimasi & Peluang",
      subtitle = "Menerjemahkan soal cerita panjang ke model matematika cepat",
      passThreshold = 2,
      fundamentalSummary =
        "Pada soal cerita Penalaran Matematika, identifikasi terlebih dahulu satuannya (km/liter, unit/jam, rupiah/orang) agar persentase kenaikan atau penurunan diterapkan pada basis yang tepat.",
      fundamentalFormula = "Jarak = Kecepatan × Waktu  |  P(A) = n(A) / n(S)",
      guidedQuestion = GateQuestion(
        id = "mat_3_g",
        subtestCode = SubtestCode.PM,
        question = "Harga laptop naik 25% lalu didiskon 20%. Dibanding harga awal, harga akhirnya...",
        options = listOf("Naik 5%", "Turun 5%", "Sama dengan harga awal"),
        correctIndex = 2,
        hints = listOf("Coba gunakan harga awal = 100: naik 25% jadi 125, lalu 20% dari 125 adalah 25."),
        explanation = "1,25 × 0,80 = 1,00, sehingga tepat kembali ke harga awal.",
      ),
      complexScenario =
        "Sebuah truk menempuh 8 km/liter pada kecepatan 60 km/jam. Setiap kenaikan kecepatan 20% menurunkan efisiensi jarak tempuh per liter sebesar 10%.",
      complexQuestion = GateQuestion(
        id = "mat_3_c",
        subtestCode = SubtestCode.PM,
        question = "Jika truk melaju 72 km/jam sejauh 360 km, berapa liter BBM yang dibutuhkan?",
        options = listOf("45 liter", "50 liter", "54 liter"),
        correctIndex = 1,
        hints = listOf("72 km/jam naik 20% dari 60, sehingga efisiensi turun 10% menjadi 7,2 km/liter."),
        explanation = "360 / 7,2 = 50 liter.",
      ),
      gateQuestions = listOf(
        GateQuestion(
          id = "mat_3_q1",
          subtestCode = SubtestCode.PM,
          question = "Rata-rata 4 bilangan adalah 15. Setelah ditambah 1 bilangan lagi, rata-ratanya menjadi 16. Bilangan ke-5 adalah...",
          options = listOf("18", "20", "21"),
          correctIndex = 1,
          hints = listOf("Hitung selisih jumlah total (5 × 16) - (4 × 15)."),
          explanation = "80 - 60 = 20.",
        ),
        GateQuestion(
          id = "mat_3_q2",
          subtestCode = SubtestCode.PM,
          question = "Dari 6 calon pengurus akan dipilih 1 ketua dan 1 sekretaris. Banyak cara pemilihan adalah...",
          options = listOf("15", "30", "36"),
          correctIndex = 1,
          hints = listOf("Jabatan berbeda → perhatikan urutan (permutasi): 6 × 5."),
          explanation = "6 pilihan ketua × 5 pilihan sekretaris = 30 cara.",
        ),
        GateQuestion(
          id = "mat_3_q3",
          subtestCode = SubtestCode.PM,
          question = "Sebuah keran A mengisi bak dalam 6 jam, keran B dalam 3 jam. Jika dibuka bersama, bak penuh dalam...",
          options = listOf("2 jam", "3 jam", "4,5 jam"),
          correctIndex = 0,
          hints = listOf("Gabungkan laju: 1/6 + 1/3 = 3/6 = 1/2 bak per jam."),
          explanation = "Dengan laju 1/2 bak/jam, bak penuh dalam 2 jam.",
        ),
      ),
    ),

    // ======================== KUBU 3: B. INDONESIA ========================
    Chapter(
      id = "id_1",
      kubuId = KubuId.INDO,
      order = 1,
      title = "Bab 1: Struktur S-P-O-K, EYD V & Kalimat Efektif",
      subtitle = "Menghindari jebakan kalimat tanpa subjek dan pleonasme",
      passThreshold = 2,
      fundamentalSummary =
        "Kalimat efektif wajib memiliki Subjek (S) dan Predikat (P). Jebakan klasik SNBT adalah menaruh preposisi ('di', 'bagi', 'dalam', 'untuk') tepat di depan calon Subjek sehingga berubah menjadi Keterangan.",
      fundamentalFormula = "Preposisi + Nomina = Keterangan (Bukan Subjek!)",
      guidedQuestion = GateQuestion(
        id = "id_1_g",
        subtestCode = SubtestCode.PBM,
        question = "Manakah kalimat berikut yang memiliki Subjek yang sah dan efektif?",
        options = listOf(
          "Bagi para siswa yang terlambat harap melapor ke piket.",
          "Para siswa yang terlambat harap melapor ke piket.",
          "Dalam rapat itu membahas rencana tryout nasional.",
        ),
        correctIndex = 1,
        hints = listOf("Kata 'Bagi' dan 'Dalam' di awal kalimat membuat kalimat kehilangan Subjek."),
        explanation = "Opsi B memiliki Subjek jelas ('Para siswa yang terlambat') dan Predikat ('harap melapor').",
      ),
      complexScenario =
        "Kalimat teks: \"Di era digitalisasi saat ini sering kali membuat pelajar lebih memilih video ringkas daripada membaca buku teks.\"",
      complexQuestion = GateQuestion(
        id = "id_1_c",
        subtestCode = SubtestCode.PBM,
        question = "Perbaikan paling tepat agar kalimat tersebut efektif adalah...",
        options = listOf(
          "Menghilangkan kata 'Di' di awal kalimat",
          "Mengubah kata 'daripada' menjadi 'ketimbang'",
          "Menambah tanda koma setelah kata 'ringkas'",
        ),
        correctIndex = 0,
        hints = listOf("Cari siapa pelaku dari predikat 'membuat'."),
        explanation = "Menghapus kata depan 'Di' menjadikan 'Era digitalisasi saat ini' sebagai Subjek kalimat.",
      ),
      gateQuestions = listOf(
        GateQuestion(
          id = "id_1_q1",
          subtestCode = SubtestCode.PBM,
          question = "Penulisan seluruh kata baku yang tepat menurut KBBI adalah...",
          options = listOf(
            "sekedar - analisa - praktek",
            "sekadar - analisis - praktik",
            "sekadar - analisa - praktik",
          ),
          correctIndex = 1,
          hints = listOf("Serapan bahasa Inggris '-sis' tetap '-sis', dan bentuk bakunya 'praktik'."),
          explanation = "Bentuk bakunya adalah sekadar, analisis, dan praktik.",
        ),
        GateQuestion(
          id = "id_1_q2",
          subtestCode = SubtestCode.PBM,
          question = "Kalimat yang bebas dari pemborosan kata (pleonasme) adalah...",
          options = listOf(
            "Para hadirin sekalian dimohon berdiri.",
            "Ia naik ke atas panggung perlahan.",
            "Hadirin dimohon berdiri.",
          ),
          correctIndex = 2,
          hints = listOf("'Hadirin' sudah bermakna jamak dan 'naik' pasti ke atas."),
          explanation = "'Hadirin dimohon berdiri' ringkas, efektif, dan bebas pleonasme.",
        ),
        GateQuestion(
          id = "id_1_q3",
          subtestCode = SubtestCode.PBM,
          question = "Penggunaan tanda koma sesuai EYD V terdapat pada kalimat...",
          options = listOf(
            "Meskipun lelah, ia tetap menuntaskan latihan soal.",
            "Ia tetap menuntaskan latihan soal, meskipun lelah.",
            "Ia berkata bahwa, belajar perlu konsistensi.",
          ),
          correctIndex = 0,
          hints = listOf("Anak kalimat di awal wajib dipisahkan koma dari induk kalimat."),
          explanation = "Anak kalimat ('Meskipun lelah') yang mendahului induk kalimat diikuti tanda koma.",
        ),
      ),
    ),
    Chapter(
      id = "id_2",
      kubuId = KubuId.INDO,
      order = 2,
      title = "Bab 2: Ide Pokok, Makna Kontekstual & Kohesi",
      subtitle = "Membedakan payung gagasan paragraf dari detail contoh",
      passThreshold = 2,
      fundamentalSummary =
        "Ide pokok harus memayungi seluruh kalimat dalam paragraf. Jebakan opsi biasanya terlalu sempit (mengutip contoh spesifik) atau terlalu luas (melampaui topik bacaan).",
      guidedQuestion = GateQuestion(
        id = "id_2_g",
        subtestCode = SubtestCode.PPU,
        question = "Ciri opsi jawaban jebakan pada soal Gagasan Utama paragraf adalah...",
        options = listOf(
          "Merangkum inti kalimat utama",
          "Hanya mengambil satu contoh detail atau melakukan overgeneralisasi",
          "Menggunakan sinonim kata kunci teks",
        ),
        correctIndex = 1,
        hints = listOf("Gagasan utama tidak boleh lebih sempit atau lebih luas dari paragraf."),
        explanation = "Detail sempit dan klaim berlebihan adalah dua tipe distraktor paling umum.",
      ),
      complexScenario =
        "Teks: \"Akselerasi digitalisasi di sekolah menuntut penguatan literasi data guru agar teknologi tidak sekadar menggantikan papan tulis dengan proyektor.\"",
      complexQuestion = GateQuestion(
        id = "id_2_c",
        subtestCode = SubtestCode.PPU,
        question = "Maksud kalimat tersebut adalah...",
        options = listOf(
          "Proyektor sudah tidak diperlukan di kelas modern",
          "Digitalisasi pendidikan harus disertai kompetensi pengolahan data, bukan sekadar ganti alat visual",
          "Guru wajib membuat aplikasi sendiri",
        ),
        correctIndex = 1,
        hints = listOf("Perhatikan metafora 'tidak sekadar menggantikan papan tulis dengan proyektor'."),
        explanation = "Intinya adalah pentingnya literasi data guru agar transformasi digital bermakna substantif.",
      ),
      gateQuestions = listOf(
        GateQuestion(
          id = "id_2_q1",
          subtestCode = SubtestCode.PPU,
          question = "Konjungsi antarkalimat yang menyatakan pertentangan adalah...",
          options = listOf("Oleh karena itu,", "Dengan demikian,", "Meskipun demikian,"),
          correctIndex = 2,
          hints = listOf("Dua opsi awal menyatakan simpulan/akibat."),
          explanation = "'Meskipun demikian,' menyatakan hubungan pertentangan.",
        ),
        GateQuestion(
          id = "id_2_q2",
          subtestCode = SubtestCode.PPU,
          question = "Kata 'akselerasi' pada bacaan ilmiah bermakna...",
          options = listOf("Perlambatan", "Percepatan", "Pemerataan"),
          correctIndex = 1,
          hints = listOf("Serapan dari 'acceleration'."),
          explanation = "Akselerasi berarti proses mempercepat (percepatan).",
        ),
        GateQuestion(
          id = "id_2_q3",
          subtestCode = SubtestCode.PBM,
          question = "Penulisan gabungan kata yang benar menurut EYD V adalah...",
          options = listOf("kerjasama, tandatangan", "kerja sama, tanda tangan", "kerjasama, tanda tangan"),
          correctIndex = 1,
          hints = listOf("Gabungan kata umum tanpa awalan-akhiran sekaligus ditulis terpisah."),
          explanation = "'kerja sama' dan 'tanda tangan' ditulis terpisah.",
        ),
      ),
    ),
    Chapter(
      id = "id_3",
      kubuId = KubuId.INDO,
      order = 3,
      title = "Bab 3: Sintesis Multi-Teks & Literasi Sains (HOTS)",
      subtitle = "Membandingkan dua bacaan panjang dan menguji simpulan berbasis data",
      passThreshold = 2,
      fundamentalSummary =
        "Saat membandingkan Teks A dan Teks B di LBI, petakan titik temu (topik bersama) dan titik pisah (apakah B memperluas, mencontohkan, atau mengkritisi risiko dari topik A).",
      guidedQuestion = GateQuestion(
        id = "id_3_g",
        subtestCode = SubtestCode.LBI,
        question = "Jika Teks 1 memaparkan manfaat baterai solid-state dan Teks 2 membahas tingginya biaya tambang litium, hubungan keduanya adalah...",
        options = listOf(
          "Teks 2 membantah kepadatan energi baterai",
          "Teks 2 menyoroti tantangan bahan baku dari teknologi yang dibahas Teks 1",
          "Keduanya tidak berhubungan",
        ),
        correctIndex = 1,
        hints = listOf("Teks 2 tidak menyangkal performa teknis, melainkan mengangkat tantangan biaya hulu."),
        explanation = "Teks 2 melengkapi diskusi dari sisi tantangan rantai pasok dan biaya.",
      ),
      complexScenario =
        "Teks A menyoroti efisiensi AI dalam mempercepat skrining radiologi. Teks B memperingatkan potensi kebocoran rekam medis pasien akibat integrasi cloud pihak ketiga.",
      complexQuestion = GateQuestion(
        id = "id_3_c",
        subtestCode = SubtestCode.LBI,
        question = "Simpulan sintesis yang paling akurat menggabungkan Teks A dan Teks B adalah...",
        options = listOf(
          "Rumah sakit harus melarang seluruh perangkat lunak radiologi",
          "Penerapan AI radiologi berpotensi meningkatkan efisiensi klinis namun menuntut tata kelola keamanan data yang ketat",
          "Kebocoran data hanya terjadi pada rumah sakit kecil",
        ),
        correctIndex = 1,
        hints = listOf("Gabungkan manfaat Teks A dengan mitigasi risiko Teks B tanpa bersikap ekstrem."),
        explanation = "Sintesis seimbang menggabungkan manfaat efisiensi dan keharusan proteksi privasi.",
      ),
      gateQuestions = listOf(
        GateQuestion(
          id = "id_3_q1",
          subtestCode = SubtestCode.LBI,
          question = "Dalam soal Literasi Sains, pernyataan yang valid didukung teks harus...",
          options = listOf(
            "Menggunakan pengetahuan umum di luar bacaan",
            "Terverifikasi langsung oleh fakta atau data di dalam bacaan",
            "Mengandung kata 'selalu' atau 'pasti'",
          ),
          correctIndex = 1,
          hints = listOf("Jangan mengandalkan asumsi luar yang tidak tertulis di teks."),
          explanation = "Validitas pernyataan pada LBI bergantung penuh pada bukti eksplisit di stimulus.",
        ),
        GateQuestion(
          id = "id_3_q2",
          subtestCode = SubtestCode.LBI,
          question = "Jika grafik menunjukkan penurunan emisi di sektor transportasi tapi kenaikan tajam di sektor industri, maka...",
          options = listOf(
            "Total emisi nasional pasti turun",
            "Sektor industri menjadi penyumbang kenaikan emisi utama pada periode tersebut",
            "Transportasi tidak menghasilkan emisi lagi",
          ),
          correctIndex = 1,
          hints = listOf("Hindari klaim 'total pasti turun' jika besarannya tidak dibandingkan."),
          explanation = "Data tersebut hanya memastikan industri mengalami kenaikan tajam.",
        ),
        GateQuestion(
          id = "id_3_q3",
          subtestCode = SubtestCode.LBI,
          question = "Keberpihakan penulis yang netral-analitis ditandai oleh...",
          options = listOf(
            "Penggunaan kata seru emosional",
            "Penyajian argumen pro-kontra disertai bukti data",
            "Ajakan memboikot produk tertentu",
          ),
          correctIndex = 1,
          hints = listOf("Sikap analitis menyeimbangkan sisi positif dan risiko berbasis data."),
          explanation = "Penyajian berimbang dengan bukti data menunjukkan nada netral-analitis.",
        ),
      ),
    ),

    // ======================== KUBU 4: B. INGGRIS ========================
    Chapter(
      id = "en_1",
      kubuId = KubuId.INGGRIS,
      order = 1,
      title = "Bab 1: Subject-Verb, Pronoun & Context Clues",
      subtitle = "Membedah struktur kalimat akademik panjang dan menebak makna kata",
      passThreshold = 2,
      fundamentalSummary =
        "Dalam bacaan ilmiah LBE, Subjek utama sering dipisahkan dari kata kerjanya oleh frasa preposisi (of/in/with). Selalu cari kata benda inti sebelum preposisi pertama.",
      fundamentalFormula = "Core Subject (before 'of/in')  ↔  Main Verb",
      guidedQuestion = GateQuestion(
        id = "en_1_g",
        subtestCode = SubtestCode.LBE,
        question = "\"The rapid expansion of urban transit networks ___ reshaped commuting habits.\"",
        options = listOf("have", "has", "are"),
        correctIndex = 1,
        hints = listOf("Subjek intinya adalah 'expansion' (tunggal), bukan 'networks'."),
        explanation = "Karena 'expansion' adalah singular noun, kata kerja bantu yang tepat adalah 'has'.",
      ),
      complexScenario =
        "Excerpt: \"While early solar panels were notoriously inefficient, modern photovoltaic cells have bridged the gap, rendering fossil subsidies increasingly obsolete.\"",
      complexQuestion = GateQuestion(
        id = "en_1_c",
        subtestCode = SubtestCode.LBE,
        question = "The word \"obsolete\" in the excerpt is closest in meaning to...",
        options = listOf("outdated", "essential", "affordable"),
        correctIndex = 0,
        hints = listOf("Sel surya modern berhasil mengejar efisiensi sehingga subsidi fosil kian tak relevan."),
        explanation = "'Obsolete' bermakna usang / ketinggalan zaman (outdated).",
      ),
      gateQuestions = listOf(
        GateQuestion(
          id = "en_1_q1",
          subtestCode = SubtestCode.LBE,
          question = "\"Neither the researchers nor the lead professor ___ aware of the anomaly.\"",
          options = listOf("was", "were", "are"),
          correctIndex = 0,
          hints = listOf("Pada pola 'Neither A nor B', verb mengikuti subjek terdekat (B = lead professor)."),
          explanation = "'Lead professor' tunggal sehingga memakai 'was'.",
        ),
        GateQuestion(
          id = "en_1_q2",
          subtestCode = SubtestCode.LBE,
          question = "\"Urban planners planted more trees; consequently, they cooled street corridors.\" The word \"they\" refers to...",
          options = listOf("trees", "urban planners", "corridors"),
          correctIndex = 1,
          hints = listOf("Siapa pelaku yang menanam pohon dan mendinginkan koridor jalan?"),
          explanation = "'They' merujuk pada subjek klausa sebelumnya, yakni 'urban planners'.",
        ),
        GateQuestion(
          id = "en_1_q3",
          subtestCode = SubtestCode.LBE,
          question = "Which transition signals a contrast relationship?",
          options = listOf("Furthermore", "Nevertheless", "Therefore"),
          correctIndex = 1,
          hints = listOf("'Furthermore' = tambahan, 'Therefore' = akibat."),
          explanation = "'Nevertheless' berarti 'namun demikian' (pertentangan).",
        ),
      ),
    ),
    Chapter(
      id = "en_2",
      kubuId = KubuId.INGGRIS,
      order = 2,
      title = "Bab 2: Main Idea, Paraphrase & Specific Detail",
      subtitle = "Menemukan gagasan utama dan parafrasa kalimat yang akurat",
      passThreshold = 2,
      fundamentalSummary =
        "Strategi cepat LBE: baca pertanyaan lebih dulu, tandai kata kunci unik (nama, angka, istilah), lalu lakukan scanning paragraf. Untuk parafrasa, pastikan hubungan sebab-akibat tidak terbalik.",
      guidedQuestion = GateQuestion(
        id = "en_2_g",
        subtestCode = SubtestCode.LBE,
        question = "Sentence: \"Despite budget cuts, the observatory discovered three exoplanets.\" Best restatement:",
        options = listOf(
          "Budget cuts prevented the observatory from finding exoplanets.",
          "Even with reduced funding, the observatory still identified three exoplanets.",
          "The observatory cut its budget after discovering three exoplanets.",
        ),
        correctIndex = 1,
        hints = listOf("'Despite' sepadan dengan 'Even with / Although'."),
        explanation = "Opsi B mempertahankan makna kontras antara pemangkasan dana dan keberhasilan penemuan.",
      ),
      complexScenario =
        "Passage: \"Coral bleaching accelerates when sea temperatures stay 1°C above normal for weeks. However, reefs near deep cold currents recover significantly faster.\"",
      complexQuestion = GateQuestion(
        id = "en_2_c",
        subtestCode = SubtestCode.LBE,
        question = "What is the main focus of the passage?",
        options = listOf(
          "Tourism damage on tropical coral reefs",
          "Temperature triggers of coral bleaching and a natural factor aiding recovery",
          "How fishermen measure ocean depth",
        ),
        correctIndex = 1,
        hints = listOf("Cakup kedua kalimat: pemicu pemutihan karang dan faktor pemulihannya."),
        explanation = "Opsi B merangkum kalimat 1 (pemicu suhu) dan kalimat 2 (pemulihan dekat arus dingin).",
      ),
      gateQuestions = listOf(
        GateQuestion(
          id = "en_2_q1",
          subtestCode = SubtestCode.LBE,
          question = "A good paraphrase of an English sentence MUST...",
          options = listOf(
            "Keep the exact same words in reverse order",
            "Preserve the original meaning using different phrasing/synonyms",
            "Add new information not found in the original",
          ),
          correctIndex = 1,
          hints = listOf("Parafrasa mengubah bentuk tanpa mengubah makna."),
          explanation = "Parafrasa yang tepat menjaga makna inti dengan struktur/diksi berbeda.",
        ),
        GateQuestion(
          id = "en_2_q2",
          subtestCode = SubtestCode.LBE,
          question = "\"Scarcely had the concert begun when the power failed.\" This means...",
          options = listOf(
            "The power failed right after the concert started.",
            "The concert never started.",
            "Power failed hours before the concert.",
          ),
          correctIndex = 0,
          hints = listOf("'Scarcely ... when' berarti satu kejadian segera disusul kejadian lain."),
          explanation = "Listrik padam sesaat setelah konser dimulai.",
        ),
        GateQuestion(
          id = "en_2_q3",
          subtestCode = SubtestCode.LBE,
          question = "When a question asks \"The passage implies that...\", the answer is...",
          options = listOf(
            "Directly quoted word-for-word",
            "Logically inferred from textual clues",
            "An extreme statement with 'never'",
          ),
          correctIndex = 1,
          hints = listOf("'Implies' menanyakan kesimpulan tersirat."),
          explanation = "Inferensi didasarkan pada petunjuk logis yang kuat di teks.",
        ),
      ),
    ),
    Chapter(
      id = "en_3",
      kubuId = KubuId.INGGRIS,
      order = 3,
      title = "Bab 3: Author’s Tone, Purpose & Thread Synthesis",
      subtitle = "Membaca sikap penulis dan membandingkan utas opini (HOTS)",
      passThreshold = 2,
      fundamentalSummary =
        "Untuk soal Author's Tone, amati kata sifat dan kata keterangan evaluasi: kata seperti 'promising' menandakan optimistis, 'flawed' menandakan kritis, dan angka statistik netral menandakan objektif/informatif.",
      guidedQuestion = GateQuestion(
        id = "en_3_g",
        subtestCode = SubtestCode.LBE,
        question = "An article describing a new vaccine with words like \"promising breakthrough\" and \"remarkable resilience\" has what tone?",
        options = listOf("Skeptical", "Optimistic", "Sarcastic"),
        correctIndex = 1,
        hints = listOf("Perhatikan muatan positif pada frasa 'promising breakthrough'."),
        explanation = "Diksi positif penuh harapan menunjukkan nada optimistis.",
      ),
      complexScenario =
        "Forum Thread — Post 1 (Maya): \"Remote internships widen access for rural students.\" Post 2 (Rizal): \"True, yet without in-person mentorship, fresh graduates struggle with workplace nuances.\"",
      complexQuestion = GateQuestion(
        id = "en_3_c",
        subtestCode = SubtestCode.LBE,
        question = "How does Rizal respond to Maya’s opinion?",
        options = listOf(
          "He completely denies that remote internships help rural students.",
          "He agrees with the accessibility benefit while pointing out a mentorship limitation.",
          "He suggests banning internships altogether.",
        ),
        correctIndex = 1,
        hints = listOf("Perhatikan struktur 'True, yet...' pada komentar Rizal."),
        explanation = "Rizal mengakui poin aksesibilitas ('True') namun menambahkan catatan kekurangan mentorship ('yet...').",
      ),
      gateQuestions = listOf(
        GateQuestion(
          id = "en_3_q1",
          subtestCode = SubtestCode.LBE,
          question = "A report presenting survey percentages without taking sides has what tone?",
          options = listOf("Alarmist", "Objective / Informative", "Cynical"),
          correctIndex = 1,
          hints = listOf("Tidak memihak = objektif."),
          explanation = "Penyajian fakta dan angka secara berimbang bersifat objektif/informatif.",
        ),
        GateQuestion(
          id = "en_3_q2",
          subtestCode = SubtestCode.LBE,
          question = "If an author writes \"Although automated grading saves time, it fails to capture creative reasoning,\" the author's attitude is...",
          options = listOf(
            "Purely enthusiastic",
            "Balanced yet cautionary",
            "Completely indifferent",
          ),
          correctIndex = 1,
          hints = listOf("Mengakui kelebihan ('saves time') sekaligus memberi peringatan ('fails to capture')."),
          explanation = "Penulis bersikap seimbang namun mengingatkan keterbatasan sistem.",
        ),
        GateQuestion(
          id = "en_3_q3",
          subtestCode = SubtestCode.LBE,
          question = "The primary purpose of a passage that traces how battery costs fell 89% over a decade is to...",
          options = listOf(
            "Entertain readers with fiction",
            "Inform readers about the historical cost decline of batteries",
            "Persuade readers to avoid electric vehicles",
          ),
          correctIndex = 1,
          hints = listOf("Tujuan utama teks ekspositori berbasis data historis adalah menginformasikan."),
          explanation = "Teks tersebut bertujuan menginformasikan tren penurunan biaya baterai.",
        ),
      ),
    ),
  )

  fun chaptersForKubu(kubuId: KubuId): List<Chapter> =
    chapters.filter { it.kubuId == kubuId }.sortedBy { it.order }

  fun chaptersForSubtest(subtest: SubtestCode): List<Chapter> =
    chapters.filter { chapter ->
      chapter.guidedQuestion.subtestCode == subtest ||
        chapter.complexQuestion.subtestCode == subtest ||
        chapter.gateQuestions.any { it.subtestCode == subtest } ||
        subtest in chapter.kubuId.subtests
    }.sortedBy { it.order }

  fun nextChapterInKubu(chapter: Chapter): Chapter? =
    chapters.firstOrNull { it.kubuId == chapter.kubuId && it.order == chapter.order + 1 }
}
