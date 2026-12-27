package io.github.xekue.htmassage.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Locale;

/**
 * Step 7 (SEO) + Step 9 (language in the address): adds these values to the Model of EVERY page.
 *
 *   baseUrl -> "https://healingtouch.bg"     (from application.properties)
 *   lp      -> "" or "/en"                    language prefix for links: @{${lp} + '/prices'}
 *   bgPath  -> "/prices"                      this page in Bulgarian   (BG link, hreflang)
 *   enPath  -> "/en/prices"                   this page in English     (EN link, hreflang)
 *
 * @ControllerAdvice = "code that applies to all controllers".
 * @ModelAttribute methods inside it run before every controller method.
 */
@ControllerAdvice
public class SeoModelAdvice {

    /** app.base-url in application.properties; localhost until the site has a real domain */
    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @ModelAttribute
    public void addPageAddresses(Model model, HttpServletRequest request, Locale locale) {
        String path = request.getRequestURI();
        // no "/" at the end of baseUrl, so baseUrl + "/prices" never becomes "//prices"
        model.addAttribute("baseUrl", baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl);
        model.addAttribute("lp", LanguagePaths.prefix(locale));
        model.addAttribute("bgPath", LanguagePaths.toBulgarian(path));
        model.addAttribute("enPath", LanguagePaths.toEnglish(path));
    }
}
