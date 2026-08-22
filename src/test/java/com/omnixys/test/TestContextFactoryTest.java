package com.omnixys.test;

import com.omnixys.context.ContextAccessor;
import com.omnixys.context.ContextSnapshot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TestContextFactoryTest {

    @Test
    void createContext_shouldProvideDefaults() {
        ContextSnapshot ctx = TestContextFactory.createContext();

        assertNotNull(ctx);
        assertNotNull(ctx.requestId());
        assertNotNull(ctx.correlationId());
        assertTrue(ctx.startedAtEpochMs() > 0);
        assertEquals("test-tenant", ctx.tenant().tenantId());
        assertEquals("test", ctx.tenant().source());
        assertEquals("test-subject", ctx.principal().subject());
        assertNotNull(ctx.client());
        assertNotNull(ctx.transport());
        assertNotNull(ctx.trace());
        assertNotNull(ctx.trace().traceId());
    }

    @Test
    void createContextWithTenant_shouldOverrideTenant() {
        ContextSnapshot ctx = TestContextFactory.createContextWithTenant("tenant-42");

        assertEquals("tenant-42", ctx.tenant().tenantId());
        assertEquals("test-subject", ctx.principal().subject());
    }

    @Test
    void withContext_shouldSetAndClearContext() {
        TestContextFactory.withContext(() -> {
            ContextSnapshot ctx = ContextAccessor.get();
            assertNotNull(ctx);
            assertEquals("test-tenant", ctx.tenant().tenantId());
        });

        assertFalse(ContextAccessor.isPresent());
        assertNull(ContextAccessor.get());
    }
}
