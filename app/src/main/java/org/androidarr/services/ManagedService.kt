package org.androidarr.services

enum class ServiceId {
    RADARR, SONARR, PROWLARR, JELLYFIN, SEERR, TRANSMISSION
}

data class ManagedService(
    val id: ServiceId,
    val displayName: String,
    val description: String,
    val defaultPort: Int,
    val runtime: RuntimeKind
)

enum class RuntimeKind { DOTNET, NODE, NATIVE }

object ServiceCatalog {
    val all = listOf(
        ManagedService(ServiceId.RADARR, "Radarr", "Movie collection manager", 7878, RuntimeKind.DOTNET),
        ManagedService(ServiceId.SONARR, "Sonarr", "TV series manager", 8989, RuntimeKind.DOTNET),
        ManagedService(ServiceId.PROWLARR, "Prowlarr", "Indexer manager", 9696, RuntimeKind.DOTNET),
        ManagedService(ServiceId.JELLYFIN, "Jellyfin", "Media server", 8096, RuntimeKind.NATIVE),
        ManagedService(ServiceId.SEERR, "Seerr", "Media request and discovery portal", 5055, RuntimeKind.NODE),
        ManagedService(ServiceId.TRANSMISSION, "Transmission", "Torrent download client", 9091, RuntimeKind.NATIVE)
    )
}
