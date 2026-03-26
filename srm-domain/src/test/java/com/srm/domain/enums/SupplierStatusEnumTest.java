package com.srm.domain.enums;

import com.srm.common.enums.SupplierStatusEnum;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for supplier lifecycle state machine (FR-4).
 */
class SupplierStatusEnumTest {

    @Test
    void prospectiveCanTransitionToUnderReview() {
        assertDoesNotThrow(() ->
                SupplierStatusEnum.PROSPECTIVE.validateTransition("under_review"));
    }

    @Test
    void invalidTransitionThrowsException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                SupplierStatusEnum.PROSPECTIVE.validateTransition("active"));
        assertTrue(ex.getMessage().contains("Invalid state transition"));
    }

    @Test
    void activeCanBeSuspendedOrBlacklisted() {
        assertDoesNotThrow(() -> SupplierStatusEnum.ACTIVE.validateTransition("suspended"));
        assertDoesNotThrow(() -> SupplierStatusEnum.ACTIVE.validateTransition("blacklisted"));
        assertDoesNotThrow(() -> SupplierStatusEnum.ACTIVE.validateTransition("deactivated"));
    }

    @Test
    void deactivatedHasNoValidTransitions() {
        assertTrue(SupplierStatusEnum.DEACTIVATED.getAllowedNextStates().isEmpty());
    }
}
