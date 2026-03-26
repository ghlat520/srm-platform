package com.srm.common.enums;

import lombok.Getter;

/**
 * Quality inspection result enum.
 */
@Getter
public enum InspectionResultEnum {

    PASS("pass", "合格"),
    FAIL("fail", "不合格"),
    CONDITIONAL_ACCEPT("conditional_accept", "有条件接受");

    private final String code;
    private final String label;

    InspectionResultEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }
}
