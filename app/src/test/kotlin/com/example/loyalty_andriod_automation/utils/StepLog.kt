package com.example.loyalty_andriod_automation.utils

import java.io.BufferedWriter
import java.io.File
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Numbered, human-readable steps for live console output during test runs.
 *
 * Every line is prefixed with [AUTOMATION-STEP] so you can filter Appium/framework noise:
 *   ./gradlew :app:test ... 2>&1 | grep AUTOMATION-STEP
 *
 * A copy is also written under build/reports/automation-steps/
 */
object StepLog {

    const val MARKER = "[AUTOMATION-STEP]"

    private val stepCounter = ThreadLocal.withInitial { 0 }
    private val stepLines = ThreadLocal.withInitial { mutableListOf<String>() }
    private val currentTestName = ThreadLocal<String?>()
    private val stepFileWriter = ThreadLocal<BufferedWriter?>()

    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss")

    fun beginTest(testName: String, description: String? = null) {
        stepCounter.set(0)
        stepLines.get().clear()
        currentTestName.set(testName)

        val dir = File("build/reports/automation-steps").apply { mkdirs() }
        val safeName = testName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val logFile = File(dir, "$safeName.log")
        stepFileWriter.set(logFile.bufferedWriter())

        println()
        banner("TEST START: $testName")
        if (!description.isNullOrBlank()) {
            line("Description: $description")
        }
        line("Step log file: ${logFile.absolutePath}")
        line("Console tip: pipe output through grep '$MARKER' for steps only")
        println()
    }

    /** Major numbered step (use in tests and helpers). */
    fun step(message: String) {
        val number = stepCounter.get() + 1
        stepCounter.set(number)
        val entry = "Step $number: $message"
        stepLines.get().add(entry)
        line(entry)
    }

    /** Sub-step detail (page actions, Allure steps) — not numbered. */
    fun detail(message: String) {
        line("    • $message")
    }

    /** Informational line without step number. */
    fun info(message: String) {
        line(message)
    }

    fun endTest(status: String) {
        val name = currentTestName.get() ?: "unknown"
        println()
        line("-".repeat(72))
        line("STEP LOG ($status) — ${stepLines.get().size} numbered step(s)")
        stepLines.get().forEach { line("  $it") }
        banner("TEST END: $name — $status")
        println()

        try {
            stepFileWriter.get()?.flush()
            stepFileWriter.get()?.close()
        } catch (_: Exception) {
        }
        stepFileWriter.set(null)
        stepLines.get().clear()
        stepCounter.set(0)
        currentTestName.set(null)
    }

    fun numberedStepCount(): Int = stepCounter.get()

    private fun banner(text: String) {
        line("=".repeat(72))
        line(text)
        line("=".repeat(72))
    }

    private fun line(message: String) {
        val time = LocalTime.now().format(timeFormat)
        val formatted = "[$time] $MARKER $message"
        println(formatted)
        try {
            stepFileWriter.get()?.write(formatted)
            stepFileWriter.get()?.newLine()
            stepFileWriter.get()?.flush()
        } catch (_: Exception) {
        }
    }
}
