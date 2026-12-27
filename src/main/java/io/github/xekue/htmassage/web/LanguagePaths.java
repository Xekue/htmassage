package io.github.xekue.htmassage.web;

import java.util.List;
import java.util.Locale;

/**
 * Step 9: one place that knows every public page and how its address looks in each language.
 * Used by the controllers' links (SeoModelAdvice), the sitemap (SeoController)
 * and the static export (StaticSiteExporter), so they can never disagree.
 *
 *   Bulgarian (default):  /           /massages     /prices ...
 *   English:              /en/        /en/massages  /en/prices ...
 */
public final class LanguagePaths {

    public static final Locale BULGARIAN = Locale.forLanguageTag("bg");
    public static final Locale ENGLISH = Locale.ENGLISH;

    /** Prefix of every English address */
    public static final String EN_PREFIX = "/en";

    /** Every public page, by its Bulgarian address. Add a new page here when you create one. */
    public static final List<String> PAGES = List.of(
            "/", "/massages", "/kinesitherapy", "/prices", "/about", "/contact");

    private LanguagePaths() {
    }

    /** true for /en, /en/ and /en/anything */
    public static boolean isEnglish(String path) {
        return path.equals(EN_PREFIX) || path.startsWith(EN_PREFIX + "/");
    }

    /** /en/prices -> /prices,  /en or /en/ -> /  (Bulgarian addresses are unchanged) */
    public static String toBulgarian(String path) {
        if (!isEnglish(path)) {
            return path;
        }
        String rest = path.substring(EN_PREFIX.length());
        return rest.isEmpty() ? "/" : rest;
    }

    /** /prices -> /en/prices,  / -> /en/ */
    public static String toEnglish(String path) {
        String bulgarian = toBulgarian(path);
        return bulgarian.equals("/") ? EN_PREFIX + "/" : EN_PREFIX + bulgarian;
    }

    /** "" for Bulgarian, "/en" for English - put in front of every link in the templates */
    public static String prefix(Locale locale) {
        return ENGLISH.getLanguage().equals(locale.getLanguage()) ? EN_PREFIX : "";
    }
}
