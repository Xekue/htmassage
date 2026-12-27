package io.github.xekue.htmassage.config;

import io.github.xekue.htmassage.web.LanguagePaths;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Locale;

/**
 * Step 5: Bulgarian / English.
 * Step 9: the language now comes from the ADDRESS, not from a cookie:
 *
 *   /massages      -> Bulgarian
 *   /en/massages   -> English
 *
 * Why: the live site is a set of ready HTML files (see StaticSiteExporter). Files cannot
 * read a cookie, but every language can have its own folder. It is also what Google prefers:
 * each language version has its own address.
 *
 * In templates, #{menu.prices} is still read from messages.properties or messages_en.properties,
 * exactly as before - only the way Spring decides the language has changed.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * The method MUST be named localeResolver: Spring MVC looks the bean up by that name.
     */
    @Bean
    public LocaleResolver localeResolver() {
        return new PathLocaleResolver();
    }

    /** Decides the language from the first part of the path: /en/... = English, anything else = Bulgarian */
    static class PathLocaleResolver implements LocaleResolver {

        @Override
        public Locale resolveLocale(HttpServletRequest request) {
            return LanguagePaths.isEnglish(request.getRequestURI()) ? LanguagePaths.ENGLISH : LanguagePaths.BULGARIAN;
        }

        @Override
        public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
            // The language cannot be "set" - it is part of the address. The BG | EN links switch addresses.
            throw new UnsupportedOperationException("The language is chosen by the URL (/en/...)");
        }
    }
}
