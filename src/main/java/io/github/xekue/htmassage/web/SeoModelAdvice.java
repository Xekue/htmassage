package io.github.xekue.htmassage.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Step 7 (SEO): adds two values to the Model of EVERY page, so the shared head fragment
 * can build full addresses for Google (canonical, hreflang, Open Graph):
 *   baseUrl     -> "https://healingtouch.bg" (from application.properties)
 *   currentPath -> "/prices"
 *
 * @ControllerAdvice = "code that applies to all controllers".
 * @ModelAttribute methods inside it run before every controller method.
 */
@ControllerAdvice
public class SeoModelAdvice {

    /** app.base-url in application.properties; localhost until the site has a real domain */
    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @ModelAttribute("baseUrl")
    public String baseUrl() {
        // no "/" at the end, so baseUrl + "/prices" never becomes "//prices"
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    /** The path without ?lang=... (Thymeleaf 3.1 no longer gives templates direct access to the request) */
    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
