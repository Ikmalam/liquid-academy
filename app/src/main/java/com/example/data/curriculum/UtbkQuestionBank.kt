package com.example.data.curriculum

import com.example.data.model.ComplexTableRow
import com.example.data.model.QuestionFormat
import com.example.data.model.SubtestCode
import com.example.data.model.UtbkOption
import com.example.data.model.UtbkQuestion

object UtbkQuestionBank {

  val allQuestions: List<UtbkQuestion> = listOf(
    // ======================== PU (Penalaran Umum) ========================
    UtbkQuestion(
      id = "pu_1",
      subtestCode = SubtestCode.PU,
      topic = "Silogisme & Implikasi",
      tier = 1,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Syarat Kelulusan Seleksi",
      stimulusSentences = listOf(
        "Jika siswa rutin mengerjakan latihan soal terstruktur, maka kecepatan analisisnya meningkat.",
        "Siswa yang kecepatan analisisnya meningkat lebih siap menghadapi ujian berbasis komputer."
      ),
      questionText = "Fakta: Kecepatan analisis Rina tidak meningkat. Simpulan yang paling sahih adalah...",
      mcqOptions = listOf(
        UtbkOption("A", "Rina lebih siap menghadapi ujian berbasis komputer"),
        UtbkOption("B", "Rina tidak rutin mengerjakan latihan soal terstruktur"),
        UtbkOption("C", "Rina malas belajar setiap hari"),
        UtbkOption("D", "Soal latihan Rina terlalu sulit"),
        UtbkOption("E", "Tidak dapat disimpulkan apa pun")
      ),
      correctMcqKey = "B",
      explanation = "Dengan Modus Tollens pada premis pertama (P → Q dan ~Q), dapat disimpulkan ~P: Rina tidak rutin mengerjakan latihan soal terstruktur.",
      trapAnalysis = "Opsi C adalah over-assumption ('malas'), padahal premis hanya membicarakan keteraturan latihan terstruktur.",
      irtDifficulty = 0.2
    ),
    UtbkQuestion(
      id = "pu_2",
      subtestCode = SubtestCode.PU,
      topic = "Evaluasi Argumen",
      tier = 2,
      format = QuestionFormat.COMPLEX_TABLE,
      stimulusTitle = "Dampak Jam Kerja Fleksibel",
      stimulusSentences = listOf(
        "Survei pada 200 perusahaan teknologi menunjukkan 78% perusahaan dengan jam kerja fleksibel mengalami kenaikan retensi karyawan 30%.",
        "Namun, perusahaan manufaktur tidak mengalami kenaikan serupa karena jadwal mesin produksi.",
        "Direktur HR Perusahaan Software X berkata: 'Jika kita terapkan jam kerja fleksibel, retensi kita pasti naik minimal 30%.'"
      ),
      questionText = "Tentukan apakah setiap pernyataan berikut BENAR atau SALAH terkait argumen Direktur HR!",
      tableRows = listOf(
        ComplexTableRow("0", "Perusahaan X berada di sektor yang relevan dengan hasil positif survei."),
        ComplexTableRow("1", "Kesimpulan 'pasti naik minimal 30%' valid secara logika deduktif."),
        ComplexTableRow("2", "Data manufaktur menunjukkan kerja fleksibel tidak berlaku universal di semua sektor.")
      ),
      correctTableMap = mapOf("0" to "B", "1" to "S", "2" to "B"),
      explanation = "Pernyataan 1 Benar (Software = teknologi). Pernyataan 2 Salah (78% ≠ pasti). Pernyataan 3 Benar (manufaktur menjadi pengecualian).",
      trapAnalysis = "Waspadai kata mutlak 'pasti' atau 'semua' ketika premis hanya memberikan angka probabilitas (78%).",
      irtDifficulty = 0.7
    ),
    UtbkQuestion(
      id = "pu_3",
      subtestCode = SubtestCode.PU,
      topic = "Pola Bilangan & Penalaran Kuantitatif",
      tier = 1,
      format = QuestionFormat.SHORT_ANSWER,
      stimulusTitle = "Deret Bertingkat",
      stimulusSentences = listOf(
        "Perhatikan barisan bilangan berikut: 3, 6, 11, 18, 27, ..."
      ),
      questionText = "Tuliskan suku berikutnya dalam barisan bilangan tersebut!",
      acceptedShortAnswers = listOf("38"),
      shortAnswerPlaceholder = "Masukkan bilangan bulat...",
      explanation = "Selisih antar suku berurutan adalah +3, +5, +7, +9. Selisih berikutnya +11, sehingga 27 + 11 = 38.",
      trapAnalysis = "Sebagian siswa salah menjumlahkan +10 alih-alih pola bilangan ganjil +11.",
      irtDifficulty = 0.1
    ),
    UtbkQuestion(
      id = "pu_4",
      subtestCode = SubtestCode.PU,
      topic = "Penalaran Analitik",
      tier = 2,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Jadwal Presentasi Kelompok",
      stimulusSentences = listOf(
        "Empat tim (K, L, M, N) presentasi bergantian dari urutan 1 hingga 4.",
        "Tim K tampil tepat sebelum Tim M, dan Tim N tidak tampil di urutan terakhir."
      ),
      questionText = "Jika Tim L tampil di urutan ke-1, tim manakah yang PASTI tampil di urutan ke-4?",
      mcqOptions = listOf(
        UtbkOption("A", "Tim K"),
        UtbkOption("B", "Tim L"),
        UtbkOption("C", "Tim M"),
        UtbkOption("D", "Tim N"),
        UtbkOption("E", "Tim K atau Tim M")
      ),
      correctMcqKey = "C",
      explanation = "Slot 1 = L. Tersisa slot 2, 3, 4. Karena N ≠ 4 dan K tepat sebelum M (K-M bersebelahan), maka urutannya wajib L(1) - N(2) - K(3) - M(4).",
      trapAnalysis = "Jika lupa syarat 'tepat sebelum', siswa bisa mengira K dan M bisa dipisahkan oleh N.",
      irtDifficulty = 0.55
    ),

    // ======================== PPU (Pengetahuan & Pemahaman Umum) ========================
    UtbkQuestion(
      id = "ppu_1",
      subtestCode = SubtestCode.PPU,
      topic = "Makna Kontekstual & Imbuhan",
      tier = 1,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Ekonomi Sirkular Perkotaan",
      stimulusSentences = listOf(
        "Pemerintah kota menginisiasi revitalisasi pasar tradisional agar tetap berdaya saing di tengah gempuran lokapasar.",
        "Langkah ini diharapkan mampu menopang perputaran ekonomi warga."
      ),
      questionText = "Makna kata 'revitalisasi' yang paling tepat pada konteks kalimat di atas adalah...",
      mcqOptions = listOf(
        UtbkOption("A", "Penutupan sementara bangunan lama"),
        UtbkOption("B", "Proses menghidupkan atau menggiatkan kembali"),
        UtbkOption("C", "Pengalihan fungsi menjadi pusat perkantoran"),
        UtbkOption("D", "Pemasangan tarif retribusi baru"),
        UtbkOption("E", "Pemindahan lokasi ke pinggir kota")
      ),
      correctMcqKey = "B",
      explanation = "Menurut KBBI, revitalisasi berarti proses, cara, perbuatan menghidupkan atau menggiatkan kembali.",
      trapAnalysis = "Opsi C (alih fungsi) adalah jebakan yang mirip dengan 'relokasi' atau 'konversi', bukan revitalisasi.",
      irtDifficulty = 0.1
    ),
    UtbkQuestion(
      id = "ppu_2",
      subtestCode = SubtestCode.PPU,
      topic = "Kepaduan & Relasi Paragraf",
      tier = 2,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Transisi Energi Wilayah Timur",
      stimulusSentences = listOf(
        "(1) Potensi energi surya di kawasan timur Indonesia sangat melimpah sepanjang tahun.",
        "(2) Namun, biaya logistik pengiriman panel dan baterai ke pulau terpencil masih cukup tinggi.",
        "(3) Oleh karena itu, skema pembiayaan campuran mulai dirancang untuk menekan biaya investasi awal."
      ),
      questionText = "Hubungan antara kalimat (2) dan kalimat (3) adalah...",
      mcqOptions = listOf(
        UtbkOption("A", "Kalimat (3) mempertentangkan fakta pada kalimat (2)"),
        UtbkOption("B", "Kalimat (3) merupakan solusi/tindak lanjut atas kendala di kalimat (2)"),
        UtbkOption("C", "Kalimat (3) memberi contoh fisik panel surya"),
        UtbkOption("D", "Kalimat (2) adalah simpulan dari kalimat (3)"),
        UtbkOption("E", "Keduanya menjelaskan potensi geografis")
      ),
      correctMcqKey = "B",
      explanation = "Konjungsi 'Oleh karena itu' menandai solusi kebijakan yang merespons kendala biaya logistik pada kalimat (2).",
      trapAnalysis = "Jangan tertukar antara hubungan pertentangan (kalimat 1 ke 2) dengan hubungan solusi/akibat (kalimat 2 ke 3).",
      irtDifficulty = 0.4
    ),
    UtbkQuestion(
      id = "ppu_3",
      subtestCode = SubtestCode.PPU,
      topic = "Makna Kontekstual & Imbuhan",
      tier = 1,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Pola Makna Imbuhan",
      stimulusSentences = listOf(
        "Dalam kalimat 'Para peneliti mendokumentasikan temuan artefak di gua purba', terdapat bentuk kata berimbuhan me-kan."
      ),
      questionText = "Makna imbuhan me-kan yang sepola dengan 'mendokumentasikan' terdapat pada kalimat...",
      mcqOptions = listOf(
        UtbkOption("A", "Adik membawakan ibu segelas air hangat."),
        UtbkOption("B", "Tim arsiparis mengarsipkan dokumen negara secara digital."),
        UtbkOption("C", "Hujan deras membasahkan seluruh halaman rumah."),
        UtbkOption("D", "Ayah membelikan sepeda untuk ulang tahun."),
        UtbkOption("E", "Penjaga menyalakan lampu taman.")
      ),
      correctMcqKey = "B",
      explanation = "'Mendokumentasikan' bermakna memasukkan/menyimpan ke dalam dokumentasi, sepola dengan 'mengarsipkan' (memasukkan ke dalam arsip).",
      trapAnalysis = "Opsi A dan D bermakna benefaktif (untuk orang lain), sedangkan opsi C dan E bermakna kausatif (membuat jadi).",
      irtDifficulty = 0.6
    ),

    // ======================== PBM (Pemahaman Bacaan & Menulis) ========================
    UtbkQuestion(
      id = "pbm_1",
      subtestCode = SubtestCode.PBM,
      topic = "Kalimat Efektif & S-P-O-K",
      tier = 0,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Penyuntingan Teks Akademik",
      stimulusSentences = listOf(
        "(1) Di masa transisi iklim saat ini membuat petani sulit memprediksi awal musim tanam.",
        "(2) Akibatnya, jadwal penyaluran pupuk bersubsidi perlu disesuaikan dengan data curah hujan terkini."
      ),
      questionText = "Alasan ketidakbakuan/ketidakefektifan kalimat (1) adalah...",
      mcqOptions = listOf(
        UtbkOption("A", "Tidak memiliki objek penderita"),
        UtbkOption("B", "Penggunaan preposisi 'Di' di awal kalimat menghilangkan Subjek"),
        UtbkOption("C", "Kata 'memprediksi' seharusnya ditulis 'memperhatikan'"),
        UtbkOption("D", "Terdapat pengulangan kata yang tidak perlu"),
        UtbkOption("E", "Tanda koma setelah 'saat ini' wajib ditambahkan")
      ),
      correctMcqKey = "B",
      explanation = "Preposisi 'Di' membuat 'Di masa transisi iklim saat ini' menjadi Keterangan sehingga predikat 'membuat' kehilangan Subjek.",
      trapAnalysis = "Menambah tanda koma (Opsi E) tidak menyelamatkan struktur kalimat yang kehilangan Subjek.",
      irtDifficulty = 0.15
    ),
    UtbkQuestion(
      id = "pbm_2",
      subtestCode = SubtestCode.PBM,
      topic = "EYD V & Ejaan Baku",
      tier = 1,
      format = QuestionFormat.COMPLEX_TABLE,
      stimulusTitle = "Audit Ejaan EYD V",
      stimulusSentences = listOf(
        "Perhatikan tiga kalimat berikut dalam sebuah naskah laporan sekolah."
      ),
      questionText = "Tentukan apakah penulisan setiap kalimat di bawah ini BENAR atau SALAH menurut EYD V!",
      tableRows = listOf(
        ComplexTableRow("0", "Analisis risiko banjir sudah disusun sejak awal tahun."),
        ComplexTableRow("1", "Para hadirin sekalian dimohon menempati kursi yang tersedia."),
        ComplexTableRow("2", "Meskipun hujan deras, peserta upacara tetap mengikuti kegiatan.")
      ),
      correctTableMap = mapOf("0" to "B", "1" to "S", "2" to "B"),
      explanation = "Kalimat 1 baku ('analisis', 'risiko'). Kalimat 2 tidak efektif/pleonasme ('Para hadirin sekalian'). Kalimat 3 benar memakai koma setelah anak kalimat di awal.",
      trapAnalysis = "Banyak siswa mengira 'resiko' yang baku; menurut KBBI bentuk bakunya adalah 'risiko'.",
      irtDifficulty = 0.45
    ),
    UtbkQuestion(
      id = "pbm_3",
      subtestCode = SubtestCode.PBM,
      topic = "EYD V & Ejaan Baku",
      tier = 1,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Penulisan Judul & Huruf Kapital",
      stimulusSentences = listOf(
        "Seorang siswa akan menuliskan judul esai bertema pelestarian bahasa daerah."
      ),
      questionText = "Penulisan judul karangan yang sesuai kaidah EYD V adalah...",
      mcqOptions = listOf(
        UtbkOption("A", "Upaya Pelestarian Bahasa Daerah Di Era Digital"),
        UtbkOption("B", "Upaya Pelestarian Bahasa Daerah di Era Digital"),
        UtbkOption("C", "Upaya pelestarian bahasa daerah di era digital"),
        UtbkOption("D", "Upaya Pelestarian Bahasa Daerah Di era Digital"),
        UtbkOption("E", "Upaya Pelestarian Bahasa Daerah di era Digital")
      ),
      correctMcqKey = "B",
      explanation = "Setiap kata pada judul diawali huruf kapital KECUALI kata tugas/preposisi di tengah judul seperti 'di', 'ke', 'dari', 'yang', 'dan'.",
      trapAnalysis = "Kata depan 'di' sering salah dikapitalisasi menjadi 'Di' pada judul.",
      irtDifficulty = 0.2
    ),

    // ======================== PK (Pengetahuan Kuantitatif) ========================
    UtbkQuestion(
      id = "pk_1",
      subtestCode = SubtestCode.PK,
      topic = "Pertidaksamaan & Nilai Mutlak",
      tier = 0,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Jebakan Tanda Negatif",
      stimulusSentences = listOf(
        "Diberikan pertidaksamaan linear satu variabel: -2x + 5 < 11."
      ),
      questionText = "Himpunan nilai x yang memenuhi pertidaksamaan tersebut adalah...",
      mcqOptions = listOf(
        UtbkOption("A", "x < -3"),
        UtbkOption("B", "x > -3"),
        UtbkOption("C", "x > 3"),
        UtbkOption("D", "x < 8"),
        UtbkOption("E", "x > -8")
      ),
      correctMcqKey = "B",
      explanation = "-2x < 11 - 5 → -2x < 6. Dibagi -2 (tanda berbalik!), sehingga x > -3.",
      trapAnalysis = "Opsi A (x < -3) adalah jebakan klasik karena lupa membalik tanda '<' saat dibagi -2.",
      irtDifficulty = -0.2
    ),
    UtbkQuestion(
      id = "pk_2",
      subtestCode = SubtestCode.PK,
      topic = "Pertidaksamaan & Nilai Mutlak",
      tier = 1,
      format = QuestionFormat.SHORT_ANSWER,
      stimulusTitle = "Nilai Ekstrem Bilangan Bulat",
      stimulusSentences = listOf(
        "Diketahui x dan y adalah bilangan bulat yang memenuhi -2x + 4 ≥ -8 dan 1 ≤ y ≤ 4."
      ),
      questionText = "Berapakah nilai maksimum dari x + 2y? (Isikan bilangan bulat saja)",
      acceptedShortAnswers = listOf("14"),
      shortAnswerPlaceholder = "Ketik angka...",
      explanation = "-2x ≥ -12 → x ≤ 6. Nilai maksimum x = 6 dan y = 4, maka maks (x + 2y) = 6 + 2(4) = 14.",
      trapAnalysis = "Jika lupa membalik tanda, siswa mengira x ≥ 6 sehingga tidak ada nilai maksimum.",
      irtDifficulty = 0.45
    ),
    UtbkQuestion(
      id = "pk_3",
      subtestCode = SubtestCode.PK,
      topic = "Fungsi & Persamaan Kuadrat",
      tier = 2,
      format = QuestionFormat.COMPLEX_TABLE,
      stimulusTitle = "Karakteristik Parabola",
      stimulusSentences = listOf(
        "Diberikan fungsi kuadrat f(x) = x² - 4x + 3."
      ),
      questionText = "Tentukan apakah setiap pernyataan mengenai grafik f(x) di bawah ini BENAR atau SALAH!",
      tableRows = listOf(
        ComplexTableRow("0", "Grafik memotong sumbu-x di titik (1, 0) dan (3, 0)."),
        ComplexTableRow("1", "Nilai minimum fungsi f(x) adalah -2."),
        ComplexTableRow("2", "Sumbu simetri parabola berada pada garis x = 2.")
      ),
      correctTableMap = mapOf("0" to "B", "1" to "S", "2" to "B"),
      explanation = "f(x) = (x - 1)(x - 3) memotong sumbu-x di x=1 dan x=3. Sumbu simetri x = -(-4)/2 = 2, dan nilai minimum f(2) = 4 - 8 + 3 = -1 (bukan -2).",
      trapAnalysis = "Periksa nilai minimum dengan substitusi langsung x = 2 ke fungsi, jangan menebak dari konstanta.",
      irtDifficulty = 0.5
    ),
    UtbkQuestion(
      id = "pk_4",
      subtestCode = SubtestCode.PK,
      topic = "Kecukupan Data",
      tier = 2,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Analisis Kecukupan Data",
      stimulusSentences = listOf(
        "Apakah bilangan bulat positif n habis dibagi 6?",
        "(1) n habis dibagi 2.",
        "(2) n habis dibagi 3."
      ),
      questionText = "Putuskan apakah pernyataan (1) dan (2) berikut cukup untuk menjawab pertanyaan tersebut!",
      mcqOptions = listOf(
        UtbkOption("A", "Pernyataan (1) SAJA cukup, tetapi (2) SAJA tidak cukup"),
        UtbkOption("B", "Pernyataan (2) SAJA cukup, tetapi (1) SAJA tidak cukup"),
        UtbkOption("C", "DUA pernyataan BERSAMA-SAMA cukup, tetapi SATU pernyataan saja tidak cukup"),
        UtbkOption("D", "Pernyataan (1) SAJA cukup dan (2) SAJA cukup"),
        UtbkOption("E", "Pernyataan (1) dan (2) tidak cukup")
      ),
      correctMcqKey = "C",
      explanation = "n=4 habis dibagi 2 tapi tidak habis dibagi 6; n=9 habis dibagi 3 tapi tidak habis dibagi 6. Karena KPK(2,3)=6, gabungan (1) dan (2) memastikan n habis dibagi 6.",
      trapAnalysis = "Jangan terkecoh menganggap salah satu faktor prima (2 atau 3) sudah cukup sendirian.",
      irtDifficulty = 0.65
    ),

    // ======================== LBI (Literasi Bahasa Indonesia) ========================
    UtbkQuestion(
      id = "lbi_1",
      subtestCode = SubtestCode.LBI,
      topic = "Sintesis Multi-Teks",
      tier = 2,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Pemanfaatan AI dalam Diagnosis Medis",
      stimulusSentences = listOf(
        "Teks 1: Algoritma kecerdasan buatan di instalasi radiologi mampu menyaring ribuan foto toraks dalam hitungan menit sehingga dokter dapat memprioritaskan pasien darurat lebih cepat.",
        "Teks 2: Laporan keamanan siber kesehatan mencatat bahwa integrasi platform AI berbasis cloud pihak ketiga meningkatkan risiko paparan rekam medis bila enkripsi tidak berstandar ketat."
      ),
      questionText = "Simpulan sintesis yang paling akurat menggabungkan Teks 1 dan Teks 2 adalah...",
      mcqOptions = listOf(
        UtbkOption("A", "AI radiologi terbukti gagal membantu dokter di rumah sakit"),
        UtbkOption("B", "Kecepatan skrining medis berbasis AI perlu diimbangi tata kelola keamanan data pasien yang ketat"),
        UtbkOption("C", "Semua rumah sakit dilarang menggunakan layanan cloud"),
        UtbkOption("D", "Dokter radiologi akan digantikan sepenuhnya oleh algoritma"),
        UtbkOption("E", "Enkripsi data hanya dibutuhkan pada foto toraks")
      ),
      correctMcqKey = "B",
      explanation = "Opsi B menyatukan keunggulan efisiensi klinis (Teks 1) dan keharusan mitigasi risiko keamanan data (Teks 2).",
      trapAnalysis = "Opsi A, C, dan D bersifat ekstrem dan meniadakan fakta positif di Teks 1.",
      irtDifficulty = 0.55
    ),
    UtbkQuestion(
      id = "lbi_2",
      subtestCode = SubtestCode.LBI,
      topic = "Literasi Sains & Data",
      tier = 2,
      format = QuestionFormat.COMPLEX_TABLE,
      stimulusTitle = "Efek Pulau Bahang Perkotaan (Urban Heat Island)",
      stimulusSentences = listOf(
        "Permukaan aspal gelap menyerap hingga 85% radiasi matahari dan melepaskannya kembali pada malam hari, membuat suhu pusat kota 3°C–4°C lebih tinggi dibanding daerah pinggiran bervegetasi.",
        "Uji coba pengecatan atap reflektif putih di distrik komersial menurunkan suhu permukaan atap hingga 12°C dan memangkas beban pendingin ruangan sebesar 18%."
      ),
      questionText = "Berdasarkan bacaan, tentukan apakah pernyataan berikut BENAR atau SALAH!",
      tableRows = listOf(
        ComplexTableRow("0", "Daerah pinggiran bervegetasi cenderung lebih sejuk daripada pusat kota beraspal gelap."),
        ComplexTableRow("1", "Pengecatan atap reflektif menurunkan suhu udara kota secara keseluruhan sebesar 12°C."),
        ComplexTableRow("2", "Penurunan suhu permukaan atap berkorelasi dengan berkurangnya pemakaian listrik pendingin ruangan.")
      ),
      correctTableMap = mapOf("0" to "B", "1" to "S", "2" to "B"),
      explanation = "Pernyataan 1 Benar. Pernyataan 2 Salah karena 12°C adalah penurunan suhu PERMUKAAN atap, bukan suhu udara kota. Pernyataan 3 Benar (beban AC turun 18%).",
      trapAnalysis = "Jebakan klasik LBI: menukar objek pengukuran dari 'suhu permukaan atap' menjadi 'suhu udara kota'.",
      irtDifficulty = 0.75
    ),
    UtbkQuestion(
      id = "lbi_3",
      subtestCode = SubtestCode.LBI,
      topic = "Literasi Sains & Data",
      tier = 1,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Mikroplastik di Ekosistem Laut",
      stimulusSentences = listOf(
        "Serat sintetis dari pencucian pakaian berbahan poliester menjadi salah satu penyumbang utama mikroplastik perairan.",
        "Pemasangan filter serat pada mesin cuci rumah tangga dapat menahan hingga 80% pelepasan serat ke saluran pembuangan."
      ),
      questionText = "Berdasarkan teks, langkah pencegahan di tingkat hulu rumah tangga yang efektif adalah...",
      mcqOptions = listOf(
        UtbkOption("A", "Menyaring air laut di muara sungai saja"),
        UtbkOption("B", "Memasang filter penahan serat pada mesin cuci"),
        UtbkOption("C", "Mengganti seluruh saluran kota dengan pipa besi"),
        UtbkOption("D", "Menghentikan konsumsi ikan laut"),
        UtbkOption("E", "Mencuci pakaian menggunakan air bersuhu mendidih")
      ),
      correctMcqKey = "B",
      explanation = "Teks secara eksplisit menyebut filter serat pada mesin cuci rumah tangga mampu menahan hingga 80% pelepasan serat.",
      trapAnalysis = "Opsi A bekerja di hilir (muara), bukan di tingkat rumah tangga sesuai pertanyaan.",
      irtDifficulty = 0.05
    ),

    // ======================== LBE (Literasi Bahasa Inggris) ========================
    UtbkQuestion(
      id = "lbe_1",
      subtestCode = SubtestCode.LBE,
      topic = "Vocabulary & Context",
      tier = 1,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Renewable Energy Transition",
      stimulusSentences = listOf(
        "While early solar panels were notoriously inefficient, modern photovoltaic cells have bridged the gap, rendering fossil subsidies increasingly obsolete."
      ),
      questionText = "The word \"obsolete\" in the passage is closest in meaning to...",
      mcqOptions = listOf(
        UtbkOption("A", "outdated"),
        UtbkOption("B", "essential"),
        UtbkOption("C", "profitable"),
        UtbkOption("D", "mandatory"),
        UtbkOption("E", "temporary")
      ),
      correctMcqKey = "A",
      explanation = "'Obsolete' means no longer produced or used; out of date (outdated).",
      trapAnalysis = "'Essential' and 'profitable' contradict the contrast implied by 'While early panels were inefficient...'.",
      irtDifficulty = 0.15
    ),
    UtbkQuestion(
      id = "lbe_2",
      subtestCode = SubtestCode.LBE,
      topic = "Author's Tone & Thread Synthesis",
      tier = 2,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Remote Internships Discussion Thread",
      stimulusSentences = listOf(
        "Maya: Remote internships widen career access for students in rural regions without forcing costly relocation.",
        "Rizal: True, yet without spontaneous in-person mentorship, junior interns often miss subtle workplace norms."
      ),
      questionText = "How does Rizal's comment relate to Maya's argument?",
      mcqOptions = listOf(
        UtbkOption("A", "Rizal rejects Maya's point about rural accessibility."),
        UtbkOption("B", "Rizal agrees on accessibility while highlighting a mentorship trade-off."),
        UtbkOption("C", "Rizal proves that rural students dislike remote work."),
        UtbkOption("D", "Rizal argues that relocation is free for all interns."),
        UtbkOption("E", "Rizal changes the topic to university tuition.")
      ),
      correctMcqKey = "B",
      explanation = "By starting with 'True, yet...', Rizal validates the accessibility benefit before introducing a mentorship limitation.",
      trapAnalysis = "Avoid option A: 'True' explicitly shows partial agreement, not total rejection.",
      irtDifficulty = 0.45
    ),
    UtbkQuestion(
      id = "lbe_3",
      subtestCode = SubtestCode.LBE,
      topic = "Inference & Main Idea",
      tier = 2,
      format = QuestionFormat.COMPLEX_TABLE,
      stimulusTitle = "Coral Bleaching & Deep Currents",
      stimulusSentences = listOf(
        "Coral bleaching accelerates when ocean temperatures remain 1°C above normal for several consecutive weeks.",
        "However, longitudinal surveys reveal that reefs located near deep cold-water upwellings recover up to three times faster."
      ),
      questionText = "Determine whether each statement is TRUE (Benar) or FALSE (Salah) based on the passage!",
      tableRows = listOf(
        ComplexTableRow("0", "Prolonged warm water above normal levels triggers coral bleaching."),
        ComplexTableRow("1", "All coral reefs recover at the exact same speed regardless of location."),
        ComplexTableRow("2", "Cold-water upwellings appear to aid coral reef recovery.")
      ),
      correctTableMap = mapOf("0" to "B", "1" to "S", "2" to "B"),
      explanation = "Statement 1 is True. Statement 2 is False because reefs near cold upwellings recover up to 3x faster. Statement 3 is True.",
      trapAnalysis = "Extreme qualifiers like 'All' and 'exact same' usually signal a false statement when the passage contrasts groups.",
      irtDifficulty = 0.5
    ),

    // ======================== PM (Penalaran Matematika) ========================
    UtbkQuestion(
      id = "pm_1",
      subtestCode = SubtestCode.PM,
      topic = "Optimasi & Persentase",
      tier = 2,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Efisiensi Bahan Bakar Armada Logistik",
      stimulusSentences = listOf(
        "Dalam kondisi normal pada kecepatan 60 km/jam dengan muatan 4 ton, truk menghabiskan 1 liter solar untuk jarak 8 km.",
        "Setiap kenaikan kecepatan 20% dari kecepatan normal menurunkan efisiensi jarak tempuh per liter sebesar 10%."
      ),
      questionText = "Jika truk bermuatan 4 ton melaju 72 km/jam sejauh 360 km, berapa liter solar yang dibutuhkan?",
      mcqOptions = listOf(
        UtbkOption("A", "45 liter"),
        UtbkOption("B", "48 liter"),
        UtbkOption("C", "50 liter"),
        UtbkOption("D", "54 liter"),
        UtbkOption("E", "60 liter")
      ),
      correctMcqKey = "C",
      explanation = "Kecepatan 72 km/jam naik 20% dari 60 km/jam. Efisiensi turun 10% dari 8 km/liter menjadi 7,2 km/liter. Solar dibutuhkan = 360 / 7,2 = 50 liter.",
      trapAnalysis = "Opsi A (45 liter) muncul jika lupa mengurangi efisiensi 10%; Opsi D (54 liter) muncul jika langsung mengalikan 45 dengan 1,2.",
      irtDifficulty = 0.75
    ),
    UtbkQuestion(
      id = "pm_2",
      subtestCode = SubtestCode.PM,
      topic = "Peluang & Kombinatorika",
      tier = 1,
      format = QuestionFormat.SHORT_ANSWER,
      stimulusTitle = "Pemilihan Pengurus Kelas",
      stimulusSentences = listOf(
        "Dari 6 kandidat terbaik, akan dipilih 1 orang ketua dan 1 orang sekretaris (jabatan tidak boleh dirangkap)."
      ),
      questionText = "Berapa banyak susunan pasangan ketua dan sekretaris yang dapat dibentuk?",
      acceptedShortAnswers = listOf("30"),
      shortAnswerPlaceholder = "Masukkan angka...",
      explanation = "Karena jabatan berbeda (memperhatikan urutan): 6 pilihan ketua × 5 pilihan sekretaris = 30 susunan.",
      trapAnalysis = "Siswa sering keliru memakai kombinasi C(6,2) = 15, padahal posisi Ketua dan Sekretaris berbeda.",
      irtDifficulty = 0.25
    ),
    UtbkQuestion(
      id = "pm_3",
      subtestCode = SubtestCode.PM,
      topic = "Laju & Debit",
      tier = 2,
      format = QuestionFormat.MCQ,
      stimulusTitle = "Pengisian Tangki Air Otomatis",
      stimulusSentences = listOf(
        "Keran A seorang diri mampu mengisi tangki kosong hingga penuh dalam 6 jam.",
        "Keran B seorang diri mampu mengisi tangki yang sama hingga penuh dalam 3 jam."
      ),
      questionText = "Jika keran A dan B dibuka bersamaan sejak tangki kosong, berapa jam waktu hingga tangki penuh?",
      mcqOptions = listOf(
        UtbkOption("A", "1,5 jam"),
        UtbkOption("B", "2 jam"),
        UtbkOption("C", "2,5 jam"),
        UtbkOption("D", "3 jam"),
        UtbkOption("E", "4,5 jam")
      ),
      correctMcqKey = "B",
      explanation = "Laju gabungan = 1/6 + 1/3 = 3/6 = 1/2 tangki per jam, sehingga penuh dalam 2 jam.",
      trapAnalysis = "Opsi E (4,5 jam) adalah jebakan klasik merata-ratakan waktu (6 + 3)/2.",
      irtDifficulty = 0.3
    ),
    UtbkQuestion(
      id = "pm_4",
      subtestCode = SubtestCode.PM,
      topic = "Statistika & Rata-rata",
      tier = 1,
      format = QuestionFormat.SHORT_ANSWER,
      stimulusTitle = "Rata-rata Nilai Tryout",
      stimulusSentences = listOf(
        "Rata-rata skor 4 kali tryout pertama Dimas adalah 600.",
        "Setelah mengikuti tryout ke-5, rata-ratanya naik menjadi 620."
      ),
      questionText = "Berapakah skor Dimas pada tryout ke-5 tersebut?",
      acceptedShortAnswers = listOf("700"),
      shortAnswerPlaceholder = "Masukkan bilangan bulat...",
      explanation = "Total 4 tryout = 4 × 600 = 2.400. Total 5 tryout = 5 × 620 = 3.100. Skor ke-5 = 3.100 - 2.400 = 700.",
      trapAnalysis = "Jangan hanya menambahkan 20 poin ke 600; kenaikan rata-rata berlaku untuk ke-5 ujian sekaligus.",
      irtDifficulty = 0.35
    ),
  )

  fun topicsForSubtest(subtest: SubtestCode): List<String> =
    allQuestions.filter { it.subtestCode == subtest }.map { it.topic }.distinct()

  fun buildMiniTryoutSet(): List<UtbkQuestion> {
    // Proportional across all 7 subtests (up to 2 per subtest = 14 questions)
    return SubtestCode.entries.flatMap { code ->
      allQuestions.filter { it.subtestCode == code }.take(2)
    }
  }

  fun buildNormalTryoutBlocks(): List<Pair<SubtestCode, List<UtbkQuestion>>> {
    // 7 sequential blocking subtests representing the full UTBK-SNBT structure
    return SubtestCode.entries.map { code ->
      code to allQuestions.filter { it.subtestCode == code }
    }
  }
}
