package com.promotion.application.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final Environment environment;

    public SecurityConfig(Environment environment) {
        this.environment = environment;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Vaadin benoetigt eigene Schutzmechanismen; die bisherige Konfiguration
        // wird ausserhalb des Demo-Profils beibehalten.
        http.csrf(csrf -> csrf.disable());

        if (environment.acceptsProfiles(Profiles.of("demo"))) {
            // Oeffentliche Portfolio-Demo: keine echten Benutzerkonten.
            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        } else {
            http.authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                            "/VAADIN/**",
                            "/frontend/**",
                            "/webjars/**",
                            "/images/**",
                            "/icons/**",
                            "/login",
                            "/register",
                            "/"
                    ).permitAll()
                    .anyRequest().authenticated()
            );
        }

        http.formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
        );
        http.logout(logout -> logout.permitAll());

        return http.build();
    }
}
