package com.srm.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Supplier lifecycle state machine enum.
 * Defines valid transitions for each state.
 */
@Getter
public enum SupplierStatusEnum {

    PROSPECTIVE("prospective", "待审核",
            List.of("under_review")),

    UNDER_REVIEW("under_review", "审核中",
            List.of("approved", "prospective")),

    APPROVED("approved", "已审核",
            List.of("active", "under_review")),

    ACTIVE("active", "活跃",
            List.of("suspended", "blacklisted")),

    SUSPENDED("suspended", "暂停",
            List.of("active", "blacklisted", "deactivated")),

    BLACKLISTED("blacklisted", "黑名单",
            List.of("deactivated")),

    DEACTIVATED("deactivated", "已停用",
            List.of());

    private final String code;
    private final String label;
    private final List<String> allowedNextStates;

    SupplierStatusEnum(String code, String label, List<String> allowedNextStates) {
        this.code = code;
        this.label = label;
        this.allowedNextStates = allowedNextStates;
    }

    public static SupplierStatusEnum fromCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown supplier status: " + code));
    }

    public boolean canTransitionTo(String nextStateCode) {
        return allowedNextStates.contains(nextStateCode);
    }

    public void validateTransition(String nextStateCode) {
        if (!canTransitionTo(nextStateCode)) {
            throw new IllegalStateException(
                    String.format("Invalid state transition: %s → %s. Valid next states: %s",
                            this.code, nextStateCode, this.allowedNextStates));
        }
    }
}
