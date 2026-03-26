package com.srm.config;

/**
 * Thread-local holder for the current tenant ID.
 * Set by JwtAuthenticationFilter, read by TenantLineHandler.
 */
public final class TenantContextHolder {
    private static final ThreadLocal<Long> TENANT_ID = new ThreadLocal<>();

    private TenantContextHolder() {}

    public static void set(Long tenantId) {
        TENANT_ID.set(tenantId);
    }

    public static Long get() {
        return TENANT_ID.get();
    }

    public static void clear() {
        TENANT_ID.remove();
    }
}
