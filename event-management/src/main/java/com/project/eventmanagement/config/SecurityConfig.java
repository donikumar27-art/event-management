package com.project.eventmanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.ignoringRequestMatchers("/rsvp/**"))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/register", "/css/**", "/rsvp/**", "/error").permitAll()
                .requestMatchers("/users/**", "/catering-packages/**",
                        "/venues/new", "/venues/save", "/venues/*/edit", "/venues/*/delete",
                        "/events/*/organizer", "/events/*/delete").hasRole("ADMIN")
                .requestMatchers("/events/*/confirm", "/events/*/complete", "/events/*/paid",
                        "/events/*/guests/*/checkin", "/reports/**").hasAnyRole("ADMIN", "ORGANIZER")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );
        return http.build();
    }
}
