package com.example.mockserver;

import com.example.mockserver.extensions.CorrelationIdRequestFilter;
import com.example.mockserver.extensions.DynamicResponseTransformer;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.common.Slf4jNotifier;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.extension.responsetemplating.ResponseTemplateTransformer;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

public final class WireMockBootstrap {
    private WireMockBootstrap() {}

    public static void start() {
        int port = getIntEnv("MOCK_PORT", 8080);
        String filesRoot = System.getenv("MOCK_FILES_ROOT");
        if (filesRoot == null || filesRoot.isBlank()) {
            String devPath = System.getProperty("user.dir") + "/src/main/resources";
            filesRoot = java.nio.file.Files.isDirectory(Path.of(devPath)) ? devPath : "";
        }

        WireMockConfiguration config = WireMockConfiguration.wireMockConfig()
                .port(port)
                .notifier(new Slf4jNotifier(true))
                .extensions(List.of(
                        new ResponseTemplateTransformer(true),
                        new DynamicResponseTransformer(),
                        new CorrelationIdRequestFilter()
                ));

        if (!filesRoot.isBlank()) {
            config = config.usingFilesUnderDirectory(filesRoot);
        }

        String proxyBase = System.getenv("UPSTREAM_PROXY_BASE");
        if (proxyBase != null && !proxyBase.isBlank()) {
            config = config.proxyUrl(proxyBase);
        }

        WireMockServer server = new WireMockServer(config);
        server.start();

        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        if (!filesRoot.isBlank()) {
            System.out.println("WireMock started on port " + port + ", filesRoot=" + Path.of(filesRoot).toAbsolutePath());
        } else {
            System.out.println("WireMock started on port " + port + ", using classpath resources");
        }
    }

    private static int getIntEnv(String name, int defaultValue) {
        String raw = System.getenv(name);
        if (raw == null || raw.isBlank()) return defaultValue;
        try { return Integer.parseInt(raw); } catch (NumberFormatException e) { return defaultValue; }
    }
}


