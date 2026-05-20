package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [NoteUnit::class, SyllabusChapter::class, StudySessionEvent::class, SimulationSave::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studyDao(): StudyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "prodigy_study_database"
                )
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialSyllabus(database.studyDao())
                    populateInitialNotesAndEvents(database.studyDao())
                }
            }
        }

        private suspend fun populateInitialSyllabus(dao: StudyDao) {
            val initialChapters = listOf(
                // Physics (Class 12th)
                SyllabusChapter(subject = "Physics", chapterName = "Electrostatic Potential & Capacitance", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Physics", chapterName = "Current Electricity", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Physics", chapterName = "Magnetic Effects of Current & Magnetism", boardImportance = "Medium", jeeWeightage = "High"),
                SyllabusChapter(subject = "Physics", chapterName = "Electromagnetic Induction & AC", boardImportance = "High", jeeWeightage = "Medium"),
                SyllabusChapter(subject = "Physics", chapterName = "Electromagnetic Waves", boardImportance = "Low", jeeWeightage = "Low"),
                SyllabusChapter(subject = "Physics", chapterName = "Ray Optics & Optical Instruments", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Physics", chapterName = "Wave Optics", boardImportance = "Medium", jeeWeightage = "Medium"),
                SyllabusChapter(subject = "Physics", chapterName = "Dual Nature of Radiation & Matter", boardImportance = "Medium", jeeWeightage = "High"),
                SyllabusChapter(subject = "Physics", chapterName = "Atoms & Nuclei", boardImportance = "High", jeeWeightage = "Medium"),
                SyllabusChapter(subject = "Physics", chapterName = "Semiconductor Electronics", boardImportance = "High", jeeWeightage = "High"),

                // Chemistry (Class 12th)
                SyllabusChapter(subject = "Chemistry", chapterName = "Solutions", boardImportance = "High", jeeWeightage = "Medium"),
                SyllabusChapter(subject = "Chemistry", chapterName = "Electrochemistry", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Chemistry", chapterName = "Chemical Kinetics", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Chemistry", chapterName = "d & f-Block Elements", boardImportance = "Medium", jeeWeightage = "Medium"),
                SyllabusChapter(subject = "Chemistry", chapterName = "Coordination Compounds", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Chemistry", chapterName = "Haloalkanes & Haloarenes", boardImportance = "High", jeeWeightage = "Medium"),
                SyllabusChapter(subject = "Chemistry", chapterName = "Alcohols, Phenols & Ethers", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Chemistry", chapterName = "Aldehydes, Ketones & Carboxylic Acids", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Chemistry", chapterName = "Amines (Organic Nitrogen Compounds)", boardImportance = "Medium", jeeWeightage = "Medium"),
                SyllabusChapter(subject = "Chemistry", chapterName = "Biomolecules", boardImportance = "High", jeeWeightage = "Low"),

                // Mathematics (Class 12th)
                SyllabusChapter(subject = "Mathematics", chapterName = "Relations & Functions", boardImportance = "Medium", jeeWeightage = "Medium"),
                SyllabusChapter(subject = "Mathematics", chapterName = "Inverse Trigonometric Functions", boardImportance = "Medium", jeeWeightage = "Low"),
                SyllabusChapter(subject = "Mathematics", chapterName = "Matrices", boardImportance = "High", jeeWeightage = "Medium"),
                SyllabusChapter(subject = "Mathematics", chapterName = "Determinants", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Mathematics", chapterName = "Continuity & Differentiability", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Mathematics", chapterName = "Application of Derivatives", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Mathematics", chapterName = "Integrals", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Mathematics", chapterName = "Application of Integrals", boardImportance = "High", jeeWeightage = "Medium"),
                SyllabusChapter(subject = "Mathematics", chapterName = "Differential Equations", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Mathematics", chapterName = "Vector Algebra", boardImportance = "Medium", jeeWeightage = "Medium"),
                SyllabusChapter(subject = "Mathematics", chapterName = "Three Dimensional Geometry", boardImportance = "High", jeeWeightage = "High"),
                SyllabusChapter(subject = "Mathematics", chapterName = "Linear Programming", boardImportance = "Medium", jeeWeightage = "Low"),
                SyllabusChapter(subject = "Mathematics", chapterName = "Probability", boardImportance = "High", jeeWeightage = "High")
            )
            dao.insertSyllabusChapters(initialChapters)
        }

        private suspend fun populateInitialNotesAndEvents(dao: StudyDao) {
            val initialNotes = listOf(
                NoteUnit(
                    title = "✨ My Class 12th Boards Success Plan",
                    content = "Hey shivamsarswat66@gmail.com! Here is your quick checklist to ace Class 12 Boards and cracking JEE:\n\n1. Consolidate your NCERT syllabus. Boards place extreme value on perfect derivations.\n2. Complete previous year questions (PYQs) of consecutive 5 years.\n3. Keep the interactive simulations handy! Visualize Electric field contours and optical ray trace to internalize formulae easily.",
                    subject = "General",
                    tags = "career, onboarding, strategy",
                    sourceStream = "Coach Desk"
                ),
                NoteUnit(
                    title = "⚡ Electrostatics Formula Cheat Sheet (NotebookLM)",
                    content = "Imported from NotebookLM studies:\n- Coulomb force: F = k * q1 * q2 / r^2\n- Electric Field of Point Charge: E = F / q = k * Q / r^2\n- Potential Due to Charge: V = k * Q / r\n- Gauss's Law: φ = q_enclosed / ε_0\n- Electric dipole moment: p = q * 2d. Torque: τ = p x E.\n- Capacitance of parallel plate: C = ε_0 * A / d.",
                    subject = "Physics",
                    tags = "formula, electrostatics, exam-notes",
                    sourceStream = "NotebookLM"
                ),
                NoteUnit(
                    title = "🧪 Haloalkanes Reactions Mind Map",
                    content = "Nucleophilic Substitution (SN1 vs SN2 Mechanisms):\n- SN1: Two-step, carbocation intermediate, polar protic solvent, racemization. Order: 3° > 2° > 1°.\n- SN2: Single-step, pentavalent transition state, polar aprotic solvent, inversion of configuration. Order: 1° > 2° > 3°.\n\nKey Conversions:\n- R-X + aq. KOH -> R-OH\n- R-X + KCN -> R-CN\n- Swarts Reaction: R-X + AgF -> R-F\n- Finkelstein Reaction: R-X + NaI -> R-I (dry acetone)",
                    subject = "Chemistry",
                    tags = "organic, chemistry, reactions",
                    sourceStream = "Manual Upload"
                ),
                NoteUnit(
                    title = "🧮 Calculus: Integration Standard Forms",
                    content = "Important forms for JEE:\n1. ∫ dx / (x^2 + a^2) = (1/a) * tan⁻¹(x/a) + C\n2. ∫ dx / (x^2 - a^2) = (1/2a) * ln|(x - a)/(x + a)| + C\n3. ∫ dx / √(a^2 - x^2) = sin⁻¹(x/a) + C\n4. ∫ √(a^2 - x^2) dx = (x/2)√(a^2-x^2) + (a^2/2)sin⁻¹(x/a) + C\n\nMethod of Integration by Parts (ILATE):\n∫ u v dx = u ∫ v dx - ∫ [ u' ∫ v dx ] dx",
                    subject = "Mathematics",
                    tags = "math, integration, formulae",
                    sourceStream = "NotebookLM"
                ),
                NoteUnit(
                    title = "📝 Quiz 1: Solutions & Colligative Properties (NotebookLM Slide)",
                    content = "Questions:\n1. Why is boiling point elevation observed upon solute addition?\n2. State Henry's Law and its limitations.\n3. What is an ideal solution? Give examples.\n4. Calculate the osmotic pressure of 5% urea solution at 273K.",
                    subject = "Chemistry",
                    isQuiz = true,
                    tags = "quiz, chemistry, boards",
                    sourceStream = "NotebookLM"
                )
            )

            for (note in initialNotes) {
                dao.insertNote(note)
            }

            // Populate some events for current date + soon
            val today = System.currentTimeMillis() / (24 * 60 * 60 * 1000)
            val initialEvents = listOf(
                StudySessionEvent(
                    title = "🔥 12th Board Exam: Physics Board Prep",
                    description = "Focus on Electrostatics derivations & Lenses formula ray diagrams. Download full study resources beforehand.",
                    eventType = "Exam",
                    subject = "Physics",
                    dateEpochDay = today + 3
                ),
                StudySessionEvent(
                    title = "⚡ JEE Mock Test: Full PCM Syllabus",
                    description = "Take the 3-hour timer-bound dummy paper locally. Prioritize Calculus score boost & Chemical Reaction speed.",
                    eventType = "Deadline",
                    subject = "General",
                    dateEpochDay = today + 7
                ),
                StudySessionEvent(
                    title = "✍️ Homework Assignment: Integration PYQs",
                    description = "Crack past 15 years integration questions for both JEE Main & Advanced level.",
                    eventType = "Assignment",
                    subject = "Mathematics",
                    dateEpochDay = today
                ),
                StudySessionEvent(
                    title = "🧪 Laboratory Simulation Session",
                    description = "Observe electric circuits charging / discharging curve and optics focal lengths locally.",
                    eventType = "Study Session",
                    subject = "Physics",
                    dateEpochDay = today + 1
                )
            )

            for (event in initialEvents) {
                dao.insertEvent(event)
            }
        }
    }
}
