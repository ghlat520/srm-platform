package com.srm.common.enums;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Approval level enum based on order amount thresholds.
 * NO_APPROVAL: less than 10,000
 * DEPT_APPROVAL: 10,000 to 100,000
 * GM_APPROVAL: greater than 100,000
 */
@Getter
public enum ApprovalLevelEnum {

    NO_APPROVAL("no_approval", "无需审批", BigDecimal.ZERO, new BigDecimal("10000")),
    DEPT_APPROVAL("dept_approval", "部门审批", new BigDecimal("10000"), new BigDecimal("100000")),
    GM_APPROVAL("gm_approval", "总经理审批", new BigDecimal("100000"), null);

    private final String code;
    private final String label;
    private final BigDecimal minAmount;
    /** null means no upper bound */
    private final BigDecimal maxAmount;

    ApprovalLevelEnum(String code, String label, BigDecimal minAmount, BigDecimal maxAmount) {
        this.code = code;
        this.label = label;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
    }

    /**
     * Resolves the approval level for the given amount.
     */
    public static ApprovalLevelEnum resolve(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount must not be null");
        }
        if (amount.compareTo(new BigDecimal("10000")) < 0) {
            return NO_APPROVAL;
        } else if (amount.compareTo(new BigDecimal("100000")) < 0) {
            return DEPT_APPROVAL;
        } else {
            return GM_APPROVAL;
        }
    }

    public static ApprovalLevelEnum fromCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown approval level: " + code));
    }
}
