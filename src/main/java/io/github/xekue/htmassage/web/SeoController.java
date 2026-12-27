package io.github.xekue.htmassage.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Step 7 (SEO): the two files search engines look for first.
 *
 *   /robots.txt  - "you may read everything; the map of the site is here"
 *   /sitemap.xml - the list of all public pages, each in Bulgarian and English
 *
 * Step 9: English pages now have their own addresses (/en/...), taken from LanguagePaths.
 *
 * @RestController: the method's return value IS the response body (plain text / XML),
 * not the name of a Thymeleaf template.
 * They are generated, not static files, because they need the real domain from app.base-url.
 */
@RestController
public class SeoController {

    private final String baseUrl;

    public SeoController(@Value("${app.base-url:http://localhost:8080}") String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public String robots() {
        return """
                User-agent: *
                Allow: /

                Sitemap: %s/sitemap.xml
                """.formatted(baseUrl);
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String sitemap() {
        StringBuilder xml = new StringBuilder();
        xml.append("""
                <?xml version="1.0" encoding="UTF-8"?>
                <urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9"
                        xmlns:xhtml="http://www.w3.org/1999/xhtml">
                """);

        for (String page : LanguagePaths.PAGES) {
            String bg = baseUrl + page;
            String en = baseUrl + LanguagePaths.toEnglish(page);
            // each language version is listed, and each one points to the other (hreflang)
            for (String loc : new String[] {bg, en}) {
                xml.append("  <url>\n")
                   .append("    <loc>").append(loc).append("</loc>\n")
                   .append("    <xhtml:link rel=\"alternate\" hreflang=\"bg\" href=\"").append(bg).append("\"/>\n")
                   .append("    <xhtml:link rel=\"alternate\" hreflang=\"en\" href=\"").append(en).append("\"/>\n")
                   .append("  </url>\n");
            }
        }
        return xml.append("</urlset>\n").toString();
    }
}
