
package com.example.digitalfarmingassistantv2

/*
 * FACTORY METHOD design pattern (GoF) - crop diagnosis
 *
 *   Creator (abstract)           DiagnosisService      createEngine()  <- the factory method
 *   ConcreteCreator              AiDiagnosisService, LocalDiagnosisService
 *   Product (interface)          DiagnosisEngine       analyze(path)
 *   ConcreteProduct              AiDiagnosisEngine, LocalDiagnosisEngine
 *
 * The app (AppVm) only talks to DiagnosisService / DiagnosisEngine. It never says "new
 * AiDiagnosisEngine()". Each concrete creator decides which engine to build, so a new
 * way of diagnosing (for example a TensorFlow Lite model) is added by writing two small
 * classes, without changing AppVm.
 */

/** What every engine returns, so the rest of the app does not care which engine produced it. */
data class DiagnosisOutcome(
    val code: String,
    val disease: Int,
    val rot: Int,
    val pest: Int,
    val problem: String,
    val adviceEn: String,
    val adviceBn: String,
    val source: String
)

// ---------------- Product ----------------
interface DiagnosisEngine {
    /** Short label saved with the result: "AI" or "LOCAL". */
    val label: String

    fun analyze(path: String): DiagnosisOutcome
}

// ---------------- Concrete products ----------------
/** Sends the photo to DeepSeek (see AiDiagnosis.kt). Needs internet and an API key. */
class AiDiagnosisEngine : DiagnosisEngine {
    override val label: String = "AI"

    override fun analyze(path: String): DiagnosisOutcome {
        val r = aiAnalyze(path)
        return DiagnosisOutcome(r.code, r.disease, r.rot, r.pest, r.problem, r.adviceEn, r.adviceBn, label)
    }
}

/** On-device colour check (see Logic.kt). Works offline. */
class LocalDiagnosisEngine : DiagnosisEngine {
    override val label: String = "LOCAL"

    override fun analyze(path: String): DiagnosisOutcome {
        val r = analyzeImage(path)
        return DiagnosisOutcome(r.code, r.disease, r.rot, r.pest, "", "", "", label)
    }
}

// ---------------- Creator ----------------
abstract class DiagnosisService {
    /** THE FACTORY METHOD: each subclass decides which engine to create. */
    abstract fun createEngine(): DiagnosisEngine

    /** Uses the product through its interface only; it does not know the concrete class. */
    fun diagnose(path: String): DiagnosisOutcome {
        val engine = createEngine()
        return engine.analyze(path)
    }
}

// ---------------- Concrete creators ----------------
class AiDiagnosisService : DiagnosisService() {
    override fun createEngine(): DiagnosisEngine = AiDiagnosisEngine()
}

class LocalDiagnosisService : DiagnosisService() {
    override fun createEngine(): DiagnosisEngine = LocalDiagnosisEngine()
}

/** The client picks a creator: AI when a key is configured, otherwise the on-device engine. */
fun chooseDiagnosisService(): DiagnosisService =
    if (AiConfig.isFilled()) AiDiagnosisService() else LocalDiagnosisService()
