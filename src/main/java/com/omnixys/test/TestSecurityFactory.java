package com.omnixys.test;

import com.omnixys.security.enums.RoleType;
import com.omnixys.security.model.CustomAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public final class TestSecurityFactory {

    private TestSecurityFactory() {}

    public static CustomAuthenticationToken createToken(String userId, RoleType... roles) {
        List<GrantedAuthority> authorities = roles != null
                ? List.of(roles).stream()
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r.name()))
                .collect(Collectors.toList())
                : List.of();

        Jwt jwt = createJwt(userId);
        UserDetails userDetails = User.withUsername(userId).password("").authorities(authorities).build();
        return new CustomAuthenticationToken(userDetails, jwt, authorities);
    }

    public static CustomAuthenticationToken createAdminToken() {
        return createToken("admin-user", RoleType.ADMIN);
    }

    public static Jwt createJwt(String subject) {
        Instant now = Instant.now();
        return Jwt.withTokenValue("test-" + UUID.randomUUID())
                .header("alg", "RS256")
                .header("typ", "JWT")
                .subject(subject)
                .issuer("https://auth.example.com")
                .audience(List.of("omnixys"))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .claim("scope", "openid profile")
                .build();
    }

    public static Jwt createJwtWithRoles(String subject, Collection<String> roles) {
        Instant now = Instant.now();
        return Jwt.withTokenValue("test-" + UUID.randomUUID())
                .header("alg", "RS256")
                .header("typ", "JWT")
                .subject(subject)
                .issuer("https://auth.example.com")
                .audience(List.of("omnixys"))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .claim("realm_access", Map.of("roles", roles))
                .claim("scope", "openid profile")
                .build();
    }
}
