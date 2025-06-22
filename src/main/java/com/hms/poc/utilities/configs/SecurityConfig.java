package com.hms.poc.utilities.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

// Any request not configured explicitly will be secured by default
// .anyRequest().authenticated()

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
       /* http
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-resources/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));


        )*/
        http.authorizeHttpRequests(authz -> authz.anyRequest().permitAll());
        http.csrf(csrf -> csrf.disable());

        return http.build();
    }
}


