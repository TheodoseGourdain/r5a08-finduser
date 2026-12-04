package fr.iutvannes.info.but3.CHANGER.security;   // adapter le package

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

/**
 * Keycloak place les roles du realm dans le claim "realm_access.roles" :
 *   "realm_access": { "roles": ["user", "admin"] }
 * Spring Security, lui, attend des autorites "ROLE_user", "ROLE_admin".
 * Ce convertisseur fait la traduction ; on le branche dans la
 * configuration de securite :
 *   .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(
 *           KeycloakRoles.converter())))
 */
public final class KeycloakRoles {

    private KeycloakRoles() {
    }

    public static JwtAuthenticationConverter converter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> access = jwt.getClaimAsMap("realm_access");
            if (access == null || !(access.get("roles") instanceof Collection<?> roles)) {
                return List.of();
            }
            return roles.stream()
                    .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role))
                    .toList();
        });
        converter.setPrincipalClaimName("preferred_username");
        return converter;
    }
}
