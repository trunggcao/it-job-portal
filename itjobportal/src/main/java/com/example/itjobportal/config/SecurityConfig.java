package com.example.itjobportal.config;

import com.example.itjobportal.service.CustomerUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {


    private final CustomerUserDetailsService customerUserDetailsService;
    private final JwtDecoderConfiguration jwtDecoderConfiguration;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    public static List<String> resolveAllowedOrigins(String frontendUrl) {
        Set<String> origins = new LinkedHashSet<>();
        origins.add("http://localhost:3000");
        if (frontendUrl != null && !frontendUrl.isBlank()) {
            for (String raw : frontendUrl.split(",")) {
                String cleaned = raw.trim().replaceAll("/+$", "");
                if (!cleaned.isEmpty()) {
                    origins.add(cleaned);
                }
            }
        }
        return List.copyOf(origins);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws  Exception {
        httpSecurity
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/status","/health","/login","/activate","/register","/blogs").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/jobs", "/jobs/*").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/companies", "/companies/*").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/jobs", "/companies").hasRole("EMPLOYER")
                        .requestMatchers(org.springframework.http.HttpMethod.PUT, "/jobs/*", "/jobs/*/close", "/companies/*").hasRole("EMPLOYER")
                        .requestMatchers(org.springframework.http.HttpMethod.PATCH, "/jobs/*/close").hasRole("EMPLOYER")
                        .requestMatchers(org.springframework.http.HttpMethod.DELETE, "/jobs/*", "/companies/*").hasRole("EMPLOYER")
                        .requestMatchers( "/admin/**").hasRole("ADMIN")
                        .requestMatchers("/webhooks/**", "/ws/**", "/ws-native/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer((oauth2) -> oauth2
                        .jwt(jwtConfigurer -> jwtConfigurer
                                .decoder(jwtDecoderConfiguration)
                                .jwtAuthenticationConverter(new CustomJwtAuthenticationConverter())
                        )
                );
        return httpSecurity.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(){
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(resolveAllowedOrigins(frontendUrl));
        configuration.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization","Content-Type","Accept"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**",configuration);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(){
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(customerUserDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder());

        return new ProviderManager(authenticationProvider);
    }
}
