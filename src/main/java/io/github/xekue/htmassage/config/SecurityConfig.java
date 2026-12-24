package io.github.xekue.htmassage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Step 2: decides which URLs are public and which need a login.
 *
 * Every request passes through Spring Security's filter chain BEFORE it reaches a controller.
 * This class configures that chain:
 *   - /admin/**  -> only for a logged-in admin
 *   - everything else (/, /massages, /prices, /css/..., /api/...) -> open to everyone
 */
@Configuration // tells Spring: this class contains bean definitions, read it at startup
public class SecurityConfig {

    @Bean // the returned object becomes a Spring bean that Spring Security picks up automatically
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. WHO can open WHICH URL (rules are checked top to bottom, first match wins)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin/**").authenticated() // admin area: login required
                        .anyRequest().permitAll()                      // all other pages: public
                )

                // 2. HOW you log in: Spring's built-in login page at /login for now.
                //    In Step 17 we replace it with our own /admin/login page.
                .formLogin(Customizer.withDefaults())

                // 3. Logging out sends you back to the home page
                .logout(logout -> logout.logoutSuccessUrl("/"))

                // 4. CSRF protection stays ON for normal forms (admin forms need it),
                //    but is switched off for /api/** because the village checker and
                //    click counter call those endpoints from JavaScript (Steps 15-16).
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));

        return http.build();
    }
}
