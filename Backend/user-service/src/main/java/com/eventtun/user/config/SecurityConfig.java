package com.eventtun.user.config;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.eventtun.user.entity.Role;
import com.eventtun.user.entity.UserStatus;
import com.eventtun.user.repository.UserRepository;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@OpenAPIDefinition(security = @SecurityRequirement(name = "bearerAuth"))
public class SecurityConfig {
    private final UserRepository users;

    public SecurityConfig(UserRepository users) {
        this.users = users;
    }

    @Bean
    SecurityFilterChain securedApi(HttpSecurity http) throws Exception {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(this::clientRoles);
        return http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.HEAD, "/api/users").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/users").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/users/*/status").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/users/{id:[0-9]+}").hasAnyAuthority(
                    "ORDER_LOOKUP", "ROLE_STUDENT", "ROLE_ORGANIZER", "ROLE_CONTROLLER", "ROLE_ADMIN")
                .requestMatchers("/api/users/**").hasAnyRole("STUDENT", "ORGANIZER", "CONTROLLER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/clubs/**").hasAnyRole("STUDENT", "ORGANIZER", "CONTROLLER", "ADMIN")
                .requestMatchers("/api/clubs/**").hasAnyRole("ORGANIZER", "ADMIN")
                .anyRequest().hasRole("ADMIN"))
            .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
            .build();
    }

    private Collection<GrantedAuthority> clientRoles(Jwt jwt) {
        if (jwt.getSubject() == null || jwt.getSubject().isBlank()) return List.of();
        if ("order-service".equals(jwt.getClaimAsString("azp"))) {
            return List.of(new SimpleGrantedAuthority("ORDER_LOOKUP"));
        }
        if (!"apiGateway".equals(jwt.getClaimAsString("azp"))) return List.of();
        if (!(jwt.getClaims().get("resource_access") instanceof Map<?, ?> access)
                || !(access.get("apiGateway") instanceof Map<?, ?> client)
                || !(client.get("roles") instanceof List<?> roles)) {
            return List.of();
        }
        List<Role> matches = java.util.Arrays.stream(Role.values()).filter(r -> roles.contains(r.name())).toList();
        if (matches.size() != 1) return List.of();
        Role role = matches.get(0);
        var profile = users.findByKeycloakSubject(jwt.getSubject());
        if (profile.isPresent() && (!jwt.getSubject().equals(profile.get().getKeycloakSubject())
                || profile.get().getStatus() != UserStatus.ACTIVE || profile.get().getRole() != role)) {
            return List.of();
        }
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
}
