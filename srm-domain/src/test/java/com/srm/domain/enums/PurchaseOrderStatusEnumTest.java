package com.srm.domain.enums;

import com.srm.common.enums.PurchaseOrderStatusEnum;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PO lifecycle state machine (FR-8).
 */
class PurchaseOrderStatusEnumTest {

    @Test
    void draftCanTransitionToPendingApproval() {
        assertDoesNotThrow(() -> PurchaseOrderStatusEnum.DRAFT.validateTransition("pending_approval"));
    }

    @Test
    void draftCanBeCancelled() {
        assertDoesNotThrow(() -> PurchaseOrderStatusEnum.DRAFT.validateTransition("cancelled"));
    }

    @Test
    void pendingApprovalCanBeApproved() {
        assertDoesNotThrow(() -> PurchaseOrderStatusEnum.PENDING_APPROVAL.validateTransition("approved"));
    }

    @Test
    void pendingApprovalCanBeRejectedBackToDraft() {
        assertDoesNotThrow(() -> PurchaseOrderStatusEnum.PENDING_APPROVAL.validateTransition("draft"));
    }

    @Test
    void pendingApprovalCanBeCancelled() {
        assertDoesNotThrow(() -> PurchaseOrderStatusEnum.PENDING_APPROVAL.validateTransition("cancelled"));
    }

    @Test
    void approvedCanTransitionToPartiallyReceived() {
        assertDoesNotThrow(() -> PurchaseOrderStatusEnum.APPROVED.validateTransition("partially_received"));
    }

    @Test
    void approvedCanTransitionToFullyReceived() {
        assertDoesNotThrow(() -> PurchaseOrderStatusEnum.APPROVED.validateTransition("fully_received"));
    }

    @Test
    void closedHasNoValidTransitions() {
        assertTrue(PurchaseOrderStatusEnum.CLOSED.getAllowedNextStates().isEmpty());
    }

    @Test
    void cancelledHasNoValidTransitions() {
        assertTrue(PurchaseOrderStatusEnum.CANCELLED.getAllowedNextStates().isEmpty());
    }

    @Test
    void invalidTransitionFromDraftThrowsException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> PurchaseOrderStatusEnum.DRAFT.validateTransition("approved"));
        assertTrue(ex.getMessage().contains("Invalid PO transition"));
    }

    @Test
    void fromCodeReturnsCorrectEnum() {
        assertEquals(PurchaseOrderStatusEnum.DRAFT, PurchaseOrderStatusEnum.fromCode("draft"));
        assertEquals(PurchaseOrderStatusEnum.APPROVED, PurchaseOrderStatusEnum.fromCode("approved"));
        assertEquals(PurchaseOrderStatusEnum.CLOSED, PurchaseOrderStatusEnum.fromCode("closed"));
    }

    @Test
    void fromCodeWithUnknownCodeThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> PurchaseOrderStatusEnum.fromCode("unknown_status"));
    }
}
