package io.github.xekue.htmassage.export;

import io.github.xekue.htmassage.web.LanguagePaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Step 10: turns the running Spring Boot site into plain files that any web host can serve.
 *
 * Runs ONLY with the "export" profile:
 *     java -jar target/htmassage-0.0.1-SNAPSHOT.jar --spring.profiles.active=export
 *
 * What it does, right after the app has started:
 *   1. asks the app for every page in Bulgarian and English (normal HTTP requests to itself)
 *   2. saves each answer as a file:   /prices -> prices.html,  /en/prices -> en/prices.html
 *   3. copies everything in static/ (CSS, JavaScript, images)
 *   4. saves sitemap.xml, robots.txt, 404.html and .htaccess (settings for the Apache web host)
 *   5. stops the app (exit code 0 = OK, 1 = something failed -> GitHub Actions shows a red X)
 *
 * The pages are rendered by the same controllers, services and Thymeleaf templates as always,
 * so the exported site is exactly what you see on localhost:8080.
 */
@Component
@Profile("export")
public class StaticSiteExporter {

    private static final Logger log = LoggerFactory.getLogger(StaticSiteExporter.class);

    private final Environment environment;
    private final Path outputDir;
    private final HttpClient http = HttpClient.newHttpClient();

    public StaticSiteExporter(Environment environment,
                              @Value("${app.export.output-dir:target/site}") String outputDir) {
        this.environment = environment;
        this.outputDir = Path.of(outputDir).toAbsolutePath().normalize();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void export(ApplicationReadyEvent event) {
        ApplicationContext context = event.getApplicationContext();
        int exitCode = 0;
        try {
            exportSite();
        } catch (Exception e) {
            log.error("Static export FAILED: {}", e.getMessage(), e);
            exitCode = 1;
        }
        final int code = exitCode;
        // close Spring cleanly, then end the program with the right exit code
        System.exit(SpringApplication.exit(context, () -> code));
    }

    private void exportSite() throws IOException, InterruptedException {
        // "local.server.port" = the port the app really started on (export uses a random free port)
        String base = "http://localhost:" + environment.getRequiredProperty("local.server.port");
        prepareEmptyFolder();

        List<String> written = new ArrayList<>();
        for (String page : LanguagePaths.PAGES) {
            for (String path : List.of(page, LanguagePaths.toEnglish(page))) {
                saveText(fetch(base + path, 200), fileFor(path));
                written.add(fileFor(path));
            }
        }
        saveText(fetch(base + "/not-found", 200), "404.html");
        saveText(fetch(base + "/sitemap.xml", 200), "sitemap.xml");
        saveText(fetch(base + "/robots.txt", 200), "robots.txt");
        saveText(HTACCESS, ".htaccess");

        int assets = copyStaticFiles();
        log.info("Static export OK: {} pages + 404, sitemap, robots, .htaccess and {} files from static/ -> {}",
                written.size(), assets, outputDir);
    }

    /** /  -> index.html,   /prices -> prices.html,   /en/ -> en/index.html,   /en/prices -> en/prices.html */
    static String fileFor(String path) {
        if (path.endsWith("/")) {
            return path.substring(1) + "index.html";
        }
        return path.substring(1) + ".html";
    }

    private String fetch(String url, int expectedStatus) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != expectedStatus) {
            throw new IllegalStateException(url + " answered " + response.statusCode() + " instead of " + expectedStatus);
        }
        return response.body();
    }

    private void saveText(String content, String relativeFile) throws IOException {
        Path file = outputDir.resolve(relativeFile);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content, StandardCharsets.UTF_8);
    }

    /** Copies src/main/resources/static/** (works both from IntelliJ and from the .jar) */
    private int copyStaticFiles() throws IOException {
        Resource[] resources = new PathMatchingResourcePatternResolver().getResources("classpath*:/static/**");
        int count = 0;
        for (Resource resource : resources) {
            String url = resource.getURL().toString();
            int start = url.lastIndexOf("/static/");
            if (start < 0 || url.endsWith("/") || !resource.isReadable()) {
                continue; // folders are created automatically below
            }
            Path target = outputDir.resolve(url.substring(start + "/static/".length())).normalize();
            if (!target.startsWith(outputDir)) {
                continue; // safety: never write outside the export folder
            }
            Files.createDirectories(target.getParent());
            try (InputStream in = resource.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            count++;
        }
        return count;
    }

    /** Deletes the old export, so pages you removed do not stay online by mistake */
    private void prepareEmptyFolder() throws IOException {
        if (Files.exists(outputDir)) {
            try (Stream<Path> paths = Files.walk(outputDir)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
        Files.createDirectories(outputDir);
    }

    /**
     * Settings for the Apache web server at the host (Hetzner Webhosting uses Apache).
     * - /prices shows prices.html (so the addresses look exactly like on localhost)
     * - unknown addresses show 404.html
     * - no folder listings, and browsers keep images/CSS for a while (faster site)
     * Turn on the HTTPS lines after the SSL certificate is active at the host.
     */
    private static final String HTACCESS = """
            # Healing Touch - web server settings. Written automatically by StaticSiteExporter; do not edit on the server.
            Options -Indexes
            DirectoryIndex index.html
            ErrorDocument 404 /404.html
            AddDefaultCharset UTF-8

            <IfModule mod_rewrite.c>
              RewriteEngine On

              # Always use HTTPS - remove the # from the next two lines once SSL is active for the domain
              # RewriteCond %{HTTPS} off
              # RewriteRule ^ https://%{HTTP_HOST}%{REQUEST_URI} [L,R=301]

              # /prices -> prices.html, /en/prices -> en/prices.html
              RewriteCond %{REQUEST_FILENAME} !-f
              RewriteCond %{REQUEST_FILENAME} !-d
              RewriteCond %{REQUEST_FILENAME}.html -f
              RewriteRule ^(.+)$ $1.html [L]
            </IfModule>

            <IfModule mod_expires.c>
              ExpiresActive On
              ExpiresByType image/webp "access plus 30 days"
              ExpiresByType image/png "access plus 30 days"
              ExpiresByType image/svg+xml "access plus 30 days"
              ExpiresByType text/css "access plus 7 days"
              ExpiresByType application/javascript "access plus 7 days"
              ExpiresByType text/html "access plus 0 seconds"
            </IfModule>
            """;
}
