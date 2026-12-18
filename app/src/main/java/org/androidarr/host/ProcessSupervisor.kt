package org.androidarr.host

import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Owns independent child processes. Arguments are passed as a list, never through a shell.
 * Do not expose a service as healthy until its own API health check succeeds.
 */
class ProcessSupervisor {
    private val processes = ConcurrentHashMap<String, Process>()

    @Synchronized
    fun start(
        serviceId: String,
        executable: File,
        arguments: List<String>,
        workingDirectory: File,
        environment: Map<String, String> = emptyMap()
    ) {
        check(executable.isFile && executable.canExecute()) {
            "Executable missing or not executable: ${executable.path}"
        }
        check(workingDirectory.isDirectory) {
            "Working directory missing: ${workingDirectory.path}"
        }
        check(processes[serviceId]?.isAlive != true) {
            "$serviceId is already running"
        }

        val builder = ProcessBuilder(listOf(executable.absolutePath) + arguments)
            .directory(workingDirectory)
            .redirectErrorStream(true)

        builder.environment().putAll(environment)
        processes[serviceId] = builder.start()
    }

    fun isAlive(serviceId: String): Boolean = processes[serviceId]?.isAlive == true

    @Synchronized
    fun stop(serviceId: String, timeoutSeconds: Long = 8) {
        val process = processes.remove(serviceId) ?: return
        process.destroy()
        if (!process.waitFor(timeoutSeconds, java.util.concurrent.TimeUnit.SECONDS)) {
            process.destroyForcibly()
        }
    }

    @Synchronized
    fun stopAll() {
        processes.keys.toList().forEach(::stop)
    }
}
