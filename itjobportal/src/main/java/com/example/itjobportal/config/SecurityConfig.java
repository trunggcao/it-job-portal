package com.example.itjobportal.config;

import com.example.itjobportal.service.CustomerUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/status","/health","/login","/activate","/register").permitAll()
                        .requestMatchers("/blogs/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/blogs", "/blogs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/jobs", "/jobs/*", "/jobs/companies/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/companies", "/companies/*").permitAll()
                        .requestMatchers(HttpMethod.POST, "/jobs", "/companies").hasRole("EMPLOYER")
                        .requestMatchers(HttpMethod.PUT, "/jobs/*", "/jobs/*/close", "/companies/*").hasRole("EMPLOYER")
                        .requestMatchers(HttpMethod.PATCH, "/jobs/*/close").hasRole("EMPLOYER")
                        .requestMatchers(HttpMethod.DELETE, "/jobs/*", "/companies/*").hasRole("EMPLOYER")
                        .requestMatchers("/verifications/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/skills", "/skills/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/skills/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/skills/**").hasRole("ADMIN")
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
