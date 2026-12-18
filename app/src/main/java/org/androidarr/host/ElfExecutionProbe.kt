package org.androidarr.host

import android.content.Context
import android.os.Build
import android.system.Os
import java.io.File
import java.util.concurrent.TimeUnit

data class ProbeResult(
    val title: String,
    val command: String,
    val exitCode: Int?,
    val stdout: String,
    val stderr: String,
    val error: String?
) {
    fun render(): String = buildString {
        appendLine(title)
        appendLine("Command: $command")
        appendLine("Exit: ${exitCode ?: "not started"}")
        if (stdout.isNotBlank()) appendLine("stdout:\\n$stdout")
        if (stderr.isNotBlank()) appendLine("stderr:\\n$stderr")
        if (error != null) appendLine("error: $error")
    }
}

object ElfExecutionProbe {
    fun run(context: Context): String = buildString {
        appendLine("AndroidArr ELF feasibility probe")
        appendLine("Android API: ${Build.VERSION.SDK_INT}")
        appendLine("Target SDK: ${context.applicationInfo.targetSdkVersion}")
        appendLine("ABI: ${Build.SUPPORTED_ABIS.joinToString()}")
        appendLine("64-bit process: ${android.os.Process.is64Bit()}")
        appendLine("SELinux: ${runCatching { Os.getenforce().toString() }.getOrDefault("unavailable")}")
        appendLine("nativeLibraryDir: ${context.applicationInfo.nativeLibraryDir}")
        appendLine()

        val packaged = File(context.applicationInfo.nativeLibraryDir, "libexecprobe.so")
        appendLine(execute("Packaged native-library directory", packaged))
        if (packaged.isFile) {
            val copied = File(context.filesDir, "execprobe")
            runCatching {
                packaged.inputStream().use { input -> copied.outputStream().use(input::copyTo) }
                copied.setExecutable(true, true)
            }.onFailure {
                appendLine("Copy-to-app-files preparation failed: ${it.javaClass.simpleName}: ${it.message}")
            }
            appendLine(execute("Copied into writable app-private storage", copied))
        } else {
            appendLine("Probe binary missing at expected path. This build may not include the NDK probe.")
        }
        appendLine()
        appendLine("Expected successful probe output contains ANDROIDARR_ELF_PROBE_OK and exit code 23.")
        appendLine("Share this complete report; it does not install or modify any server runtime.")
    }

    private fun execute(label: String, file: File): String {
        if (!file.exists()) return "$label: FILE_NOT_FOUND ($file)\\n"
        return try {
            val process = ProcessBuilder(file.absolutePath).start()
            val stdout = process.inputStream.bufferedReader().use { it.readText() }
            val stderr = process.errorStream.bufferedReader().use { it.readText() }
            val finished = process.waitFor(8, TimeUnit.SECONDS)
            if (!finished) process.destroyForcibly()
            ProbeResult(label, file.absolutePath, if (finished) process.exitValue() else null,
                stdout, stderr, if (finished) null else "Timed out after 8 seconds").render()
        } catch (t: Throwable) {
            ProbeResult(label, file.absolutePath, null, "", "",
                "${t.javaClass.name}: ${t.message}").render()
        }
    }
}
