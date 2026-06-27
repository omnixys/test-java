package com.omnixys.test;

import com.omnixys.context.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class TestContextFactory {

    private TestContextFactory() {}

    public static ContextSnapshot createContext() {
        return new ContextSnapshot(
                UUID.randomUUID().toString(),
                UUID.randomUUID().toString(),
                System.currentTimeMillis(),
                new TenantContext("test-tenant", "test", false),
                new PrincipalContext("test-subject", "actor-" + UUID.randomUUID(), "test-user",
                        "test-tenant", List.of("USER"), "session-1", "strong", System.currentTimeMillis()),
                new ClientMetadata("127.0.0.1", "test-agent", null, "en", "UTC",
                        null, null, null, null),
                new TransportMetadata("HTTP", "GET", "/test", null, null,
                        "localhost", null, null, null, null, null, null, null),
                new TraceMetadata("trace-" + UUID.randomUUID(), "span-" + UUID.randomUUID())
        );
    }

    public static ContextSnapshot createContextWithTenant(String tenantId) {
        ContextSnapshot base = createContext();
        return new ContextSnapshot(
                base.requestId(), base.correlationId(), base.startedAtEpochMs(),
                new TenantContext(tenantId, "test", false),
                base.principal(), base.client(), base.transport(), base.trace()
        );
    }

    public static void withContext(Runnable runnable) {
        ContextAccessor.set(createContext());
        try {
            runnable.run();
        } finally {
            ContextAccessor.clear();
        }
    }
}
