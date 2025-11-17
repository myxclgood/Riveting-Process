package com.processcard.approval.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/process-cards").hasAnyRole("PROCESS_ENGINEER", "QUALITY_LEAD", "PRODUCTION_MANAGER")
                .requestMatchers(HttpMethod.POST, "/api/process-cards/*/submit").hasRole("PROCESS_ENGINEER")
                .requestMatchers(HttpMethod.POST, "/api/process-cards/*/publish").hasRole("PRODUCTION_MANAGER")
                .requestMatchers("/api/approvals/**").hasAnyRole("PROCESS_ENGINEER", "QUALITY_LEAD", "PRODUCTION_MANAGER")
                .anyRequest().authenticated()
            )
            .httpBasic(basic -> {})
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails processEngineer = User.builder()
                .username("engineer")
                .password(passwordEncoder().encode("engineer123"))
                .roles("PROCESS_ENGINEER")
                .build();

        UserDetails qualityLead = User.builder()
                .username("quality")
                .password(passwordEncoder().encode("quality123"))
                .roles("QUALITY_LEAD")
                .build();

        UserDetails productionManager = User.builder()
                .username("manager")
                .password(passwordEncoder().encode("manager123"))
                .roles("PRODUCTION_MANAGER")
                .build();

        return new InMemoryUserDetailsManager(processEngineer, qualityLead, productionManager);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
