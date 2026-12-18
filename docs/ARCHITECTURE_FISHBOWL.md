# Architecture Decision: Adopt Fishbowl as the Android execution foundation

- Status: Accepted for implementation planning
- Date: 2026-12-19
- Upstream project: [Suz41/Fishbowl](https://github.com/Suz41/Fishbowl)
- Reviewed source snapshot: [9475e9185fc8fb0b56c0b3f840475f8b1cdc3da6](https://github.com/Suz41/Fishbowl/tree/9475e9185fc8fb0b56c0b3f840475f8b1cdc3da6)

## Decision

AndroidArr will use Fishbowl as its upstream Android hosting/runtime foundation instead of independently rebuilding the Android-to-Bionic execution and service-hosting layers.

This is an upstream-based adaptation, not a claim that AndroidArr already contains Fishbowl code. The current AndroidArr scaffold remains a separate, minimal prototype until the integration branch is built and validated.

## Why Fishbowl is the right starting point

The reviewed Fishbowl source already contains the difficult platform-specific pieces that AndroidArr's scaffold does not:

1. **Android userland/runtime layout** — a private Termux-derived prefix and home, with executable/runtime files kept inside the app sandbox.
2. **Native .NET hosting** — Jellyfin and companion .NET services are launched through an ARM64 .NET runtime on Android/Bionic.
3. **Process launch and supervision** — direct argument-vector process launches, per-service process tracking, exit observation, bounded worker pools, and recovery handling.
4. **Service registry** — service manifests carry IDs, ports, install/executable paths, health endpoints, runtime dependencies, and state.
5. **Health verification** — process state is not treated as equivalent to a healthy service; local socket/API checks are used.
6. **Android background lifecycle** — a foreground service owns long-lived server operation rather than relying on an Activity staying alive.
7. **Bootstrap and storage handling** — runtime extraction, app-private directories, persistent configuration/data, and backup/restore support already exist.

Relevant reviewed files:
- `app/src/main/java/com/fishbowl/app/services/MediaServiceManager.java`
- `app/src/main/java/com/fishbowl/app/JellyfinController.java`
- `app/src/main/java/com/fishbowl/app/JellyfinServerService.java`
- `app/src/main/java/com/fishbowl/app/JellyfinBootstrapper.java`
- `app/src/main/java/com/fishbowl/app/model/ServiceManifest.java`
- `app/src/main/java/com/fishbowl/app/model/ManagedService.java`
- `app/src/main/java/com/fishbowl/app/services/ProcessExitSupervisor.java`

## AndroidArr service scope

Keep only the services already selected for AndroidArr:

| Service | Runtime family | Initial decision |
|---|---|---|
| Radarr | .NET ARM64/Bionic | First compatibility and launch target |
| Sonarr | .NET ARM64/Bionic | Reuse verified .NET host |
| Prowlarr | .NET ARM64/Bionic | Reuse verified .NET host |
| Jellyfin | .NET ARM64/Bionic | Keep as a separate managed service |
| Seerr | Node.js ARM64 | Add after Node bootstrap is verified |
| Transmission | Native ARM64/Bionic | Separate native executable |

Explicit exclusions: qBittorrent, Lidarr, Jackett, Bazarr, and FlareSolverr are not part of the current AndroidArr scope.

## Integration strategy

1. Create a dedicated AndroidArr integration branch based on the reviewed Fishbowl upstream source.
2. Preserve upstream license notices, copyright notices, and attribution. Rebrand the application identity and UI only after the source baseline builds.
3. Remove Fishbowl-only products and workflows that are outside AndroidArr scope; do not remove shared runtime, storage, lifecycle, security, or supervision infrastructure until replacement tests exist.
4. Keep AndroidArr's service allowlist and selected ports as explicit project-owned configuration.
5. Add automated build and unit tests before changing runtime behavior.
6. Validate on the actual Realme Pad before claiming compatibility. A successful APK build is not proof that a service binary executes.

## Licensing and distribution gate

Fishbowl is licensed under GNU GPL v3. If AndroidArr copies, modifies, or distributes Fishbowl code as a derivative, AndroidArr must comply with GPLv3 for the covered combined work, including preserving notices, providing the corresponding source and build/install scripts to recipients, and displaying applicable legal notices. Third-party components retain their own licenses. This is an engineering release requirement, not an optional attribution note.

## Important compatibility caveats

- Fishbowl's README documents ARM64 Android/Bionic operation and lists Android API 24+ with 4 GB RAM minimum; that is an upstream stated requirement, not a guarantee for this particular tablet or for running every selected service simultaneously.
- Fishbowl's published stack includes more components than AndroidArr needs. We should reuse the foundation selectively rather than ship every upstream service.
- A working Jellyfin/.NET setup does not automatically prove that each Radarr, Sonarr, and Prowlarr release is compatible with the same runtime build. Each service needs its own launch, API-health, persistence, and restart tests.
- The earlier tiny ELF probe is no longer the main architectural gate if we adopt this real-world Bionic hosting foundation. We still need device validation and service-specific compatibility tests.

## Immediate next implementation work

- Pin and import the reviewed Fishbowl source snapshot into an AndroidArr integration branch.
- Build it unchanged first, before rebranding or removing modules.
- Run its baseline tests and inspect all bundled runtime/archive provenance and checksums.
- Then trim the service registry to AndroidArr's six selected services and add a clean AndroidArr identity.
