package com.nguyenduchoc.bt9.examples;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Profile("vi-du-3")
    HttpSessionEventPublisher publishSessionEvents() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, UserRepository users, Environment environment,
            @Value("${server.servlet.session.cookie.name:JSESSIONID}") String sessionCookie) throws Exception {
        boolean exerciseThree = environment.matchesProfiles("vi-du-3");
        http.addFilterBefore(new CurrentAccountFilter(users), CsrfFilter.class)
                .authorizeHttpRequests(auth -> {
                    auth.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                            .requestMatchers("/catalog", "/catalog/detail", "/products/detail", "/login",
                                    "/register", "/verify", "/verify/resend", "/forgot-password", "/reset-password",
                                    "/css/**", "/templates/bootstrap/**", "/images/**", "/js/**").permitAll();
                    if (exerciseThree) {
                        auth.requestMatchers("/", "/home").permitAll();
                    }
                    auth.requestMatchers("/dashboard", "/admin/**").hasRole("ADMIN")
                            .anyRequest().authenticated();
                })
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .defaultSuccessUrl("/")
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout").deleteCookies(sessionCookie));

        if (exerciseThree) {
            http.sessionManagement(session -> session.maximumSessions(1)
                    .maxSessionsPreventsLogin(false)
                    .expiredUrl("/login?expired"));
        }

        return http.build();
    }
}
