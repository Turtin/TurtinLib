package dev.turtin.turtinlib.client.modmenu;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.terraformersmc.modmenu.api.UpdateChannel;
import com.terraformersmc.modmenu.api.UpdateChecker;
import com.terraformersmc.modmenu.api.UpdateInfo;
import dev.turtin.turtinlib.client.TurtinlibClient;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.metadata.ModMetadata;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicReference;

public class LibUpdateChecker implements UpdateChecker {
    private static LocalDateTime latestRequest = LocalDateTime.now().minusHours(420);

    public static void allowUpdateRefresh() {
        latestRequest.minusMinutes(10);
    }

    @Override
    public @Nullable UpdateInfo checkForUpdates() {
        return new UpdateInfo() {
            private static Version latestReleases;

            @Override
            public boolean isUpdateAvailable() {
                Version version = getCurrentVersion();
                if (version.compareTo(getLatestVersion()) < 0) {
                    return true;
                }
                return false;
            }

            @Override
            public @Nullable String getDownloadLink() {
                return "https://github.com/Turtin/TurtinLib/releases";
            }

            @Override
            public @NotNull UpdateChannel getUpdateChannel() {
                return getReleaseType(latestReleases);
            }

            private UpdateChannel getReleaseType(Version release) {
                if (release.getFriendlyString().endsWith("ALPHA")) {
                    return UpdateChannel.ALPHA;
                } else if (release.getFriendlyString().endsWith("BETA")) {
                    return UpdateChannel.BETA;
                } else {
                    return UpdateChannel.RELEASE;
                }
            }

            private Version getLatestVersion() {
                if (latestReleases == null) {
                    latestReleases = getCurrentVersion();
                }

                if (latestRequest.isAfter(LocalDateTime.now().minusMinutes(5))) {
                    return latestReleases;
                }

                HttpClient httpClient = HttpClient.newHttpClient();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("https://github.com/Turtin/TurtinLib/releases"))
                        .header("Accept", "application/json")
                        .GET()
                        .build();

                Version release = httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(response -> {
                    if (response.statusCode() != 200) {
                        System.out.println("Failed to retrieve updates for " + TurtinlibClient.MOD_ID);
                        System.out.println("https://github.com/Turtin/TurtinLib/releases -> " + response.statusCode());
                        return null;
                    }

                    JsonArray releases = JsonParser.parseString(response.body())
                            .getAsJsonObject()
                            .getAsJsonObject("payload")
                            .getAsJsonObject("releasesIndexRoute")
                            .getAsJsonArray("toc");

                    Version latestVersion = getCurrentVersion();
                    for (JsonElement versionData : releases.getAsJsonArray()) {
                        String versionName = versionData.getAsJsonObject().getAsJsonPrimitive("label").getAsString();
                        try {
                            Version version = Version.parse(versionName);
                            if (latestVersion.compareTo(version) < 0) {
                                switch (UpdateChannel.getUserPreference()) { // Check the update channel and compare the user preferences
                                    case BETA -> {
                                        if (getReleaseType(version) == UpdateChannel.ALPHA) {
                                            continue;
                                        }
                                    }
                                    case RELEASE -> {
                                        if (getReleaseType(version) != UpdateChannel.RELEASE) {
                                            continue;
                                        }
                                    }
                                }
                                latestVersion = version;
                            }
                        } catch (VersionParsingException e) {
                            System.out.println("Failed to parse version number for: " + versionName);
                        }
                    }

                    return latestVersion;
                }).join();
                httpClient.shutdown();

                if (release != null) {
                    latestReleases = release;
                }

                latestRequest = LocalDateTime.now();
                return latestReleases;
            }

            private Version getCurrentVersion() {
                AtomicReference<Version> versionAtomicReference = new AtomicReference<>();
                FabricLoader.getInstance().getModContainer(TurtinlibClient.MOD_ID).ifPresent(container -> {
                    ModMetadata metadata = container.getMetadata();
                    versionAtomicReference.set(metadata.getVersion());
                });

                return versionAtomicReference.get();
            }
        };
    }
}
