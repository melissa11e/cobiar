
package com.cobiar.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .cors(Customizer.withDefaults())

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // Consulta pública do catálogo
                .requestMatchers(HttpMethod.GET, "/api/catalogo").permitAll()

                // Cadastro público: não precisa de token
                .requestMatchers(HttpMethod.POST, "/api/cadastro").permitAll()

                // Consulta de serviços dos salões exige autenticação
                .requestMatchers(HttpMethod.GET, "/api/saloes/**").authenticated()

                // Todo o restante exige autenticação
                .anyRequest().authenticated()
            )

            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(Customizer.withDefaults())
            );

        return http.build();
    }
}
