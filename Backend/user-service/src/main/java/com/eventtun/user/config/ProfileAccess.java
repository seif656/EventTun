package com.eventtun.user.config;

import com.eventtun.user.entity.Role;
import com.eventtun.user.entity.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class ProfileAccess {
    public boolean has(String authority) {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
            .anyMatch(granted -> authority.equals(granted.getAuthority()));
    }

    public String subject() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    public void requireOwner(User user) {
        if (!has("ROLE_ADMIN") && !subject().equals(user.getKeycloakSubject())) {
            throw new AccessDeniedException("This profile belongs to another account.");
        }
    }

    public void bindSelf(User input) {
        Role role = java.util.Arrays.stream(Role.values()).filter(r -> has("ROLE_" + r.name()))
            .findFirst().orElseThrow(() -> new AccessDeniedException("No business role."));
        if ((input.getRole() != null && input.getRole() != role)
                || (input.getKeycloakSubject() != null && !subject().equals(input.getKeycloakSubject()))) {
            throw new AccessDeniedException("Role and identity are managed by Keycloak.");
        }
        input.setRole(role);
        input.setKeycloakSubject(subject());
    }
}
