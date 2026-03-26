package com.srm.domain.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Supplier.withStatus() immutable state transition (FR-4).
 */
class SupplierTest {

    @Test
    void withStatus_validTransition_returnsNewInstance() {
        Supplier supplier = new Supplier();
        supplier.setId(1L);
        supplier.setCompanyName("Test Co");
        supplier.setStatus("prospective");

        Supplier updated = supplier.withStatus("under_review");

        assertNotSame(supplier, updated);
        assertEquals("under_review", updated.getStatus());
    }

    @Test
    void withStatus_originalInstanceUnchanged() {
        Supplier supplier = new Supplier();
        supplier.setStatus("prospective");

        supplier.withStatus("under_review");

        assertEquals("prospective", supplier.getStatus());
    }

    @Test
    void withStatus_preservesAllFields() {
        Supplier supplier = new Supplier();
        supplier.setId(42L);
        supplier.setTenantId(7L);
        supplier.setCompanyName("Acme Corp");
        supplier.setCreditCode("91310000000000001X");
        supplier.setSupplierCode("SRM-0001");
        supplier.setContactName("Alice");
        supplier.setEvaluationScore(85);
        supplier.setStatus("prospective");

        Supplier updated = supplier.withStatus("under_review");

        assertEquals(42L, updated.getId());
        assertEquals(7L, updated.getTenantId());
        assertEquals("Acme Corp", updated.getCompanyName());
        assertEquals("91310000000000001X", updated.getCreditCode());
        assertEquals("SRM-0001", updated.getSupplierCode());
        assertEquals("Alice", updated.getContactName());
        assertEquals(85, updated.getEvaluationScore());
    }

    @Test
    void withStatus_invalidTransition_throwsIllegalStateException() {
        Supplier supplier = new Supplier();
        supplier.setStatus("prospective");

        assertThrows(IllegalStateException.class, () -> supplier.withStatus("active"));
    }

    @Test
    void withStatus_deactivatedCannotTransitionToAnything() {
        Supplier supplier = new Supplier();
        supplier.setStatus("deactivated");

        assertThrows(IllegalStateException.class, () -> supplier.withStatus("active"));
        assertThrows(IllegalStateException.class, () -> supplier.withStatus("prospective"));
    }

    @Test
    void withStatus_activeToBlacklisted_valid() {
        Supplier supplier = new Supplier();
        supplier.setId(1L);
        supplier.setStatus("active");

        Supplier updated = supplier.withStatus("blacklisted");

        assertEquals("blacklisted", updated.getStatus());
    }
}
