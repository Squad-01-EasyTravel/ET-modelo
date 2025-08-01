package com.decolatech.easytravel.config.security;

import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.springframework.http.HttpMethod.*;

@Configuration
@EnableWebSecurity
@SecurityScheme(name = SecurityConfiguration.SECURITY, type = SecuritySchemeType.HTTP, bearerFormat = "JWT", scheme = "bearer")
public class SecurityConfiguration {

    public static final String SECURITY = "Bearer token";

    @Autowired
    SecurityFilter securityFilter;

    @Bean
    public RoleHierarchy roleHierarchy() {
        RoleHierarchyImpl roleHierarchy = new RoleHierarchyImpl();
        String hierarchy = "ROLE_ADMIN > ROLE_EMPLOYEE \n ROLE_EMPLOYEE > ROLE_USER";
        roleHierarchy.setHierarchy(hierarchy);
        return roleHierarchy;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/api-docs", "/api-docs/**", "/swagger-resources/**", "/webjars/**").permitAll()
                        .requestMatchers("/auth/login").permitAll()
                        .requestMatchers("/auth/register/client").permitAll()
                        .requestMatchers("/auth/register/admin").hasRole("ADMIN")
                        .requestMatchers("/auth/forgotPassword").permitAll()
                        .requestMatchers("/auth/resetPassword").permitAll()
                        .requestMatchers("/api/bundle-locations/route").permitAll()
                        .requestMatchers("/").permitAll() // Permitir acesso público à rota raiz (/)

                        // Na nossa logica nos não deletamos a reserva que o usuario queira
                        //  cancelar apos o pagamento apenas cancelamos mudando o status(obrigação do emplyee/admin)
                        .requestMatchers(DELETE, "/api/reservations").hasRole("ADMIN")
                        // Rotas específicas para USER
                        .requestMatchers(POST, "/api/reservations").hasRole("USER")
                        .requestMatchers(GET, "/api/reservations/my").hasRole("USER")
                        .requestMatchers(POST, "/api/payments").hasRole("USER")
                        .requestMatchers(GET, "/api/payments/*/export-to-pdf").hasRole("USER")
                        .requestMatchers(POST, "/api/travel-histories").hasRole("USER")
                        .requestMatchers(GET, "/api/travel-histories/my").hasRole("USER")
                        .requestMatchers(GET, "/api/travel-histories").hasRole("USER")
                        .requestMatchers(POST, "/api/reviews").hasRole("USER")
                        .requestMatchers(GET, "/api/reviews").hasRole("USER")
                        .requestMatchers(PUT, "/api/reviews/my/{id}").hasRole("USER")
                        .requestMatchers(PATCH, "/api/reservations/{id}/confirm/my").hasRole("USER")
                        .requestMatchers(PATCH, "/api/reservations/{id}/cancel/my").hasRole("USER")
                        .requestMatchers(POST, "/api/travelers").hasRole("USER")
                        .requestMatchers(GET, "/api/travelers/reservation/{reservationId}/my").hasRole("USER")
                        .requestMatchers(PUT, "/api/travelers/{id}").hasRole("USER")

                        // Rotas específicas de bundles para USER
                        .requestMatchers(GET, "/api/bundles").hasRole("USER") // Listar todos os pacotes
                        .requestMatchers(GET, "/api/bundles/rank/**").hasRole("USER") // Buscar pacotes por rank
                        .requestMatchers(GET, "/api/bundles/available").hasRole("USER") // Buscar pacotes disponíveis
                        .requestMatchers(GET, "/api/bundles/search").hasRole("USER") // Buscar pacotes por título
                        .requestMatchers(GET, "/api/bundles/price-range").hasRole("USER") // Buscar pacotes por faixa de preço

                        // Rotas específicas para Employee e admin
                        .requestMatchers("/api/users").hasRole("ADMIN").requestMatchers("/api/travelers/**").hasRole("EMPLOYEE")
                        .requestMatchers("/api/reviews/**").hasRole("EMPLOYEE")
                        .requestMatchers("/api/reservations/**").hasRole("EMPLOYEE")
                        .requestMatchers("/api/payments/**").hasRole("EMPLOYEE")
                        .requestMatchers("/api/travel-histories/**").hasRole("EMPLOYEE")
                        .requestMatchers("/api/users/**").hasRole("EMPLOYEE")
                        .requestMatchers("/api/bundles/**").hasRole("EMPLOYEE") // Outras rotas de bundles (CRUD operations)
                        .requestMatchers("/api/locations/**").hasRole("EMPLOYEE")
                        .requestMatchers("/api/medias/**").hasRole("EMPLOYEE")

                        //ROTAS ESPECIFICAS DO ADMIN

                        .requestMatchers("/api/dashboard/**").hasRole("ADMIN")
                        .requestMatchers("/api/dashboard/export/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
