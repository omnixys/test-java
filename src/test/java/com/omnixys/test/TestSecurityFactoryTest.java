package com.omnixys.test;

import com.omnixys.security.enums.RoleType;
import com.omnixys.security.model.CustomAuthenticationToken;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TestSecurityFactoryTest {

    @Test
    void createToken_shouldMapRolesToAuthorities() {
        CustomAuthenticationToken token = TestSecurityFactory.createToken("user-1", RoleType.ADMIN, RoleType.USER);

        List<String> authorities = token.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        assertEquals(List.of("ROLE_ADMIN", "ROLE_USER"), authorities);
    }

    @Test
    void createToken_shouldAttachUserDetailsAndJwt() {
        CustomAuthenticationToken token = TestSecurityFactory.createToken("user-1", RoleType.USER);

        assertEquals("user-1", token.getUserDetails().getUsername());
        assertEquals("user-1", ((org.springframework.security.core.userdetails.UserDetails) token.getPrincipal()).getUsername());
        assertNotNull(token.getJwt());
        assertEquals("user-1", token.getJwt().getSubject());
        assertTrue(token.isAuthenticated());
    }

    @Test
    void createToken_shouldAllowEmptyRoles() {
        CustomAuthenticationToken token = TestSecurityFactory.createToken("user-1");

        assertTrue(token.getAuthorities().isEmpty());
    }

    @Test
    void createAdminToken_shouldGrantAdminRole() {
        CustomAuthenticationToken token = TestSecurityFactory.createAdminToken();

        assertTrue(token.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void createJwt_shouldExposeSubjectAndClaims() {
        Jwt jwt = TestSecurityFactory.createJwt("subject-42");

        assertEquals("subject-42", jwt.getSubject());
        assertEquals("https://auth.example.com", jwt.getIssuer().toString());
        assertTrue(jwt.getAudience().contains("omnixys"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void createJwtWithRoles_shouldExposeRealmAccessClaim() {
        Jwt jwt = TestSecurityFactory.createJwtWithRoles("subject-42", List.of("admin", "user"));

        assertEquals(List.of("admin", "user"),
                ((java.util.Map<String, Object>) jwt.getClaim("realm_access")).get("roles"));
    }
}
