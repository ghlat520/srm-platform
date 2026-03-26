package com.srm.domain.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for PO approval level resolution (FR-7).
 */
class PurchaseOrderTest {

    @Test
    void smallAmountRequiresOfficerApproval() {
        assertEquals("officer", PurchaseOrder.resolveApprovalLevel(new BigDecimal("5000")));
    }

    @Test
    void midAmountRequiresManagerApproval() {
        assertEquals("manager", PurchaseOrder.resolveApprovalLevel(new BigDecimal("50000")));
    }

    @Test
    void largeAmountRequiresDirectorApproval() {
        assertEquals("director", PurchaseOrder.resolveApprovalLevel(new BigDecimal("200000")));
    }

    @Test
    void boundaryAt10000RequiresManagerApproval() {
        assertEquals("manager", PurchaseOrder.resolveApprovalLevel(new BigDecimal("10000")));
    }

    @Test
    void boundaryAt100000RequiresDirectorApproval() {
        assertEquals("director", PurchaseOrder.resolveApprovalLevel(new BigDecimal("100000")));
    }
}
