package io.github.xekue.htmassage.config;

import java.time.Duration;
import java.util.Locale;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

/**
 * Step 5: Bulgarian / English.
 *
 * How a language switch works:
 *   1. The visitor clicks "EN" -> the URL gets ?lang=en
 *   2. LocaleChangeInterceptor sees the "lang" parameter and changes the locale to English
 *   3. CookieLocaleResolver stores that choice in a cookie, so the next pages stay in English
 *   4. In templates, #{menu.prices} is read from messages_en.properties instead of messages.properties
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final Locale BULGARIAN = Locale.forLanguageTag("bg");

    /**
     * Remembers the visitor's language in a cookie called "lang".
     * The method MUST be named localeResolver: Spring MVC looks the bean up by that name.
     */
    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver("lang");
        resolver.setDefaultLocale(BULGARIAN);          // first visit -> Bulgarian
        resolver.setCookieMaxAge(Duration.ofDays(365)); // remember the choice for a year
        return resolver;
    }

    /**
     * Reacts to ?lang=bg / ?lang=en on any URL.
     */
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }

    /**
     * Interceptors run before every controller method; this registers ours.
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }
}
