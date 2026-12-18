package org.androidarr.host

import android.content.Context
import android.os.Build
import android.system.Os
import java.io.File
import java.util.concurrent.TimeUnit

object ElfExecutionProbe {
    fun run(context: Context): String = buildString {
        appendLine("AndroidArr ELF feasibility probe")
        appendLine("Android API: ${Build.VERSION.SDK_INT}")
        appendLine("Target SDK: ${context.applicationInfo.targetSdkVersion}")
        appendLine("ABI: ${Build.SUPPORTED_ABIS.joinToString()}")
        appendLine("64-bit process: ${android.os.Process.is64Bit()}")
        appendLine("SELinux: ${runCatching { Os.getenforce().toString() }.getOrDefault("unavailable")}")
        val packaged = File(context.applicationInfo.nativeLibraryDir, "libexecprobe.so")
        appendLine(execute("Packaged native-library directory", packaged))
        if (packaged.isFile) {
            val copied = File(context.filesDir, "execprobe")
            runCatching {
                packaged.inputStream().use { input -> copied.outputStream().use { output -> input.copyTo(output) } }
                copied.setExecutable(true, true)
            }.onFailure { appendLine("Copy preparation failed: ${it.javaClass.simpleName}: ${it.message}") }
            appendLine(execute("Copied into writable app-private storage", copied))
        } else appendLine("Probe binary missing: $packaged")
        appendLine("Expected success marker: ANDROIDARR_ELF_PROBE_OK; intentional exit code: 23.")
        appendLine("Share this report. No server runtime is installed or started.")
    }

    private fun execute(label: String, file: File): String {
        if (!file.exists()) return "$label: FILE_NOT_FOUND ($file)"
        return try {
            val process = ProcessBuilder(file.absolutePath).start()
            val stdout = process.inputStream.bufferedReader().use { it.readText() }
            val stderr = process.errorStream.bufferedReader().use { it.readText() }
            val finished = process.waitFor(8, TimeUnit.SECONDS)
            if (!finished) process.destroyForcibly()
            buildString {
                appendLine(label)
                appendLine("Path: $file")
                appendLine("Exit: ${if (finished) process.exitValue() else "TIMEOUT"}")
                appendLine("stdout: $stdout")
                appendLine("stderr: $stderr")
            }
        } catch (t: Throwable) {
            "$label\\nPath: $file\\nERROR: ${t.javaClass.name}: ${t.message}"
        }
    }
}
