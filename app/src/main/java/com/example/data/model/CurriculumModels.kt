package com.example.data.model

enum class LearningMode(
  val title: String,
  val badge: String,
  val description: String,
) {
  ADAPTIF(
    title = "Adaptif",
    badge = "Adaptif",
    description = "Aplikasi otomatis menyesuaikan rekomendasi materi & tingkat soal dengan kondisi belajarmu.",
  ),
  EMPAT_RUANG(
    title = "4 Ruang",
    badge = "4 Ruang",
    description = "7 subtes disederhanakan menjadi 4 ruang inti: Indonesia, Inggris, Logika, dan Matematika.",
  ),
  STANDAR(
    title = "Standar",
    badge = "7 Subtes",
    description = "Belajar terstruktur memilih 7 subtes resmi UTBK lalu mempelajari bab materi UTBK.",
  ),
  COMPLEX(
    title = "Complex",
    badge = "Mastery Lock",
    description = "Pahami materi lalu aplikasikan langsung sampai benar-benar bisa sebelum lanjut ke bab berikutnya.",
  ),
}

enum class KubuId(
  val title: String,
  val subtitle: String,
  val subtests: List<SubtestCode>,
) {
  INDO("Indonesia", "PPU, PBM & Literasi B. Indonesia", listOf(SubtestCode.PPU, SubtestCode.PBM, SubtestCode.LBI)),
  INGGRIS("Inggris", "Literasi Bahasa Inggris", listOf(SubtestCode.LBE)),
  LOGIKA("Logika", "Penalaran Umum & Silogisme", listOf(SubtestCode.PU)),
  MATEMATIS("Matematika", "Pengetahuan Kuantitatif & PM", listOf(SubtestCode.PK, SubtestCode.PM)),
}

enum class SubtestCode(val label: String, val fullName: String, val normalQuestions: Int, val normalMinutes: Int) {
  PU("PU", "Penalaran Umum", 30, 30),
  PPU("PPU", "Pengetahuan & Pemahaman Umum", 20, 15),
  PBM("PBM", "Pemahaman Bacaan & Menulis", 20, 25),
  PK("PK", "Pengetahuan Kuantitatif", 20, 20),
  LBI("LBI", "Literasi Bahasa Indonesia", 30, 42),
  LBE("LBE", "Literasi Bahasa Inggris", 20, 20),
  PM("PM", "Penalaran Matematika", 20, 43),
}

enum class SocialCategory(val label: String) {
  INDONESIA("Indonesia"),
  INGGRIS("Inggris"),
  LOGIKA("Logika"),
  MATEMATIKA("Matematika"),
  TIPS("Tips UTBK"),
}

enum class QuestionFormat(val displayName: String) {
  MCQ("Pilihan Ganda (A–E)"),
  COMPLEX_TABLE("Majemuk Kompleks (Benar/Salah)"),
  SHORT_ANSWER("Isian Singkat"),
}

enum class AdaptiveMode(val step: Int, val title: String, val subtitle: String) {
  FUNDAMENTAL(1, "1. Fundamental", "Pahami Konsep"),
  TERBIMBING(2, "2. Aplikasi Terbimbing", "Latihan + Hint"),
  COMPLEX(3, "3. Aplikasi HOTS", "Multi-Konsep"),
  GATE(4, "4. Uji Sampai Bisa", "Lulus Buka Lanjut"),
}

enum class MasteryStatus {
  UNSEEN,
  WRONG,
  LEARNING,
  MASTERED,
}

enum class DrillMasteryFilter(val title: String, val description: String) {
  NOT_MASTERED("Belum Dikuasai", "Belum dikerjakan atau masih salah"),
  WRONG_ONLY("Pernah Salah", "Fokus ulangi jebakan masa lalu"),
  ALL("Semua Soal", "Campur seluruh soal tersedia"),
}

enum class TryoutMode(val title: String) {
  MINI("Tryout Mini"),
  NORMAL("Tryout Normal"),
}

data class GateQuestion(
  val id: String,
  val subtestCode: SubtestCode,
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val hints: List<String>,
  val explanation: String,
)

data class Chapter(
  val id: String,
  val kubuId: KubuId,
  val order: Int,
  val title: String,
  val subtitle: String,
  val passThreshold: Int,
  val fundamentalSummary: String,
  val fundamentalFormula: String? = null,
  val guidedQuestion: GateQuestion,
  val complexScenario: String,
  val complexQuestion: GateQuestion,
  val gateQuestions: List<GateQuestion>,
)

data class UtbkOption(
  val key: String,
  val text: String,
)

data class ComplexTableRow(
  val id: String,
  val statement: String,
)

data class UtbkQuestion(
  val id: String,
  val subtestCode: SubtestCode,
  val topic: String,
  val tier: Int,
  val format: QuestionFormat,
  val stimulusTitle: String,
  val stimulusSentences: List<String>,
  val questionText: String,
  val mcqOptions: List<UtbkOption> = emptyList(),
  val correctMcqKey: String = "",
  val tableRows: List<ComplexTableRow> = emptyList(),
  val correctTableMap: Map<String, String> = emptyMap(),
  val acceptedShortAnswers: List<String> = emptyList(),
  val shortAnswerPlaceholder: String = "Masukkan jawaban angka...",
  val explanation: String,
  val trapAnalysis: String,
  val irtDifficulty: Double = 0.0,
)

sealed interface UserAnswer {
  data class Mcq(val selectedKey: String) : UserAnswer
  data class Table(val choices: Map<String, String>) : UserAnswer
  data class Short(val text: String) : UserAnswer
}

data class EvaluatedAttempt(
  val question: UtbkQuestion,
  val userAnswer: UserAnswer?,
  val correct: Boolean,
  val flagged: Boolean,
  val timeSpentSec: Int,
)
