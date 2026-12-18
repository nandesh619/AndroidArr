package org.androidarr.host

import android.content.Context
import android.os.Build
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Executes a tiny ARM64 Android/Bionic PIE from both the APK's extracted native
 * library directory and app-private writable storage. This is a feasibility
 * check only; it does not install or start any media service.
 */
object ElfExecutionProbe {
    private const val SUCCESS_MARKER = "ANDROIDARR_ELF_PROBE_OK"
    private const val EXPECTED_EXIT = 23

    fun run(context: Context): String = buildString {
        appendLine("AndroidArr ELF feasibility probe")
        appendLine("Android API: ${Build.VERSION.SDK_INT}")
        appendLine("Target SDK: ${context.applicationInfo.targetSdkVersion}")
        appendLine("Supported ABIs: ${Build.SUPPORTED_ABIS.joinToString()}")
        appendLine("64-bit process: ${android.os.Process.is64Bit()}")
        appendLine("nativeLibraryDir: ${context.applicationInfo.nativeLibraryDir}")
        appendLine()

        val packaged = File(context.applicationInfo.nativeLibraryDir, "libexecprobe.so")
        appendLine(execute("Packaged native-library directory", packaged))

        if (packaged.isFile) {
            val copied = File(context.filesDir, "execprobe")
            try {
                packaged.inputStream().use { input ->
                    copied.outputStream().use { output -> input.copyTo(output) }
                }
                check(copied.setExecutable(true, true)) {
                    "Could not mark copied probe executable"
                }
                appendLine(execute("Copied into writable app-private storage", copied))
            } catch (t: Throwable) {
                appendLine("Copy preparation failed: ${t.javaClass.name}: ${t.message}")
            }
        } else {
            appendLine("Probe binary missing: ${packaged.absolutePath}")
        }

        appendLine()
        appendLine("Pass condition: marker '$SUCCESS_MARKER' and exit code $EXPECTED_EXIT.")
        appendLine("This result tests executable loading only; it does not prove Radarr compatibility.")
    }

    private fun execute(label: String, file: File): String {
        if (!file.isFile) return "$label: FILE_NOT_FOUND (${file.absolutePath})"
        if (!file.canExecute()) return "$label: NOT_EXECUTABLE (${file.absolutePath})"

        return try {
            val process = ProcessBuilder(file.absolutePath)
                .redirectErrorStream(true)
                .start()
            val finished = process.waitFor(8, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                process.waitFor(2, TimeUnit.SECONDS)
            }
            val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
            val exitCode = if (finished) process.exitValue() else null
            val passed = finished && exitCode == EXPECTED_EXIT && output.contains(SUCCESS_MARKER)

            buildString {
                appendLine(label)
                appendLine("Path: ${file.absolutePath}")
                appendLine("Result: ${if (passed) "PASS" else "FAIL"}")
                appendLine("Exit: ${exitCode ?: "TIMEOUT"}")
                appendLine("Output: ${output.ifEmpty { "<empty>" }}")
            }
        } catch (t: Throwable) {
            "$label: ERROR ${t.javaClass.name}: ${t.message}"
        }
    }
}
