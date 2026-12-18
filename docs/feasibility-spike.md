# AndroidArr Feasibility Spike 0.1

## Purpose

Before bundling media-server runtimes, establish which executable-loading paths Android permits on the Realme Pad. This diagnostic build does not install or launch Radarr, Sonarr, Prowlarr, Jellyfin, Seerr, or Transmission.

## Test APKs

GitHub Actions builds two variants:

- **Modern**: target SDK 35.
- **Legacy 28**: target SDK 28, isolated experiment only.

Both contain a tiny ARM64 Android PIE executable packaged as a native library. The app attempts to execute it from Android's extracted native-library directory, then copies it to writable app-private storage and tries again.

Success is identified by stdout containing `ANDROIDARR_ELF_PROBE_OK` and exit code `23`. Exit 23 is intentional.

## Run on the Realme Pad

1. Open the GitHub Actions run for **AndroidArr ELF Feasibility Spike** on branch `spike/elf-execution`.
2. Download artifact `androidarr-elf-feasibility-apks`.
3. Install and run the **modern** APK first.
4. Press **Run ELF execution tests**, then **Copy report**.
5. Repeat with the **legacy28** APK. The variants have separate application IDs and can coexist.
6. Send both reports, including any installation or launch error.

Keep SELinux enforcing. Do not change phantom-process settings or other system settings for this test.

## Interpretation

| Packaged native-library directory | Writable app storage | Meaning |
|---|---|---|
| Pass | Fail | Bundled/extracted executable path may be viable; downloaded executable path is blocked |
| Pass | Pass | Both paths work in this configuration; production hardening is still required |
| Fail | Fail | Investigate binary packaging, ABI, linker, SELinux, and Android execution policy |
| Legacy passes, modern fails | Any | Target-SDK policy may be implicated; API 28 is not automatically acceptable for production |
| Both fail | Any | Capture exact exception/errno and device logs before choosing another runtime strategy |

Results are specific to Android version, target SDK, APK packaging, device policy, and SELinux state. They do not prove that any media-service runtime will work.

## Production gates

Before any runtime installer ships, AndroidArr must verify SHA-256 hashes, reject archive path traversal and unsafe symlinks, stage installs atomically, retain rollback capability, and never execute untrusted downloads. .NET, Node.js, and native service runtimes each need separate compatibility tests after this ELF gate.

## Result record

Capture device model, Android/API version, target SDK, ABI, SELinux state, both execution outcomes, exit codes, stdout, stderr, and exceptions.
